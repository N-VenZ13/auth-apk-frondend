package com.example.authapp.data.network

import com.example.authapp.data.model.AuthResponse
import com.example.authapp.data.model.LoginRequest
import com.example.authapp.data.model.RegisterRequest
import com.example.authapp.data.model.VerifyOtpRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<AuthResponse>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("resend-otp")
    suspend fun resendOtp(@Body request: Map<String, String>): Response<AuthResponse>
}