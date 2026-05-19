package com.example.appsourciingm.data.repository

import com.example.appsourciingm.data.Remote.CandidatApi
import com.example.appsourciingm.data.model.Candidat
import com.example.appsourciingm.data.local.TokenManager
import retrofit2.Response

class CandidatRepository(
    private val api: CandidatApi,
    private val tokenManager: TokenManager
) {

    /**
     * Récupère le token depuis le TokenManager et le formate pour le Header Authorization
     */
    private fun getAuthHeader(): String {
        val token = tokenManager.getToken()
        return if (!token.isNullOrEmpty()) {
            if (token.startsWith("Bearer ")) token else "Bearer $token"
        } else {
            ""
        }
    }

    /**
     * Récupère la liste de tous les candidats
     */
    suspend fun getCandidats(): List<Candidat> {
        return api.getAllCandidats(getAuthHeader())
    }

    /**
     * Ajoute un nouveau candidat
     */
    suspend fun addCandidat(candidat: Candidat): Response<Candidat> {
        return api.createCandidat(candidat, getAuthHeader())
    }

    /**
     * Modifie un candidat existant
     */
    suspend fun updateCandidat(id: Int, candidat: Candidat): Response<Candidat> {
        // On s'assure que le candidat envoyé contient bien l'ID pour l'entité
        val candidatWithId = candidat.copy(id = id)
        return api.updateCandidat(id, candidatWithId, getAuthHeader())
    }

    /**
     * Récupère un candidat par son ID
     */
    suspend fun getCandidatById(id: Int): Candidat {
        return api.getCandidatById(id, getAuthHeader())
    }

    /**
     * Supprime un candidat par son ID
     */
    suspend fun deleteCandidat(id: Int): Response<Unit> {
        return api.deleteCandidat(id, getAuthHeader())
    }
}
