package com.example.appsourciingm.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.Candidat
import com.example.appsourciingm.data.repository.CandidatRepository
import kotlinx.coroutines.launch

class CandidatsViewModel(
    private val repository: CandidatRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    var candidats by mutableStateOf<List<Candidat>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    init {
        fetchCandidats()
    }

    fun fetchCandidats() {
        viewModelScope.launch {
            loading = true
            try {
                candidats = repository.getCandidats()
                android.util.Log.d("CandidatsViewModel", "Candidats récupérés: ${candidats.size}")
            } catch (e: Exception) {
                android.util.Log.e("CandidatsViewModel", "Erreur lors de la récupération des candidats", e)
            } finally {
                loading = false
            }
        }
    }

    suspend fun getCandidatById(id: Int): Candidat? {
        return try {
            repository.getCandidatById(id)
        } catch (e: Exception) {
            android.util.Log.e("CandidatsViewModel", "Erreur lors de la récupération du candidat $id", e)
            null
        }
    }

    fun saveCandidat(
        id: Int? = null,
        firstName: String,
        lastName: String,
        profil: String,
        dateDisponibilite: String,
        experience: String,
        pru: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            loading = true
            try {
                val candidat = Candidat(
                    id = id,
                    firstName = firstName,
                    lastName = lastName,
                    dateDisponibilite = dateDisponibilite,
                    pru = pru,
                    profil = profil,
                    experience = experience,
                )

                val response = if (id == null) {
                    repository.addCandidat(candidat)
                } else {
                    repository.updateCandidat(id, candidat)
                }

                if (response.isSuccessful) {
                    android.util.Log.d("CandidatsViewModel", "Enregistrement réussi")
                    onSuccess()
                } else {
                    android.util.Log.e("CandidatsViewModel", "Erreur lors de l'enregistrement: ${response.code()}")
                }
            } catch (e: Exception) {
                android.util.Log.e("CandidatsViewModel", "Exception lors de l'enregistrement", e)
            } finally {
                loading = false
            }
        }
    }

    fun deleteCandidat(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true
            try {
                val response = repository.deleteCandidat(id)
                if (response.isSuccessful) {
                    android.util.Log.d("CandidatsViewModel", "Suppression réussie pour ID: $id")
                    onSuccess()
                } else {
                    android.util.Log.e("CandidatsViewModel", "Erreur lors de la suppression: ${response.code()}")
                }
            } catch (e: Exception) {
                android.util.Log.e("CandidatsViewModel", "Exception lors de la suppression", e)
            } finally {
                loading = false
            }
        }
    }
}
