package com.example.project.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modèle de l'utilisateur connecté.
 */
data class User(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("token") val token: String? = null
)
