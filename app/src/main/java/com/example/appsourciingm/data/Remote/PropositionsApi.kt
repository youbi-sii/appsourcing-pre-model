package com.example.appsourciingm.data.Remote
import com.example.appsourciingm.data.model.Propositions
import retrofit2.http.GET
import retrofit2.http.Header

interface PropositionApi {

    @GET("api/propositions")
    suspend fun getAllPropositions(
        @Header("Authorization") token: String
    ): List<Propositions>
}
