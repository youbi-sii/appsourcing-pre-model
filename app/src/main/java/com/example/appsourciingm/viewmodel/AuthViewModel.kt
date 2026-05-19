package com.example.appsourciingm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.data.model.LoginRequest
import com.example.appsourciingm.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoginSuccess: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager)
    : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(newEmail: String) {
        _uiState.value = _uiState.value.copy(email = newEmail, error = null)
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.value = _uiState.value.copy(password = newPassword, error = null)
    }

    fun login() {
        val currentState = _uiState.value

        // Validation simple avant l'appel
        if (currentState.email.isBlank() || currentState.password.isBlank()) {
            _uiState.value = currentState.copy(error = "Veuillez remplir tous les champs")
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            try {
                // Appel API via le repository
                val response = repository.login(LoginRequest(currentState.email, currentState.password))

                if (response.token.isNotEmpty()) {
                    // --- SÉCURISATION DU TOKEN ---
                    // On enregistre le token dans les EncryptedSharedPreferences
                    tokenManager.saveToken(response.token)

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccess = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Identifiants incorrects"
                    )
                }
            } catch (e: HttpException) {
                val errorMsg = when (e.code()) {
                    401 -> "Email ou mot de passe incorrect"
                    403 -> "Accès refusé"
                    404 -> "Serveur introuvable"
                    else -> "Erreur serveur (${e.code()})"
                }
                _uiState.value = _uiState.value.copy(isLoading = false, error = errorMsg)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Impossible de joindre le serveur. Vérifiez votre connexion."
                )
            }
        }
    }

    fun logout() {
        tokenManager.clearToken()
        _uiState.value = LoginUiState()
    }
}