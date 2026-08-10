package com.example.flowcontrol.repository

import com.example.flowcontrol.models.*
import com.example.flowcontrol.network.RetrofitClient
import kotlinx.serialization.json.Json

class ScannerRepository {

    private val api = RetrofitClient.apiService
    private val json = Json { ignoreUnknownKeys = true }

    // ── Data Fetching ──

    suspend fun getPLNumbers(): Result<List<PLNumberDTO>> = safeCall { api.getPLNumbers() }

    suspend fun getBatches(plNumberId: Int): Result<List<BatchDTO>> =
        safeCall { api.getBatches(plNumberId) }

    suspend fun getPellets(batchId: Int): Result<List<PelletDTO>> =
        safeCall { api.getPellets(batchId) }

    suspend fun getPelletItems(pelletId: Int): Result<List<PelletItemDTO>> =
        safeCall { api.getPelletItems(pelletId) }

    // ── Locking ──

    /**
     * Try to acquire a lock on a pellet.
     * @return Result with LockAcquiredResponse on success.
     *         On 409 conflict, returns failure with the lock conflict message.
     */
    suspend fun acquireLock(pelletId: Int): Result<LockAcquiredResponse> {
        return try {
            val response = api.acquireLock(pelletId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else if (response.code() == 409) {
                // Parse the conflict response to get the locker info
                val errorBody = response.errorBody()?.string()
                if (errorBody != null) {
                    try {
                        val conflict = json.decodeFromString<LockConflictResponse>(errorBody)
                        Result.failure(PelletLockedException(conflict.message, conflict.lockedBy))
                    } catch (e: Exception) {
                        Result.failure(Exception("Pellet is locked by another employee"))
                    }
                } else {
                    Result.failure(Exception("Pellet is locked by another employee"))
                }
            } else {
                Result.failure(Exception("Failed to acquire lock (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }

    suspend fun releaseLock(pelletId: Int): Result<LockReleasedResponse> =
        safeCall { api.releaseLock(pelletId) }

    suspend fun heartbeat(pelletId: Int): Result<HeartbeatResponse> =
        safeCall { api.heartbeat(pelletId) }

    // ── Submission ──

    suspend fun submitPellet(pelletId: Int, items: List<SubmitItemRequest>): Result<SubmitResponse> {
        return try {
            val response = api.submitPellet(pelletId, SubmitRequest(items))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMsg = if (errorBody != null) {
                    try {
                        json.decodeFromString<ErrorResponse>(errorBody).error
                    } catch (e: Exception) {
                        "Submission failed (${response.code()})"
                    }
                } else {
                    "Submission failed (${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }

    // ── Helper ──

    private suspend fun <T> safeCall(call: suspend () -> retrofit2.Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Request failed (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }
}

/**
 * Custom exception thrown when trying to lock a pellet that's already locked.
 * Contains the locker's info for display in the UI.
 */
class PelletLockedException(
    message: String,
    val lockedBy: EmployeeDTO
) : Exception(message)
