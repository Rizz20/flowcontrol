package com.example.flowcontrol.server.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.Clock
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt

object DatabaseFactory {

    fun init() {
        val config = HikariConfig().apply {
            driverClassName = "org.h2.Driver"
            // File-based H2 so data persists across restarts
            jdbcUrl = "jdbc:h2:file:./data/flowcontrol;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE"
            maximumPoolSize = 6
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_SERIALIZABLE"
            validate()
        }
        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)

        // Create tables
        transaction {
            SchemaUtils.create(
                Employees,
                PLNumbers,
                Batches,
                Pellets,
                PelletItems,
                PelletLocks,
                Submissions,
                SubmissionItems
            )
        }

        // Seed data if tables are empty
        transaction {
            if (Employees.select(Employees.id).count() == 0L) {
                seedData()
            }
        }
    }

    /** Execute a suspending transaction on the IO dispatcher. */
    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }

    // ── Seed Data ──────────────────────────────────────────────────────

    private fun seedData() {
        val now = Clock.System.now()

        // Employees (password is "password123" for all seed users)
        val hashedPassword = BCrypt.hashpw("password123", BCrypt.gensalt())

        val emp1 = Employees.insert {
            it[empId] = "EMP-0042"
            it[name] = "J. Sullivan"
            it[passwordHash] = hashedPassword
            it[createdAt] = now
        }[Employees.id]

        val emp2 = Employees.insert {
            it[empId] = "EMP-0078"
            it[name] = "M. Rodriguez"
            it[passwordHash] = hashedPassword
            it[createdAt] = now
        }[Employees.id]

        val emp3 = Employees.insert {
            it[empId] = "EMP-0103"
            it[name] = "K. Patel"
            it[passwordHash] = hashedPassword
            it[createdAt] = now
        }[Employees.id]

        // PL Numbers
        val pl1 = PLNumbers.insert {
            it[plNumber] = "PL-8829-XJ-2023"
            it[description] = "Central Warehouse Alpha"
        }[PLNumbers.id]

        val pl2 = PLNumbers.insert {
            it[plNumber] = "PL-4412-MT-2024"
            it[description] = "East Dock Bravo"
        }[PLNumbers.id]

        val pl3 = PLNumbers.insert {
            it[plNumber] = "PL-0091-LQ-2023"
            it[description] = "North Yard Charlie"
        }[PLNumbers.id]

        // Batches for PL-8829
        val b1 = Batches.insert {
            it[plNumberId] = pl1
            it[batchNumber] = "B-2023-OCT-09"
            it[createdAt] = now
        }[Batches.id]

        val b2 = Batches.insert {
            it[plNumberId] = pl1
            it[batchNumber] = "B-2023-NOV-15"
            it[createdAt] = now
        }[Batches.id]

        // Batches for PL-4412
        val b3 = Batches.insert {
            it[plNumberId] = pl2
            it[batchNumber] = "B-2024-JAN-03"
            it[createdAt] = now
        }[Batches.id]

        // Batches for PL-0091
        val b4 = Batches.insert {
            it[plNumberId] = pl3
            it[batchNumber] = "B-2023-DEC-20"
            it[createdAt] = now
        }[Batches.id]

        // Pellets for B-2023-OCT-09
        val pellet1 = createPelletWithItems(b1, "P-001", 5, 1)
        val pellet2 = createPelletWithItems(b1, "P-002", 5, 6)
        val pellet3 = createPelletWithItems(b1, "P-003", 4, 11)

        // Pellets for B-2023-NOV-15
        val pellet4 = createPelletWithItems(b2, "P-004", 6, 15)
        val pellet5 = createPelletWithItems(b2, "P-005", 3, 21)

        // Pellets for B-2024-JAN-03
        val pellet6 = createPelletWithItems(b3, "P-006", 5, 24)

        // Pellets for B-2023-DEC-20
        val pellet7 = createPelletWithItems(b4, "P-007", 4, 29)

        println("✅ Database seeded with ${3} employees, ${3} PL numbers, ${4} batches, ${7} pellets")
    }

    /**
     * Creates a pellet with [count] items. Each item's number and barcode
     * value are sequential integers starting from [startNumber].
     */
    private fun createPelletWithItems(
        batchId: org.jetbrains.exposed.dao.id.EntityID<Int>,
        pelletNumber: String,
        count: Int,
        startNumber: Int
    ): org.jetbrains.exposed.dao.id.EntityID<Int> {
        val pelletId = Pellets.insert {
            it[Pellets.batchId] = batchId
            it[Pellets.pelletNumber] = pelletNumber
            it[totalItems] = count
        }[Pellets.id]

        for (i in 0 until count) {
            val num = (startNumber + i).toString().padStart(3, '0')
            PelletItems.insert {
                it[PelletItems.pelletId] = pelletId
                it[itemNumber] = num
                it[barcodeValue] = num
                it[sortOrder] = i + 1
            }
        }

        return pelletId
    }
}
