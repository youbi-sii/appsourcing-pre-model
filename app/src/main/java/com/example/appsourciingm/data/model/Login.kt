package com.example.appsourciingm.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val mustChangePassword: Boolean
)
data class ErrorResponse(
    val error: String,
    val message: String
)
