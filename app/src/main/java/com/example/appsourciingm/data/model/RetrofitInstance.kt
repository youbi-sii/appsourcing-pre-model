package com.example.appsourciingm.data.model

import com.example.appsourciingm.data.Remote.AuthApi
import com.example.appsourciingm.data.Remote.BesoinApi
import com.example.appsourciingm.data.Remote.CandidatApi
import com.example.appsourciingm.data.Remote.PropositionApi
import com.example.appsourciingm.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private const val BASE_URL = "http://10.0.2.2:5470/"

    fun getRetrofit(tokenManager: TokenManager? = null): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(logging)
        
        // Optionnel : Ajouter un intercepteur pour le token ici si nécessaire
        
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(clientBuilder.build())
            .build()
    }
    val api: AuthApi by lazy {
        getRetrofit().create(AuthApi::class.java)
    }
    
    val BesoinApi: BesoinApi by lazy {
        getRetrofit().create(BesoinApi::class.java)
    }

    val CandidatApi : CandidatApi by lazy {
        getRetrofit().create(CandidatApi::class.java)
    }

    val propositionsApi: PropositionApi by lazy {
        getRetrofit().create(PropositionApi::class.java)
    }
}
