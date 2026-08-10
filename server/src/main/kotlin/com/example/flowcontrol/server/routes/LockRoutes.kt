package com.example.flowcontrol.server.routes

import com.example.flowcontrol.server.models.*
import com.example.flowcontrol.server.services.LockService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.lockRoutes(lockService: LockService) {

    route("/api/pellets/{id}") {

        // POST /api/pellets/{id}/lock — Acquire lock
        post("/lock") {
            val pelletId = call.parameters["id"]?.toIntOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid Pellet ID"))

            val principal = call.principal<JWTPrincipal>()!!
            val employeeId = principal.payload.getClaim("employeeId").asInt()

            val (success, lockedBy, message) = lockService.acquireLock(pelletId, employeeId)

            if (success) {
                call.respond(HttpStatusCode.OK, LockAcquiredResponse(locked = true, pelletId = pelletId))
            } else {
                call.respond(
                    HttpStatusCode.Conflict,
                    LockConflictResponse(
                        locked = false,
                        lockedBy = lockedBy!!,
                        message = message
                    )
                )
            }
        }

        // DELETE /api/pellets/{id}/lock — Release lock
        delete("/lock") {
            val pelletId = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid Pellet ID"))

            val principal = call.principal<JWTPrincipal>()!!
            val employeeId = principal.payload.getClaim("employeeId").asInt()

            val released = lockService.releaseLock(pelletId, employeeId)
            call.respond(HttpStatusCode.OK, LockReleasedResponse(released = released))
        }

        // POST /api/pellets/{id}/heartbeat — Keep lock alive
        post("/heartbeat") {
            val pelletId = call.parameters["id"]?.toIntOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid Pellet ID"))

            val principal = call.principal<JWTPrincipal>()!!
            val employeeId = principal.payload.getClaim("employeeId").asInt()

            val alive = lockService.heartbeat(pelletId, employeeId)

            if (alive) {
                call.respond(HttpStatusCode.OK, HeartbeatResponse(alive = true))
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorResponse("No active lock found for this pellet"))
            }
        }
    }
}
