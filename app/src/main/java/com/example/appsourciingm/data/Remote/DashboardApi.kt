package com.example.appsourciingm.data.Remote

import com.example.appsourciingm.data.model.Besoin
import com.example.appsourciingm.data.model.Candidat
import com.example.appsourciingm.data.model.Propositions
import retrofit2.http.GET
import retrofit2.http.Header

interface DashboardApi {
    @GET("api/besoins")
    suspend fun getBesoins(@Header("Authorization") token: String): List<Besoin>

    @GET("api/candidats")
    suspend fun getCandidat(@Header("Authorization") token: String): List<Candidat>

    @GET("api/propositions")
    suspend fun getProposition(@Header("Authorization") token: String): List<Propositions>

}