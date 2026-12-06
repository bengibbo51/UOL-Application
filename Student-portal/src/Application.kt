package org.jetbrains.amper.ktor
import io.ktor.server.application.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.sessions.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }
    install(Sessions) {
        cookie<UserSession>("portal_session") {
            cookie.httpOnly = true
            cookie.sameSite = "lax"
            cookie.path = "/"
        }
    }
    MockData.initialize()
    configureRouting()
}
