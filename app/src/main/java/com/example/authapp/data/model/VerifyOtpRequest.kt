package com.example.authapp.data.model

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)
