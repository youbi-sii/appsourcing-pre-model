package com.example.appsourciingm.data.repository

import com.example.appsourciingm.data.Remote.PropositionApi
import com.example.appsourciingm.data.model.Propositions
import com.example.appsourciingm.data.local.TokenManager

class PropositionRepository(
    private val api: PropositionApi,
    private val tokenManager: TokenManager
) {

    suspend fun getPropositions(): List<Propositions> {
        val token = "Bearer ${tokenManager.getToken()}"
        return api.getAllPropositions(token)
    }
}