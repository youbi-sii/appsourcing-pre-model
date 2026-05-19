package com.example.appsourciingm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appsourciingm.data.Remote.DashboardApi
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.repository.BesoinRepository
import com.example.appsourciingm.data.repository.CandidatRepository
import com.example.appsourciingm.data.repository.PropositionRepository

/**
 * Factory pour instancier les ViewModels avec leurs dépendances respectives.
 */
class AppViewModelFactory(
    private val repository: Any,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BesoinViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                BesoinViewModel(repository as BesoinRepository, tokenManager) as T
            }
            modelClass.isAssignableFrom(PropositionsViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                PropositionsViewModel(repository as PropositionRepository) as T
            }
            modelClass.isAssignableFrom(CandidatsViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                CandidatsViewModel(repository as CandidatRepository, tokenManager) as T
            }
            // Ajout du support pour DashboardViewModel
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                DashboardViewModel(repository as DashboardApi) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
