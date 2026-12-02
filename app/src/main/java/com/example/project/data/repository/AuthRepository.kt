package com.example.project.data.repository

import com.example.project.data.api.ApiClient
import com.example.project.data.api.ApiService
import com.example.project.data.datastore.UserPreferencesManager
import com.example.project.data.model.LoginRequest
import com.example.project.data.model.RegisterRequest
import com.example.project.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Dépôt de données pour la gestion de l'authentification et de la session utilisateur.
 */
class AuthRepository(
    private val apiService: ApiService = ApiClient.apiService,
    private val preferencesManager: UserPreferencesManager
) {

    val currentUserFlow: Flow<User?> = preferencesManager.userFlow
    val authTokenFlow: Flow<String?> = preferencesManager.authTokenFlow

    fun login(username: String, password: String): Flow<Result<User>> = flow {
        try {
            val response = apiService.login(LoginRequest(username = username, password = password))
            if (response.isSuccessful && response.body() != null) {
                val authResp = response.body()!!
                preferencesManager.saveUserSession(authResp.user, authResp.token)
                emit(Result.success(authResp.user))
            } else {
                emit(Result.failure(Exception("Identifiants incorrects.")))
            }
        } catch (e: Exception) {
            emit(Result.failure(Exception("Erreur de connexion réseau: ${e.localizedMessage}")))
        }
    }.flowOn(Dispatchers.IO)

    fun register(
        username: String,
        password: String,
        email: String?,
        firstName: String?,
        lastName: String?
    ): Flow<Result<User>> = flow {
        try {
            val request = RegisterRequest(
                username = username,
                password = password,
                email = email,
                firstName = firstName,
                lastName = lastName
            )
            val response = apiService.register(request)
            if (response.isSuccessful && response.body() != null) {
                val authResp = response.body()!!
                preferencesManager.saveUserSession(authResp.user, authResp.token)
                emit(Result.success(authResp.user))
            } else {
                emit(Result.failure(Exception("Erreur d'inscription.")))
            }
        } catch (e: Exception) {
            emit(Result.failure(Exception("Erreur réseau: ${e.localizedMessage}")))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun logout() {
        preferencesManager.clearSession()
    }
}
