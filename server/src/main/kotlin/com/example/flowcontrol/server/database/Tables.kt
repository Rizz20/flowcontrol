package com.example.flowcontrol.server.database

import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

// ── Employees ──
object Employees : IntIdTable("employees") {
    val empId = varchar("emp_id", 50).uniqueIndex()
    val name = varchar("name", 100)
    val passwordHash = varchar("password_hash", 255)
    val createdAt = timestamp("created_at")
}

// ── PL Numbers ──
object PLNumbers : IntIdTable("pl_numbers") {
    val plNumber = varchar("pl_number", 50).uniqueIndex()
    val description = varchar("description", 255).default("")
}

// ── Batches ──
object Batches : IntIdTable("batches") {
    val plNumberId = reference("pl_number_id", PLNumbers)
    val batchNumber = varchar("batch_number", 50).uniqueIndex()
    val createdAt = timestamp("created_at")
}

// ── Pellets ──
object Pellets : IntIdTable("pellets") {
    val batchId = reference("batch_id", Batches)
    val pelletNumber = varchar("pellet_number", 50).uniqueIndex()
    val totalItems = integer("total_items")
}

// ── Pellet Items ──
object PelletItems : IntIdTable("pellet_items") {
    val pelletId = reference("pellet_id", Pellets)
    val itemNumber = varchar("item_number", 50)
    val barcodeValue = varchar("barcode_value", 100)
    val sortOrder = integer("sort_order")
}

// ── Pellet Locks ──
object PelletLocks : IntIdTable("pellet_locks") {
    val pelletId = reference("pellet_id", Pellets).uniqueIndex()
    val employeeId = reference("employee_id", Employees)
    val lockedAt = timestamp("locked_at")
    val lastHeartbeat = timestamp("last_heartbeat")
}

// ── Submissions ──
object Submissions : IntIdTable("submissions") {
    val pelletId = reference("pellet_id", Pellets)
    val employeeId = reference("employee_id", Employees)
    val submittedAt = timestamp("submitted_at")
    val status = varchar("status", 20).default("COMPLETED")
}

// ── Submission Items ──
object SubmissionItems : IntIdTable("submission_items") {
    val submissionId = reference("submission_id", Submissions)
    val pelletItemId = reference("pellet_item_id", PelletItems)
    val scannedAt = timestamp("scanned_at")
}
