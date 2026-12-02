package com.example.project.data.api

import com.example.project.data.model.AssistantItem
import com.example.project.data.model.AssistantItemRequest
import com.example.project.data.model.AuthResponse
import com.example.project.data.model.LoginRequest
import com.example.project.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface Retrofit pour la communication REST API avec le serveur backend.
 * Démontre l'utilisation des annotations Retrofit (@GET, @POST, @PUT, @DELETE, @Query, @Path, @Header, @Body).
 */
interface ApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("api/items")
    suspend fun getItems(
        @Header("Authorization") authToken: String? = null,
        @Query("userId") userId: String? = null,
        @Query("type") type: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<List<AssistantItem>>

    @GET("api/items/{id}")
    suspend fun getItemById(
        @Header("Authorization") authToken: String? = null,
        @Path("id") id: String
    ): Response<AssistantItem>

    @POST("api/items")
    suspend fun createItem(
        @Header("Authorization") authToken: String? = null,
        @Body request: AssistantItemRequest
    ): Response<AssistantItem>

    @PUT("api/items/{id}")
    suspend fun updateItem(
        @Header("Authorization") authToken: String? = null,
        @Path("id") id: String,
        @Body request: AssistantItemRequest
    ): Response<AssistantItem>

    @DELETE("api/items/{id}")
    suspend fun deleteItem(
        @Header("Authorization") authToken: String? = null,
        @Path("id") id: String
    ): Response<Unit>
}
