package com.example.flowcontrol.server.services

import com.example.flowcontrol.server.database.DatabaseFactory.dbQuery
import com.example.flowcontrol.server.database.Employees
import com.example.flowcontrol.server.database.PelletLocks
import com.example.flowcontrol.server.models.EmployeeDTO
import kotlinx.coroutines.*
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.transactions.transaction
import kotlin.time.Duration.Companion.minutes

/**
 * Manages pellet locking to prevent concurrent scanning by multiple employees.
 *
 * - Locks are acquired atomically (serializable transactions via H2).
 * - A heartbeat must be sent every 60s to keep the lock alive.
 * - Stale locks (no heartbeat for 5 minutes) are automatically cleaned up.
 */
class LockService {

    private val staleLockThreshold = 5.minutes
    private var cleanupJob: Job? = null

    /** Start the background stale-lock cleanup coroutine. */
    fun startCleanup(scope: CoroutineScope) {
        cleanupJob = scope.launch {
            while (isActive) {
                delay(2.minutes)
                cleanupStaleLocks()
            }
        }
    }

    /** Stop the cleanup coroutine. */
    fun stopCleanup() {
        cleanupJob?.cancel()
    }

    /**
     * Try to acquire a lock on a pellet for an employee.
     * @return Triple(success, lockedByEmployee, message)
     */
    suspend fun acquireLock(pelletId: Int, employeeId: Int): Triple<Boolean, EmployeeDTO?, String> = dbQuery {
        val now = Clock.System.now()

        // Check if already locked
        val existingLock = PelletLocks.selectAll()
            .where { PelletLocks.pelletId eq pelletId }
            .singleOrNull()

        if (existingLock != null) {
            val lockEmployeeId = existingLock[PelletLocks.employeeId].value

            // If it's the same employee, just refresh the heartbeat
            if (lockEmployeeId == employeeId) {
                PelletLocks.update({ PelletLocks.pelletId eq pelletId }) {
                    it[lastHeartbeat] = now
                }
                return@dbQuery Triple(true, null, "Lock refreshed")
            }

            // Locked by someone else — get their info
            val locker = Employees.selectAll()
                .where { Employees.id eq lockEmployeeId }
                .single()

            val lockerDTO = EmployeeDTO(
                id = lockEmployeeId,
                empId = locker[Employees.empId],
                name = locker[Employees.name]
            )
            val msg = "This pellet is currently being scanned by ${lockerDTO.name} (${lockerDTO.empId})"
            return@dbQuery Triple(false, lockerDTO, msg)
        }

        // No lock exists — acquire it
        PelletLocks.insert {
            it[PelletLocks.pelletId] = pelletId
            it[PelletLocks.employeeId] = employeeId
            it[lockedAt] = now
            it[lastHeartbeat] = now
        }

        Triple(true, null, "Lock acquired")
    }

    /** Release a lock on a pellet. Only the lock holder can release it. */
    suspend fun releaseLock(pelletId: Int, employeeId: Int): Boolean = dbQuery {
        val deleted = PelletLocks.deleteWhere {
            (PelletLocks.pelletId eq pelletId) and (PelletLocks.employeeId eq employeeId)
        }
        deleted > 0
    }

    /** Release a lock on a pellet regardless of who holds it (used after submission). */
    suspend fun forceReleaseLock(pelletId: Int): Boolean = dbQuery {
        val deleted = PelletLocks.deleteWhere {
            PelletLocks.pelletId eq pelletId
        }
        deleted > 0
    }

    /** Update the heartbeat timestamp for a lock. */
    suspend fun heartbeat(pelletId: Int, employeeId: Int): Boolean = dbQuery {
        val now = Clock.System.now()
        val updated = PelletLocks.update({
            (PelletLocks.pelletId eq pelletId) and (PelletLocks.employeeId eq employeeId)
        }) {
            it[lastHeartbeat] = now
        }
        updated > 0
    }

    /** Remove locks whose last heartbeat is older than the threshold. */
    private suspend fun cleanupStaleLocks() = dbQuery {
        val cutoff = Clock.System.now() - staleLockThreshold
        val cleaned = PelletLocks.deleteWhere {
            lastHeartbeat less cutoff
        }
        if (cleaned > 0) {
            println("🧹 Cleaned up $cleaned stale pellet lock(s)")
        }
    }

    /**
     * Get the lock holder for a pellet, if any.
     * Returns null if the pellet is not locked.
     */
    suspend fun getLockHolder(pelletId: Int): EmployeeDTO? = dbQuery {
        val lock = PelletLocks.selectAll()
            .where { PelletLocks.pelletId eq pelletId }
            .singleOrNull() ?: return@dbQuery null

        val emp = Employees.selectAll()
            .where { Employees.id eq lock[PelletLocks.employeeId] }
            .single()

        EmployeeDTO(
            id = emp[Employees.id].value,
            empId = emp[Employees.empId],
            name = emp[Employees.name]
        )
    }
}
