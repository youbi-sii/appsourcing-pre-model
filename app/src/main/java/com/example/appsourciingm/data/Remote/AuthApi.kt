package com.example.appsourciingm.data.Remote
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import com.example.appsourciingm.data.model.LoginRequest
import com.example.appsourciingm.data.model.LoginResponse
import com.example.appsourciingm.data.model.Besoin

interface AuthApi {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}
interface ApiService {
    @GET("besoins")
    suspend fun getBesoins(): List<Besoin>
}