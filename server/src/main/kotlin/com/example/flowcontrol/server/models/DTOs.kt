package com.example.flowcontrol.server.models

import kotlinx.serialization.Serializable

// ── Auth ──

@Serializable
data class LoginRequest(val empId: String, val password: String)

@Serializable
data class LoginResponse(val token: String, val employee: EmployeeDTO)

@Serializable
data class EmployeeDTO(val id: Int, val empId: String, val name: String)

@Serializable
data class ErrorResponse(val error: String)

// ── Data ──

@Serializable
data class PLNumberDTO(val id: Int, val plNumber: String, val description: String)

@Serializable
data class BatchDTO(val id: Int, val batchNumber: String, val createdAt: String)

@Serializable
data class PelletDTO(
    val id: Int,
    val pelletNumber: String,
    val totalItems: Int,
    val lockedBy: EmployeeDTO? = null
)

@Serializable
data class PelletItemDTO(
    val id: Int,
    val itemNumber: String,
    val barcodeValue: String,
    val sortOrder: Int
)

// ── Locking ──

@Serializable
data class LockAcquiredResponse(val locked: Boolean, val pelletId: Int)

@Serializable
data class LockConflictResponse(
    val locked: Boolean,
    val lockedBy: EmployeeDTO,
    val message: String
)

@Serializable
data class LockReleasedResponse(val released: Boolean)

@Serializable
data class HeartbeatResponse(val alive: Boolean)

// ── Submission ──

@Serializable
data class SubmitRequest(val items: List<SubmitItemRequest>)

@Serializable
data class SubmitItemRequest(val pelletItemId: Int, val scannedAt: String)

@Serializable
data class SubmitResponse(
    val submissionId: Int,
    val submittedAt: String,
    val status: String
)
