package timetableapp

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

// ---------- Tables ----------

object Classes : IntIdTable("classes") {
    val moduleCode = varchar("module_code", 20)
    val moduleName = varchar("module_name", 100)
    val type = varchar("type", 20)
    val day = varchar("day", 3)
    val start = varchar("start_time", 5)
    val end = varchar("end_time", 5)
    val room = varchar("room", 100)
}

object Notifications : IntIdTable("notifications") {
    val moduleCode = varchar("module_code", 20)
    val title = varchar("title", 200)
    val body = text("body")
    val createdAt = long("created_at")
    val read = bool("is_read").default(false)
}

// ---------- Sample data ----------

val sampleClasses = listOf(
    TimetableEntry("COMP1850", "User-Centred Design", "Lecture", "Mon", "10:00", "11:00", "Roger Stevens LT 21"),
    TimetableEntry("COMP1721", "Object-Oriented Programming", "Lab", "Mon", "14:00", "16:00", "Bragg 2.05 Lab"),
    TimetableEntry("COMP1850", "User-Centred Design", "Workshop", "Tue", "09:00", "11:00", "Maurice Keyworth G.02"),
    TimetableEntry("COMP1311", "Databases", "Lecture", "Tue", "13:00", "14:00", "Roger Stevens LT 17"),
    TimetableEntry("COMP1721", "Object-Oriented Programming", "Lecture", "Wed", "11:00", "12:00", "Esther Simpson LT G.02"),
    TimetableEntry("COMP1311", "Databases", "Lab", "Thu", "10:00", "12:00", "Bragg 2.05 Lab"),
    TimetableEntry("COMP1421", "Computer Science Skills", "Seminar", "Fri", "12:00", "13:00", "Parkinson 1.08")
)

// ---------- Setup (runs once when the server starts) ----------

fun initDatabase() {
    Database.connect("jdbc:sqlite:uol.db", driver = "org.sqlite.JDBC")

    transaction {
        SchemaUtils.create(Classes, Notifications)

        // First run only: fill the timetable
        if (Classes.selectAll().empty()) {
            for (c in sampleClasses) {
                Classes.insert {
                    it[moduleCode] = c.moduleCode
                    it[moduleName] = c.moduleName
                    it[type] = c.type
                    it[day] = c.day
                    it[start] = c.start
                    it[end] = c.end
                    it[room] = c.room
                }
            }
        }

        // First run only: one example notification
        if (Notifications.selectAll().empty()) {
            Notifications.insert {
                it[moduleCode] = "COMP1311"
                it[title] = "Room change"
                it[body] = "Thursday's Databases lab has moved to Bragg 1.10."
                it[createdAt] = System.currentTimeMillis()
            }
        }
    }
}

// ---------- Reading and writing ----------

fun getTimetable(): List<TimetableEntry> = transaction {
    Classes.selectAll().map {
        TimetableEntry(
            moduleCode = it[Classes.moduleCode],
            moduleName = it[Classes.moduleName],
            type = it[Classes.type],
            day = it[Classes.day],
            start = it[Classes.start],
            end = it[Classes.end],
            room = it[Classes.room]
        )
    }
}

fun getNotifications(): List<Notification> = transaction {
    Notifications.selectAll()
        .orderBy(Notifications.createdAt, SortOrder.DESC)   // newest first
        .map {
            Notification(
                id = it[Notifications.id].value,
                moduleCode = it[Notifications.moduleCode],
                title = it[Notifications.title],
                body = it[Notifications.body],
                createdAt = it[Notifications.createdAt],
                read = it[Notifications.read]
            )
        }
}

fun addNotification(new: NewNotification) = transaction {
    Notifications.insert {
        it[moduleCode] = new.moduleCode
        it[title] = new.title
        it[body] = new.body
        it[createdAt] = System.currentTimeMillis()
    }
}

fun markAllRead() = transaction {
    Notifications.update { it[read] = true }
}
