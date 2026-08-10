package com.example.flowcontrol.server.routes

import com.example.flowcontrol.server.database.*
import com.example.flowcontrol.server.database.DatabaseFactory.dbQuery
import com.example.flowcontrol.server.models.*
import com.example.flowcontrol.server.services.LockService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll

fun Route.submissionRoutes(lockService: LockService) {

    route("/api/pellets/{id}") {

        // POST /api/pellets/{id}/submit
        post("/submit") {
            val pelletId = call.parameters["id"]?.toIntOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid Pellet ID"))

            val principal = call.principal<JWTPrincipal>()!!
            val employeeId = principal.payload.getClaim("employeeId").asInt()

            val request = call.receive<SubmitRequest>()

            // Validate: get all items for this pellet
            val allItems = dbQuery {
                PelletItems.selectAll()
                    .where { PelletItems.pelletId eq pelletId }
                    .map { it[PelletItems.id].value }
                    .toSet()
            }

            if (allItems.isEmpty()) {
                call.respond(HttpStatusCode.NotFound, ErrorResponse("Pellet not found or has no items"))
                return@post
            }

            // Check that all items are included in the submission
            val submittedItemIds = request.items.map { it.pelletItemId }.toSet()
            val missingItems = allItems - submittedItemIds

            if (missingItems.isNotEmpty()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("Cannot submit: ${missingItems.size} item(s) remain unscanned")
                )
                return@post
            }

            // Create submission record
            val now = Clock.System.now()
            val submissionResult = dbQuery {
                val submissionId = Submissions.insert {
                    it[Submissions.pelletId] = pelletId
                    it[Submissions.employeeId] = employeeId
                    it[submittedAt] = now
                    it[status] = "COMPLETED"
                }[Submissions.id]

                // Insert all submission items
                for (item in request.items) {
                    val scannedInstant = try {
                        Instant.parse(item.scannedAt)
                    } catch (e: Exception) {
                        now // fallback to server time if parsing fails
                    }

                    SubmissionItems.insert {
                        it[SubmissionItems.submissionId] = submissionId
                        it[pelletItemId] = item.pelletItemId
                        it[scannedAt] = scannedInstant
                    }
                }

                submissionId.value
            }

            // Release the lock after successful submission
            lockService.forceReleaseLock(pelletId)

            println("📋 Submission #$submissionResult: Employee $employeeId submitted pellet $pelletId at $now")

            call.respond(
                HttpStatusCode.OK,
                SubmitResponse(
                    submissionId = submissionResult,
                    submittedAt = now.toString(),
                    status = "COMPLETED"
                )
            )
        }
    }
}
