package com.example.appsourciingm.viewmodel

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.appsourciingm.data.Remote.BesoinApi
import com.example.appsourciingm.data.Remote.CandidatApi
import com.example.appsourciingm.data.Remote.PropositionApi
import com.example.appsourciingm.data.local.TokenManager
import androidx.lifecycle.viewModelScope
import com.example.appsourciingm.data.Remote.DashboardApi
import kotlinx.coroutines.launch
class DashboardViewModel(private val api: DashboardApi) :
    ViewModel(){
    var besoinCount = mutableStateOf(0)
    var candidatCount = mutableStateOf(0)
    var propositionsCount = mutableStateOf(0)
    var isLoading = mutableStateOf(true)

    fun loadDashboardData(token: String) {
        viewModelScope.launch {
            try{
                val listbesoin = api.getBesoins("Bearer $token")
                val listcandidat = api.getCandidat("Bearer $token")
                val listpropositions = api.getProposition("Bearer $token")
                besoinCount.value = listbesoin.size
                candidatCount.value= listcandidat.size
                propositionsCount.value=listpropositions.size
            }
            catch (e: Exception) {
                // Handle error
                besoinCount.value = 0
                candidatCount.value = 0
                propositionsCount.value = 0
            }
            finally {
                isLoading.value = false
            }
        }

    }

}