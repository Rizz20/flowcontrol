package com.example.flowcontrol.network

import com.example.flowcontrol.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // ── Data ──

    @GET("api/pl-numbers")
    suspend fun getPLNumbers(): Response<List<PLNumberDTO>>

    @GET("api/pl-numbers/{id}/batches")
    suspend fun getBatches(@Path("id") plNumberId: Int): Response<List<BatchDTO>>

    @GET("api/batches/{id}/pellets")
    suspend fun getPellets(@Path("id") batchId: Int): Response<List<PelletDTO>>

    @GET("api/pellets/{id}/items")
    suspend fun getPelletItems(@Path("id") pelletId: Int): Response<List<PelletItemDTO>>

    // ── Locking ──

    @POST("api/pellets/{id}/lock")
    suspend fun acquireLock(@Path("id") pelletId: Int): Response<LockAcquiredResponse>

    @DELETE("api/pellets/{id}/lock")
    suspend fun releaseLock(@Path("id") pelletId: Int): Response<LockReleasedResponse>

    @POST("api/pellets/{id}/heartbeat")
    suspend fun heartbeat(@Path("id") pelletId: Int): Response<HeartbeatResponse>

    // ── Submission ──

    @POST("api/pellets/{id}/submit")
    suspend fun submitPellet(
        @Path("id") pelletId: Int,
        @Body request: SubmitRequest
    ): Response<SubmitResponse>
}
