package org.jetbrains.amper.ktor
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class LoginResponse(val username: String, val role: String)

@Serializable
data class UserSession(val username: String, val role: String)

@Serializable
data class AlertRequest(val title: String, val message: String)

@Serializable
data class Alert(val id: String, val title: String, val message: String)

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
