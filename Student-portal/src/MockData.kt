package org.jetbrains.amper.ktor

import java.io.File

object MockData {
    private val usersFile = File("data/users.csv")
    private val alertsFile = File("data/alerts.csv")

    fun initialize() {
        usersFile.parentFile?.mkdirs()
        if (!usersFile.exists()) usersFile.writeText("username,role,salt,hash\n")
        if (!alertsFile.exists()) alertsFile.writeText("id,title,message\n")
        if (getUser("staff") == null) addUser("staff", "", "staff")
    }

    private data class User(val username: String, val role: String, val salt: String, val hash: String)

    private fun fields(line: String) = line.split(',').map { it.trim().trim('"') }

    @Synchronized private fun getUser(username: String): User? = usersFile.readLines().drop(1).mapNotNull { row ->
        val values = fields(row)
        if (values.size == 4 && values[0].equals(username, true)) User(values[0], values[1], values[2], values[3]) else null
    }.firstOrNull()

    fun authenticate(username: String, password: String): String? = getUser(username)?.role

    @Synchronized fun addUser(username: String, password: String, role: String): Boolean {
        if (username.isBlank() || username.contains(',') || role !in setOf("student", "staff") || getUser(username) != null) return false
        usersFile.appendText("${username.trim()},$role,,\n")
        return true
    }

    @Synchronized fun alerts(): List<Alert> = alertsFile.readLines().drop(1).mapNotNull { row ->
        val v = fields(row); if (v.size == 3) Alert(v[0], v[1], v[2]) else null
    }.asReversed()

    @Synchronized fun addAlert(title: String, message: String): Alert {
        val id = (alerts().maxOfOrNull { it.id.toIntOrNull() ?: 0 } ?: 0) + 1
        fun quote(s: String) = "\"${s.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ")}\""
        alertsFile.appendText("$id,${quote(title)},${quote(message)}\n")
        return Alert(id.toString(), title, message)
    }

    val sampleStudent = Student(
        id = "wkgt0970",
        name = "Alex Smith",
        email = "wkgt0970@leeds.ac.uk",
        course = "Computer Science",
        timetable = listOf(
            Lecture("COMP2850", "Software Engineering", "Monday", "09:00", 2, "Lab 102"),
            Lecture("COMP2750", "Theoretical Foundations", "Wednesday", "14:00", 2, "Lecture Hall B"),
            Lecture("COMP2650", "Beyond The Core", "Tuesday", "10:00", 1, "Conference Auditorium"),
            Lecture("COMP2650", "Beyond The Core", "Thursday", "10:00", 1, "Conference Auditorium"),
            Lecture("COMP2650", "Beyond The Core", "Friday", "10:00", 2, "Conference Auditorium"),
            Lecture("COMP2750", "Theoretical Foundations", "Monday", "13:00", 2, "Chemistry LTA"),
            Lecture("COMP2850", "Software Engineering", "Friday", "16:00", 2, "William Bragg")
        )
    )
}
