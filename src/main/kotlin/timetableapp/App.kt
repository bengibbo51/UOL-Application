package timetableapp

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.http.content.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) { json() }
    initDatabase()

    routing {
        // Serves index.html from resources/static
        staticResources("/", "static")

        route("/api") {

            // ---------- Timetable ----------

            // GET /api/timetable  → the whole week
            get("/timetable") {
                call.respond(TimetableRepo.all())
            }

            // ---------- Upcoming module ----------

            // GET /api/upcoming  → class now, next class, and today's classes
            get("/upcoming") {
                call.respond(TimetableRepo.upcoming())
            }

            // ---------- Notifications ----------

            // GET /api/notifications  → all notifications + unread count
            get("/notifications") {
                call.respond(NotificationRepo.list())
            }

            // POST /api/notifications  → create one (used by the demo form, or a lecturer)
            post("/notifications") {
                val new = call.receive<NewNotification>()
                call.respond(HttpStatusCode.Created, NotificationRepo.add(new))
            }

            // POST /api/notifications/read-all  → mark everything as read
            post("/notifications/read-all") {
                NotificationRepo.markAllRead()
                call.respond(HttpStatusCode.OK)
            }

            // POST /api/notifications/5/read  → mark one as read
            post("/notifications/{id}/read") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest)
                } else if (NotificationRepo.markRead(id)) {
                    call.respond(HttpStatusCode.OK)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }
        }
    }
}
