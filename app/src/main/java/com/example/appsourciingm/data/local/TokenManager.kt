package com.example.appsourciingm.data.local

import android.content.Context
import  androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager (context: Context) {
    private val EXPIRATION_TIME = 30*60*1000 // temps du token

    companion object{ //compagnon statique pour le stockagee token en Ram
        private var sessionToken: String? = null
    }
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        context,
        "auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    fun saveToken(token: String) {
        sessionToken = token
        sharedPrefs.edit()
            .putString("jwt_token", token)
            .putLong("save_time", System.currentTimeMillis())
            .apply()
    }
    fun getToken(): String?{
        if (sessionToken != null) {
            val saveTime = sharedPrefs.getLong("save_time", 0)
            if (System.currentTimeMillis() - saveTime < EXPIRATION_TIME) {
                return sessionToken
            }
        }
        val saveTime= sharedPrefs.getLong("save_time", 0)
        val currentTime = System.currentTimeMillis()
        if (currentTime - saveTime > EXPIRATION_TIME) {
            clearToken()
            return null
        }
        val token = sharedPrefs.getString("jwt_token", null)
        sessionToken = token
        return token

    }
    fun clearToken() {
        sessionToken = null
        sharedPrefs.edit().remove("jwt_token").apply()
    }
}

