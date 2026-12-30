package com.example.orgmanager.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.orgmanager.repositori.SessionManager
import com.example.orgmanager.repositori.SinergiRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: SinergiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun clearError() {
        errorMessage = null
    }

    fun currentServerUrl(): String = sessionManager.getBaseUrl()

    fun updateServerUrl(url: String) {
        sessionManager.setBaseUrl(url)
    }

    fun login(nim: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val res = repository.login(nim, password)
            isLoading = false
            res.onSuccess { user ->
                onSuccess(user.role)
            }.onFailure { err ->
                errorMessage = err.message ?: "Login gagal"
            }
        }
    }

    fun register(
        name: String,
        nim: String,
        email: String = "",
        noTelepon: String = "-",
        password: String,
        role: String,
        divisionName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val res = repository.register(name, nim, email, noTelepon, password, role, divisionName)
            isLoading = false
            res.onSuccess {
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message ?: "Registrasi gagal"
            }
        }
    }
}
