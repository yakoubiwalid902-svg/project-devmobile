package com.example.project.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modèle de requête de connexion.
 */
data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

/**
 * Modèle de requête d'inscription.
 */
data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("email") val email: String? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null
)

/**
 * Réponse d'authentification.
 */
data class AuthResponse(
    @SerializedName("user") val user: User,
    @SerializedName("token") val token: String,
    @SerializedName("message") val message: String? = null
)
