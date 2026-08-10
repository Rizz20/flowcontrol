package com.example.flowcontrol.server.routes

import com.example.flowcontrol.server.database.*
import com.example.flowcontrol.server.database.DatabaseFactory.dbQuery
import com.example.flowcontrol.server.models.*
import com.example.flowcontrol.server.services.LockService
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.selectAll

fun Route.dataRoutes(lockService: LockService) {

    route("/api") {

        // GET /api/pl-numbers
        get("/pl-numbers") {
            val plNumbers = dbQuery {
                PLNumbers.selectAll().map { row ->
                    PLNumberDTO(
                        id = row[PLNumbers.id].value,
                        plNumber = row[PLNumbers.plNumber],
                        description = row[PLNumbers.description]
                    )
                }
            }
            call.respond(HttpStatusCode.OK, plNumbers)
        }

        // GET /api/pl-numbers/{id}/batches
        get("/pl-numbers/{id}/batches") {
            val plId = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid PL Number ID"))

            val batches = dbQuery {
                Batches.selectAll()
                    .where { Batches.plNumberId eq plId }
                    .map { row ->
                        BatchDTO(
                            id = row[Batches.id].value,
                            batchNumber = row[Batches.batchNumber],
                            createdAt = row[Batches.createdAt].toString()
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, batches)
        }

        // GET /api/batches/{id}/pellets  (includes lock status)
        get("/batches/{id}/pellets") {
            val batchId = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid Batch ID"))

            val pellets = dbQuery {
                Pellets.selectAll()
                    .where { Pellets.batchId eq batchId }
                    .map { row ->
                        val pelletId = row[Pellets.id].value
                        PelletDTO(
                            id = pelletId,
                            pelletNumber = row[Pellets.pelletNumber],
                            totalItems = row[Pellets.totalItems],
                            lockedBy = null // filled below
                        )
                    }
            }

            // Enrich with lock status
            val enrichedPellets = pellets.map { pellet ->
                val lockHolder = lockService.getLockHolder(pellet.id)
                pellet.copy(lockedBy = lockHolder)
            }

            call.respond(HttpStatusCode.OK, enrichedPellets)
        }

        // GET /api/pellets/{id}/items
        get("/pellets/{id}/items") {
            val pelletId = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid Pellet ID"))

            val items = dbQuery {
                PelletItems.selectAll()
                    .where { PelletItems.pelletId eq pelletId }
                    .orderBy(PelletItems.sortOrder)
                    .map { row ->
                        PelletItemDTO(
                            id = row[PelletItems.id].value,
                            itemNumber = row[PelletItems.itemNumber],
                            barcodeValue = row[PelletItems.barcodeValue],
                            sortOrder = row[PelletItems.sortOrder]
                        )
                    }
            }
            call.respond(HttpStatusCode.OK, items)
        }
    }
}
