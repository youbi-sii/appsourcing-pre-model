package com.example.appsourciingm.data.Remote

import com.example.appsourciingm.data.model.Besoin
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface BesoinApi {
    @GET("api/besoins")
    suspend fun getAllBesoins(@Header("Authorization") token: String): List<Besoin>

    @POST("api/besoins")
    suspend fun createBesoin(
        @Body besoin: Besoin,
        @Header("Authorization") token: String
    ): Response<Besoin>
}
