package com.example.flowcontrol.server.routes

import com.example.flowcontrol.server.models.ErrorResponse
import com.example.flowcontrol.server.models.LoginRequest
import com.example.flowcontrol.server.services.AuthService
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(authService: AuthService) {

    route("/auth") {

        post("/login") {
            val request = call.receive<LoginRequest>()

            if (request.empId.isBlank() || request.password.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse("Employee ID and password are required"))
                return@post
            }

            val response = authService.authenticate(request.empId, request.password)

            if (response != null) {
                call.respond(HttpStatusCode.OK, response)
            } else {
                call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid credentials"))
            }
        }
    }
}
