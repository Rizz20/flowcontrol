package com.example.flowcontrol.server

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.flowcontrol.server.database.DatabaseFactory
import com.example.flowcontrol.server.routes.*
import com.example.flowcontrol.server.services.AuthService
import com.example.flowcontrol.server.services.LockService
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {
    // ── Read JWT config ──
    val jwtSecret = environment.config.property("jwt.secret").getString()
    val jwtIssuer = environment.config.property("jwt.issuer").getString()
    val jwtAudience = environment.config.property("jwt.audience").getString()
    val jwtRealm = environment.config.property("jwt.realm").getString()

    // ── Initialize database ──
    DatabaseFactory.init()

    // ── Initialize services ──
    val authService = AuthService(jwtSecret, jwtIssuer, jwtAudience)
    val lockService = LockService()

    // Start stale lock cleanup background job
    lockService.startCleanup(this)

    // ── Install plugins ──

    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Put)
    }

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to (cause.message ?: "Internal server error"))
            )
        }
    }

    install(Authentication) {
        jwt("auth-jwt") {
            realm = jwtRealm
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withAudience(jwtAudience)
                    .withIssuer(jwtIssuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.getClaim("employeeId").asInt() != null) {
                    JWTPrincipal(credential.payload)
                } else null
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Token is not valid or has expired")
                )
            }
        }
    }

    // ── Routing ──

    routing {
        // Health check
        get("/health") {
            call.respond(HttpStatusCode.OK, mapOf("status" to "ok"))
        }

        // Public routes (no auth required)
        authRoutes(authService)

        // Protected routes (JWT required)
        authenticate("auth-jwt") {
            dataRoutes(lockService)
            lockRoutes(lockService)
            submissionRoutes(lockService)
        }
    }

    environment.log.info("✅ FlowControl Server started on port ${environment.config.property("ktor.deployment.port").getString()}")
}
