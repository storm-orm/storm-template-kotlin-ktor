package com.example.app.web

import com.example.app.service.UserService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.plugins.di.dependencies
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import java.time.LocalDate

fun Application.configureRouting() {
    val userService: UserService by dependencies
    routing {
        get("/users") {
            val city = call.request.queryParameters["city"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "Query parameter 'city' is required.")
            call.respond(userService.findInCity(city).map { it.toResponse() })
        }
        post("/users") {
            val request = call.receive<CreateUserRequest>()
            val user = userService.register(
                email = request.email,
                birthDate = request.birthDate?.let(LocalDate::parse),
                street = request.street,
                postalCode = request.postalCode,
                cityName = request.city
            )
            call.respond(HttpStatusCode.Created, user.toResponse())
        }
    }
}
