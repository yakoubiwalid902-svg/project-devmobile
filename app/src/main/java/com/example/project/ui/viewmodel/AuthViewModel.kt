package com.example.project.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.datastore.UserPreferencesManager
import com.example.project.data.model.User
import com.example.project.data.repository.AuthRepository
import com.example.project.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel gérant la logique d'authentification et de validation des formulaires.
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = UserPreferencesManager(application)
    private val authRepository = AuthRepository(preferencesManager = preferencesManager)

    private val _authState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val authState: StateFlow<UiState<User>> = _authState.asStateFlow()

    val currentUser: StateFlow<User?> = MutableStateFlow<User?>(null).apply {
        viewModelScope.launch {
            authRepository.currentUserFlow.collect { user ->
                value = user
            }
        }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("Veuillez remplir tous les champs obligatoires.")
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            authRepository.login(username.trim(), password).collect { result ->
                result.fold(
                    onSuccess = { user ->
                        _authState.value = UiState.Success(user)
                    },
                    onFailure = { error ->
                        _authState.value = UiState.Error(error.localizedMessage ?: "Erreur de connexion")
                    }
                )
            }
        }
    }

    fun register(
        username: String,
        password: String,
        email: String?,
        firstName: String?,
        lastName: String?
    ) {
        if (username.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("Veuillez remplir les champs utilisateur et mot de passe.")
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            authRepository.register(
                username.trim(),
                password,
                email?.trim(),
                firstName?.trim(),
                lastName?.trim()
            ).collect { result ->
                result.fold(
                    onSuccess = { user ->
                        _authState.value = UiState.Success(user)
                    },
                    onFailure = { error ->
                        _authState.value = UiState.Error(error.localizedMessage ?: "Erreur d'inscription")
                    }
                )
            }
        }
    }

    fun resetState() {
        _authState.value = UiState.Idle
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authState.value = UiState.Idle
        }
    }
}
