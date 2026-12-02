package timetableapp

import kotlinx.serialization.Serializable

// ---------- Timetable ----------

// One class in the weekly timetable
@Serializable
data class TimetableEntry(
    val id: Int,
    val moduleCode: String,     // "COMP1850"
    val moduleName: String,     // "User-Centred Design"
    val type: String,           // "Lecture", "Workshop", "Lab"
    val day: String,            // "Mon" … "Fri"
    val start: String,          // "10:00"
    val end: String,            // "11:00"
    val room: String,           // "Roger Stevens LT 21"
    val lecturer: String        // "Dr A. Smith"
)

// ---------- Upcoming module ----------

// A class with timing info worked out by the server
@Serializable
data class UpcomingClass(
    val entry: TimetableEntry,
    val whenLabel: String,          // "Now", "Today", "Tomorrow", "Thu"
    val minutes: Int,               // minutes left (current class) or minutes until it starts (next class)
    val progressPercent: Int? = null // how far through the current class (null for the next class)
)

// Everything the "Upcoming" screen needs in one reply
@Serializable
data class Upcoming(
    val current: UpcomingClass?,        // class happening right now (or null)
    val next: UpcomingClass?,           // the next class, today or later in the week (or null)
    val today: List<TimetableEntry>     // all of today's classes, in time order
)

// ---------- Notifications ----------

// One notification shown in the bell menu
@Serializable
data class Notification(
    val id: Int,
    val type: String,           // "ROOM_CHANGE", "CANCELLED", "ANNOUNCEMENT", "REMINDER"
    val moduleCode: String,
    val title: String,
    val body: String,
    val createdAt: Long,        // time in milliseconds
    val read: Boolean
)

// What is sent to create a new notification (the server adds id, time and read)
@Serializable
data class NewNotification(
    val type: String,
    val moduleCode: String,
    val title: String,
    val body: String
)

// The bell menu's data: how many are unread + the list
@Serializable
data class NotificationList(
    val unreadCount: Long,
    val items: List<Notification>
)
