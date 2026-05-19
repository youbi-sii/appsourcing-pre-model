package com.example.appsourciingm.data.Remote

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.Response
import com.example.appsourciingm.data.model.Candidat


interface CandidatApi {
    @GET("api/candidats")
    suspend fun getAllCandidats(@Header("Authorization") token: String)
    : List<Candidat>

    @POST("api/candidats")
    suspend fun createCandidat(
        @Body candidat: Candidat,
        @Header("Authorization") token: String
    ): Response<Candidat>

    @PUT("api/candidats/{id}")
    suspend fun updateCandidat(
        @Path("id") id: Int,
        @Body candidat: Candidat,
        @Header("Authorization") token: String
    ): Response<Candidat>

    @GET("api/candidats/{id}")
    suspend fun getCandidatById(
        @Path("id") id: Int,
        @Header("Authorization") token: String
    ): Candidat

    @DELETE("api/candidats/{id}")
    suspend fun deleteCandidat(
        @Path("id") id: Int,
        @Header("Authorization") token: String
    ): Response<Unit>
}
