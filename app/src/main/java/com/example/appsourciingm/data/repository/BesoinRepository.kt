package com.example.appsourciingm.data.repository

import com.example.appsourciingm.data.Remote.BesoinApi
import com.example.appsourciingm.data.model.Besoin

class BesoinRepository(private val api: BesoinApi) {
    suspend fun getBesoins(token: String): List<Besoin> = api.getAllBesoins(token)
    suspend fun addBesoin(besoin: Besoin, token: String) = api.createBesoin(besoin, token)
}
