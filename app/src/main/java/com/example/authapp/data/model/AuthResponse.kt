package com.example.authapp.data.model

data class AuthResponse(
    val message: String,
    val access_token: String?, // Bisa null kalau cuma register
    val token_type: String?,
    val user: User?,
    val status: Boolean? = false // Tambahan untuk handle response verify-otp
)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val email_verified_at: String?,
    val created_at: String,
    val updated_at: String
)