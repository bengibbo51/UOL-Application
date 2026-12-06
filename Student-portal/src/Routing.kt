package org.jetbrains.amper.ktor

import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import io.ktor.http.*

fun Application.configureRouting() {
    routing {
        route("/api") {
            post("/login") {
                val req = call.receive<LoginRequest>(); val role = MockData.authenticate(req.username, req.password)
                if (role == null) call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
                else { call.sessions.set(UserSession(req.username, role)); call.respond(LoginResponse(req.username, role)) }
            }
            post("/logout") { call.sessions.clear<UserSession>(); call.respond(HttpStatusCode.OK) }
            get("/me") {
                val user = call.sessions.get<UserSession>()
                if (user == null) call.respond(HttpStatusCode.Unauthorized) else call.respond(LoginResponse(user.username, user.role))
            }
            get("/alerts") { call.respond(MockData.alerts()) }
            post("/alerts") {
                if (call.sessions.get<UserSession>()?.role != "staff") { call.respond(HttpStatusCode.Forbidden); return@post }
                val req = call.receive<AlertRequest>(); val title = req.title.trim(); val message = req.message.trim()
                if (title.isEmpty() || message.isEmpty()) call.respond(HttpStatusCode.BadRequest)
                else call.respond(HttpStatusCode.Created, MockData.addAlert(title, message))
            }
            get("/student") {
                call.respond(MockData.sampleStudent)
            }

            get("/student/timetable") {
                call.respond(MockData.sampleStudent.timetable)
            }

            get("/student/timetable/{day}") {
                val day = call.parameters["day"]
                val lectures = MockData.sampleStudent.timetable
                call.respond(lectures)
            }
        }

        staticResources("/", "static")
    }
}
