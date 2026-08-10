package com.example.flowcontrol.repository

import com.example.flowcontrol.models.LoginRequest
import com.example.flowcontrol.models.LoginResponse
import com.example.flowcontrol.network.RetrofitClient
import com.example.flowcontrol.network.TokenManager

class AuthRepository(private val tokenManager: TokenManager) {

    /**
     * Attempt to login with the given credentials.
     * On success, saves the JWT token and employee info.
     * @return Result with LoginResponse on success, or error message on failure.
     */
    suspend fun login(empId: String, password: String): Result<LoginResponse> {
        return try {
            val response = RetrofitClient.apiService.login(LoginRequest(empId, password))

            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                // Save token and employee info
                tokenManager.saveToken(loginResponse.token)
                tokenManager.saveEmployeeInfo(
                    loginResponse.employee.id,
                    loginResponse.employee.empId,
                    loginResponse.employee.name
                )
                Result.success(loginResponse)
            } else {
                val errorMsg = when (response.code()) {
                    401 -> "Invalid Employee ID or password"
                    400 -> "Please fill in all fields"
                    else -> "Login failed (${response.code()})"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }

    fun logout() {
        tokenManager.clear()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
}
