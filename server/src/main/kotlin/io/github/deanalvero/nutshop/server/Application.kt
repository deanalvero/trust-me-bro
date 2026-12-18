package io.github.deanalvero.nutshop.server

import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun main() {
    val host = System.getenv("NUTSHOP_HOST") ?: "127.0.0.1"
    val port = System.getenv("NUTSHOP_PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = host, module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    routing {
        get("/health") {
            call.respondText("OK")
        }
    }
}
