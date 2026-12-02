package timetableapp

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

// ---------- Tables ----------

object TimetableEntries : IntIdTable("timetable") {
    val moduleCode = varchar("module_code", 20)
    val moduleName = varchar("module_name", 100)
    val type = varchar("type", 20)
    val day = varchar("day", 3)
    val start = varchar("start", 5)
    val end = varchar("end", 5)
    val room = varchar("room", 100)
    val lecturer = varchar("lecturer", 100)
}

object Notifications : IntIdTable("notifications") {
    val type = varchar("type", 20)
    val moduleCode = varchar("module_code", 20)
    val title = varchar("title", 200)
    val body = text("body")
    val createdAt = long("created_at")
    val read = bool("is_read").default(false)
}

// ---------- Setup ----------

fun initDatabase() {
    Database.connect("jdbc:sqlite:timetable.db", driver = "org.sqlite.JDBC")

    transaction {
        SchemaUtils.create(TimetableEntries, Notifications)

        // Sample timetable, added the first time the app runs
        if (TimetableEntries.selectAll().empty()) {
            listOf(
                //     code        name                          type        day    start    end      room                                lecturer
                listOf("COMP1850", "User-Centred Design",       "Lecture",  "Mon", "10:00", "11:00", "Roger Stevens LT 21",              "Dr A. Patel"),
                listOf("COMP1721", "Object-Oriented Programming", "Lab",    "Mon", "14:00", "16:00", "Bragg 2.05 Lab",                   "Dr N. Efford"),
                listOf("COMP1850", "User-Centred Design",       "Workshop", "Tue", "09:00", "11:00", "Business School Maurice Keyworth", "Dr A. Patel"),
                listOf("COMP1311", "Databases",                 "Lecture",  "Tue", "13:00", "14:00", "Roger Stevens LT 17",              "Prof K. Djemame"),
                listOf("COMP1721", "Object-Oriented Programming", "Lecture", "Wed", "11:00", "12:00", "Esther Simpson LT G.02",         "Dr N. Efford"),
                listOf("COMP1311", "Databases",                 "Lab",      "Thu", "10:00", "12:00", "Bragg 2.05 Lab",                   "Prof K. Djemame"),
                listOf("COMP1850", "User-Centred Design",       "Lecture",  "Thu", "15:00", "16:00", "Roger Stevens LT 21",              "Dr A. Patel"),
                listOf("COMP1421", "Computer Science Skills",   "Seminar",  "Fri", "12:00", "13:00", "Parkinson 1.08",                   "Dr S. Harris")
            ).forEach { row ->
                TimetableEntries.insert {
                    it[moduleCode] = row[0]
                    it[moduleName] = row[1]
                    it[type] = row[2]
                    it[day] = row[3]
                    it[start] = row[4]
                    it[end] = row[5]
                    it[room] = row[6]
                    it[lecturer] = row[7]
                }
            }
        }

        // Sample notifications, added the first time the app runs
        if (Notifications.selectAll().empty()) {
            val now = System.currentTimeMillis()
            NotificationRepo.insertRaw("ROOM_CHANGE", "COMP1311", "Room change: Databases lab",
                "Thursday's lab has moved to Bragg 1.10.", now - 2 * 3_600_000)
            NotificationRepo.insertRaw("ANNOUNCEMENT", "COMP1850", "Coursework brief released",
                "The mini project brief is now on Minerva.", now - 26 * 3_600_000)
            NotificationRepo.insertRaw("CANCELLED", "COMP1421", "Seminar cancelled",
                "Friday's skills seminar is cancelled this week.", now - 50 * 3_600_000)
        }
    }
}

// ---------- Timetable ----------

val DAY_ORDER = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

// "14:30" → 870 (minutes since midnight)
fun toMinutes(time: String): Int {
    val (h, m) = time.split(":").map { it.toInt() }
    return h * 60 + m
}

object TimetableRepo {

    fun all(): List<TimetableEntry> = transaction {
        TimetableEntries.selectAll().map {
            TimetableEntry(
                id = it[TimetableEntries.id].value,
                moduleCode = it[TimetableEntries.moduleCode],
                moduleName = it[TimetableEntries.moduleName],
                type = it[TimetableEntries.type],
                day = it[TimetableEntries.day],
                start = it[TimetableEntries.start],
                end = it[TimetableEntries.end],
                room = it[TimetableEntries.room],
                lecturer = it[TimetableEntries.lecturer]
            )
        }.sortedWith(compareBy({ DAY_ORDER.indexOf(it.day) }, { toMinutes(it.start) }))
    }

    // Works out the class happening now and the next class
    fun upcoming(now: LocalDateTime = LocalDateTime.now()): Upcoming {
        val entries = all()
        val todayIndex = now.dayOfWeek.value - 1            // Monday = 0
        val todayName = DAY_ORDER[todayIndex]
        val nowMins = now.hour * 60 + now.minute

        val today = entries.filter { it.day == todayName }

        // Class happening right now
        val currentEntry = today.firstOrNull { nowMins >= toMinutes(it.start) && nowMins < toMinutes(it.end) }
        val current = currentEntry?.let {
            val start = toMinutes(it.start)
            val end = toMinutes(it.end)
            UpcomingClass(
                entry = it,
                whenLabel = "Now",
                minutes = end - nowMins,
                progressPercent = (nowMins - start) * 100 / (end - start)
            )
        }

        // Next class: look through today, then the following days, up to a week ahead
        var next: UpcomingClass? = null
        for (offset in 0..6) {
            val dayName = DAY_ORDER[(todayIndex + offset) % 7]
            val first = entries
                .filter { it.day == dayName }
                .firstOrNull { offset > 0 || toMinutes(it.start) > nowMins }
                ?: continue

            next = UpcomingClass(
                entry = first,
                whenLabel = when (offset) {
                    0 -> "Today"
                    1 -> "Tomorrow"
                    else -> dayName
                },
                minutes = offset * 24 * 60 + toMinutes(first.start) - nowMins
            )
            break
        }

        return Upcoming(current, next, today)
    }
}

// ---------- Notifications ----------

object NotificationRepo {

    private fun ResultRow.toNotification() = Notification(
        id = this[Notifications.id].value,
        type = this[Notifications.type],
        moduleCode = this[Notifications.moduleCode],
        title = this[Notifications.title],
        body = this[Notifications.body],
        createdAt = this[Notifications.createdAt],
        read = this[Notifications.read]
    )

    // All notifications, newest first, plus how many are unread
    fun list(): NotificationList = transaction {
        val items = Notifications.selectAll()
            .orderBy(Notifications.createdAt, SortOrder.DESC)
            .map { it.toNotification() }
        val unread = Notifications.selectAll()
            .where { Notifications.read eq false }
            .count()
        NotificationList(unread, items)
    }

    fun add(new: NewNotification): Notification = transaction {
        val now = System.currentTimeMillis()
        val id = insertRaw(new.type, new.moduleCode, new.title, new.body, now)
        Notification(id, new.type, new.moduleCode, new.title, new.body, now, read = false)
    }

    // Returns true if a notification with that id existed
    fun markRead(id: Int): Boolean = transaction {
        Notifications.update({ Notifications.id eq id }) {
            it[read] = true
        } > 0
    }

    fun markAllRead() = transaction {
        Notifications.update({ Notifications.read eq false }) {
            it[read] = true
        }
    }

    // Must be called inside a transaction { }
    fun insertRaw(type: String, moduleCode: String, title: String, body: String, createdAt: Long): Int =
        Notifications.insertAndGetId {
            it[Notifications.type] = type
            it[Notifications.moduleCode] = moduleCode
            it[Notifications.title] = title
            it[Notifications.body] = body
            it[Notifications.createdAt] = createdAt
        }.value
}
