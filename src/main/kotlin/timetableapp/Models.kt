package timetableapp

import kotlinx.serialization.Serializable

// One class in the timetable
@Serializable
data class TimetableEntry(
    val moduleCode: String,   // "COMP1850"
    val moduleName: String,   // "User-Centred Design"
    val type: String,         // "Lecture"
    val day: String,          // "Mon"
    val start: String,        // "10:00"
    val end: String,          // "11:00"
    val room: String          // "Roger Stevens LT 21"
)

// One notification
@Serializable
data class Notification(
    val id: Int,
    val moduleCode: String,
    val title: String,
    val body: String,
    val createdAt: Long,      // time in milliseconds
    val read: Boolean
)

// What the "send notification" form sends
@Serializable
data class NewNotification(
    val moduleCode: String,
    val title: String,
    val body: String
)
