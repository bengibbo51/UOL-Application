package org.jetbrains.amper.ktor

object MockData {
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