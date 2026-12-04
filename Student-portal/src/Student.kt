package org.jetbrains.amper.ktor
import kotlinx.serialization.Serializable


@Serializable
data class Student(
    val id: String,
    val name: String,
    val email: String,
    val course: String,
    val timetable: List<Lecture>
)

@Serializable
data class Lecture(
    val id: String,
    val name: String,
    val dayOfTheWeek: String,
    val startTime: String,
    val durationHours: Int,
    val room: String
)
