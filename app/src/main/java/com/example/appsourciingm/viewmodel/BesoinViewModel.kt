package com.example.appsourciingm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.Besoin
import com.example.appsourciingm.data.model.Referentiel
import com.example.appsourciingm.data.repository.BesoinRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BesoinViewModel (
    private val repository: BesoinRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _besoins = MutableStateFlow<List<Besoin>>(emptyList())
    val besoins = _besoins.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        fetchBesoins()
    }

    fun fetchBesoins() {
        viewModelScope.launch {
            _isLoading.value = true
            val token = tokenManager.getToken()
            if (token != null) {
                try {
                    val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
                    val result = repository.getBesoins(authHeader)
                    _besoins.value = result
                } catch (e: Exception) {
                    Log.e("BesoinViewModel", "Erreur lors de la récupération des besoins", e)
                } finally {
                    _isLoading.value = false
                }
            } else {
                _isLoading.value = false
            }
        }
    }

    fun saveBesoin(
        libelle: String,
        projet: String,
        precision: String,
        owner: String,
        pru: Double,
        nbrExperience: String,
        prioriteId : Int,
        statusId : Int,
        siteId: Int,
        onSuccess: () -> Unit // Callback pour fermer l'écran après succès
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val token = tokenManager.getToken()

            if(token != null) {
                try {
                    val authHeader = if (token.startsWith("Bearer ")) token else "Bearer $token"
                    val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

                    val nouveauBesoin = Besoin(
                        libelle = libelle,
                        projet = projet,
                        precision = precision,
                        owner = owner,
                        dateCreation = currentDate,
                        pru = pru,
                        nbrExperience = nbrExperience,
                        priorite = Referentiel(id = prioriteId),
                        status = Referentiel(id = statusId),
                        site = Referentiel(id = siteId)
                    )
                    
                    val response = repository.addBesoin(nouveauBesoin, authHeader)
                    if (response.isSuccessful) {
                        Log.d("BesoinViewModel", "Besoin enregistré avec succès")
                        fetchBesoins()
                        onSuccess()
                    } else {
                        Log.e("BesoinViewModel", "Erreur lors de l'enregistrement : ${response.code()} - ${response.message()}")
                    }
                } catch (e: Exception) {
                    Log.e("BesoinViewModel", "Exception lors de l'enregistrement", e)
                } finally {
                    _isLoading.value = false
                }
            } else {
                _isLoading.value = false
                Log.e("BesoinViewModel", "Token introuvable")
            }
        }
    }
}
