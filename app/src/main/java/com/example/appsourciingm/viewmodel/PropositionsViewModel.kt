package com.example.appsourciingm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsourciingm.data.model.Propositions
import com.example.appsourciingm.data.repository.PropositionRepository
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class PropositionsViewModel(
    private val repository: PropositionRepository
) : ViewModel() {

    var propositions by mutableStateOf<List<Propositions>>(emptyList())
        private set

    var loading by mutableStateOf(true)
        private set

    init {
        loadPropositions()
    }

    private fun loadPropositions() {
        viewModelScope.launch {
            loading = true
            try {
                propositions = repository.getPropositions()
            } catch (e: Exception) {
            } finally {
                loading = false
            }
        }
    }
}
