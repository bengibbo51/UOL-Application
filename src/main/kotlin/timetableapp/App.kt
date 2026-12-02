package timetableapp

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticResources
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing

// Starts the server on http://localhost:8080
fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) { json() }   // send and receive JSON
    initDatabase()                           // tables + sample data

    routing {
        // The web page (src/main/resources/static/index.html)
        staticResources("/", "static")

        // Timetable: every class in the week
        get("/api/timetable") {
            call.respond(getTimetable())
        }

        // Notifications: the list, newest first
        get("/api/notifications") {
            call.respond(getNotifications())
        }

        // Notifications: add a new one (used by the "Send" form)
        post("/api/notifications") {
            addNotification(call.receive<NewNotification>())
            call.respond(HttpStatusCode.Created)
        }

        // Notifications: mark them all as read (when the bell is opened)
        post("/api/notifications/read") {
            markAllRead()
            call.respond(HttpStatusCode.OK)
        }
    }
}
