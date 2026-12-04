package org.jetbrains.amper.ktor

import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*

fun Application.configureRouting() {
    routing {
        route("/api") {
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
