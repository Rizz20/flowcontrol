package com.example.flowcontrol.server.services

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.flowcontrol.server.database.DatabaseFactory.dbQuery
import com.example.flowcontrol.server.database.Employees
import com.example.flowcontrol.server.models.EmployeeDTO
import com.example.flowcontrol.server.models.LoginResponse
import org.jetbrains.exposed.sql.selectAll
import org.mindrot.jbcrypt.BCrypt
import java.util.*

class AuthService(
    private val jwtSecret: String,
    private val jwtIssuer: String,
    private val jwtAudience: String,
    private val jwtExpirationMs: Long = 24 * 60 * 60 * 1000 // 24 hours
) {

    /**
     * Authenticate an employee by emp_id and password.
     * Returns a [LoginResponse] with a JWT token on success, or null on failure.
     */
    suspend fun authenticate(empId: String, password: String): LoginResponse? = dbQuery {
        val row = Employees.selectAll()
            .where { Employees.empId eq empId }
            .singleOrNull() ?: return@dbQuery null

        // Verify password against stored hash
        if (!BCrypt.checkpw(password, row[Employees.passwordHash])) {
            return@dbQuery null
        }

        val employeeId = row[Employees.id].value
        val employeeName = row[Employees.name]

        // Generate JWT token
        val token = JWT.create()
            .withAudience(jwtAudience)
            .withIssuer(jwtIssuer)
            .withClaim("employeeId", employeeId)
            .withClaim("empId", empId)
            .withClaim("name", employeeName)
            .withExpiresAt(Date(System.currentTimeMillis() + jwtExpirationMs))
            .sign(Algorithm.HMAC256(jwtSecret))

        LoginResponse(
            token = token,
            employee = EmployeeDTO(
                id = employeeId,
                empId = empId,
                name = employeeName
            )
        )
    }
}
