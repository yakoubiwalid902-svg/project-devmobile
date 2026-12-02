package com.example.project.data.repository

import com.example.project.data.api.ApiClient
import com.example.project.data.api.ApiService
import com.example.project.data.model.AssistantItem
import com.example.project.data.model.AssistantItemRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Dépôt de données (Repository) pour la gestion des éléments avec Retrofit et passage de paramètres utilisateur.
 */
class ItemRepository(
    private val apiService: ApiService = ApiClient.apiService,
    private val authToken: String? = null,
    private val userId: String? = null
) {

    fun getItems(type: String? = null, status: String? = null, search: String? = null): Flow<Result<List<AssistantItem>>> = flow {
        try {
            val response = apiService.getItems(
                authToken = authToken,
                userId = userId,
                type = type,
                status = status,
                search = search
            )
            if (response.isSuccessful && response.body() != null) {
                emit(Result.success(response.body()!!))
            } else {
                emit(Result.failure(Exception("Erreur serveur: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    fun getItemById(id: String): Flow<Result<AssistantItem>> = flow {
        try {
            val response = apiService.getItemById(authToken = authToken, id = id)
            if (response.isSuccessful && response.body() != null) {
                emit(Result.success(response.body()!!))
            } else {
                emit(Result.failure(Exception("Élément non trouvé")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    fun createItem(request: AssistantItemRequest): Flow<Result<AssistantItem>> = flow {
        try {
            val response = apiService.createItem(authToken = authToken, request = request)
            if (response.isSuccessful && response.body() != null) {
                emit(Result.success(response.body()!!))
            } else {
                emit(Result.failure(Exception("Erreur de création (${response.code()})")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    fun updateItem(id: String, request: AssistantItemRequest): Flow<Result<AssistantItem>> = flow {
        try {
            val response = apiService.updateItem(authToken = authToken, id = id, request = request)
            if (response.isSuccessful && response.body() != null) {
                emit(Result.success(response.body()!!))
            } else {
                emit(Result.failure(Exception("Erreur de mise à jour (${response.code()})")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    fun deleteItem(id: String): Flow<Result<Boolean>> = flow {
        try {
            val response = apiService.deleteItem(authToken = authToken, id = id)
            if (response.isSuccessful) {
                emit(Result.success(true))
            } else {
                emit(Result.failure(Exception("Erreur de suppression")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    fun toggleItemStatus(item: AssistantItem): Flow<Result<AssistantItem>> = flow {
        val newStatus = if (item.status == "completed") "pending" else "completed"
        val request = AssistantItemRequest(
            title = item.title,
            description = item.description,
            type = item.type,
            priority = item.priority,
            status = newStatus,
            dueDate = item.dueDate,
            amount = item.amount
        )
        try {
            val response = apiService.updateItem(authToken = authToken, id = item.id, request = request)
            if (response.isSuccessful && response.body() != null) {
                emit(Result.success(response.body()!!))
            } else {
                emit(Result.failure(Exception("Impossible de changer le statut")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)
}
