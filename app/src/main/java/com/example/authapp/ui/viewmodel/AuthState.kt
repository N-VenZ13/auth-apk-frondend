package com.example.authapp.ui.viewmodel

import com.example.authapp.data.model.User

sealed class AuthState {
    object Idle : AuthState()                        // Belum ngapa-ngapain
    object Loading : AuthState()                     // Sedang loading
    data class Success(val message: String) : AuthState() // Berhasil (Login/Register/OTP)
    data class Error(val message: String) : AuthState()   // Gagal
}
