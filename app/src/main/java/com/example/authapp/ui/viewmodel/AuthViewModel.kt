package com.example.authapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.authapp.data.local.UserPreferences
import com.example.authapp.data.model.LoginRequest
import com.example.authapp.data.model.RegisterRequest
import com.example.authapp.data.model.VerifyOtpRequest
import com.example.authapp.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel (private val preferences: UserPreferences) : ViewModel() {

    // StateFlow untuk memantau status UI (Loading, Success, Error)
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    // Fungsi Login
    fun login(email: String, pass: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.login(LoginRequest(email, pass))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    // Simpan token ke HP
                    preferences.saveAuthToken(body.access_token ?: "", body.user?.name ?: "")
                    _authState.value = AuthState.Success("Login Berhasil")
                } else {
                    _authState.value = AuthState.Error("Login Gagal: Cek Email/Password")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Terjadi Kesalahan: ${e.message}")
            }
        }
    }

    // Fungsi Register
    fun register(name: String, email: String, pass: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.register(RegisterRequest(name, email, pass))
                if (response.isSuccessful) {
                    // Register sukses, tapi belum login (harus OTP dulu)
                    _authState.value = AuthState.Success("Register Berhasil, Cek OTP Email")
                } else {
                    _authState.value = AuthState.Error("Register Gagal: Email mungkin sudah dipakai")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Error: ${e.message}")
            }
        }
    }

    // Fungsi Verifikasi OTP
    fun verifyOtp(email: String, otp: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.verifyOtp(VerifyOtpRequest(email, otp))
                if (response.isSuccessful) {
                    _authState.value = AuthState.Success("Verifikasi Berhasil! Silakan Login.")
                } else {
                    _authState.value = AuthState.Error("OTP Salah atau Kadaluarsa")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Error: ${e.message}")
            }
        }
    }

    // Reset status ke Idle (berguna setelah notifikasi/snackbar muncul)
    fun resetState() {
        _authState.value = AuthState.Idle
    }

    fun resendOtp(email: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                // Kita kirim JSON { "email": "..." }
                val map = mapOf("email" to email)
                val response = RetrofitClient.instance.resendOtp(map)

                if (response.isSuccessful) {
                    _authState.value = AuthState.Success("OTP Terkirim! Cek Email.")
                } else {
                    _authState.value = AuthState.Error("Gagal Kirim OTP")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Error: ${e.message}")
            }
        }
    }

    // Fungsi Logout
    fun logout() {
        viewModelScope.launch {
            preferences.clearAuthToken()
            _authState.value = AuthState.Idle // Reset state
        }
    }
}