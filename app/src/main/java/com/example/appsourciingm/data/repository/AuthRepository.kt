package com.example.appsourciingm.data.repository

import com.example.appsourciingm.data.model.LoginRequest
import com.example.appsourciingm.data.model.LoginResponse
import com.example.appsourciingm.data.model.RetrofitInstance

class AuthRepository {
    suspend fun login(request: LoginRequest): LoginResponse {
        return RetrofitInstance.api.login(request)
    }
}