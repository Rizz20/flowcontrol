package com.example.flowcontrol.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flowcontrol.network.RetrofitClient
import com.example.flowcontrol.network.TokenManager
import com.example.flowcontrol.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val authRepository: AuthRepository

    var empId by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var loginSuccess by mutableStateOf(false)

    init {
        RetrofitClient.init(tokenManager)
        authRepository = AuthRepository(tokenManager)
    }

    fun login() {
        if (empId.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.login(empId, password)
            result.onSuccess { loginSuccess = true }
            result.onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun resetLoginState() {
        loginSuccess = false
    }
}
