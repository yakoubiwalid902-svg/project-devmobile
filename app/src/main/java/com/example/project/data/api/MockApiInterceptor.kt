package com.example.project.data.api

import com.example.project.data.model.AssistantItem
import com.example.project.data.model.AssistantItemRequest
import com.example.project.data.model.AuthResponse
import com.example.project.data.model.LoginRequest
import com.example.project.data.model.RegisterRequest
import com.example.project.data.model.User
import com.google.gson.Gson
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import java.text.SimpleDateFormat
import java.util.*

/**
 * Intercepteur OkHttp simulant les réponses du serveur REST pour Retrofit.
 * Permet un fonctionnement autonome et 100% fiable sans serveur externe.
 */
class MockApiInterceptor : Interceptor {

    private val gson = Gson()
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE)

    // In-memory persistent list of items
    private val items = mutableListOf<AssistantItem>(
        AssistantItem(
            id = "1",
            title = "Réviser pour l'examen Android",
            description = "Préparer la matrice d'évaluation et réviser Jetpack Compose, Retrofit et DataStore.",
            type = "task",
            priority = "high",
            status = "pending",
            dueDate = getDaysFromNow(1),
            amount = null
        ),
        AssistantItem(
            id = "2",
            title = "Rendez-vous Docteur Martin",
            description = "Consultation de contrôle annuelle à la clinique centrale.",
            type = "appointment",
            priority = "medium",
            status = "pending",
            dueDate = getDaysFromNow(2),
            amount = null
        ),
        AssistantItem(
            id = "3",
            title = "Facture d'électricité (STEG/EDF)",
            description = "Payer la facture du mois de Février avant la date limite.",
            type = "bill",
            priority = "high",
            status = "pending",
            dueDate = getDaysFromNow(3),
            amount = 85.50
        ),
        AssistantItem(
            id = "4",
            title = "Prendre Vitamine D3",
            description = "Prendre 1 gélule après le petit déjeuner.",
            type = "medicine",
            priority = "low",
            status = "completed",
            dueDate = getDaysFromNow(0),
            amount = null
        ),
        AssistantItem(
            id = "5",
            title = "Rembourser Ahmed",
            description = "Restituer la somme prêtée pour l'achat de livres.",
            type = "debt",
            priority = "high",
            status = "pending",
            dueDate = getDaysFromNow(5),
            amount = 50.00
        ),
        AssistantItem(
            id = "6",
            title = "Finaliser le projet d'application mobile",
            description = "Intégrer DataStore, Retrofit et valider les critères du barème.",
            type = "goal",
            priority = "high",
            status = "completed",
            dueDate = getDaysFromNow(0),
            amount = null
        )
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method

        // Simulate short realistic network delay (300ms)
        Thread.sleep(300)

        return when {
            path.endsWith("api/login") && method == "POST" -> handleLogin(request)
            path.endsWith("api/register") && method == "POST" -> handleRegister(request)
            path.contains("api/items") && method == "GET" && request.url.pathSegments.last() != "items" -> handleGetItemById(request)
            path.endsWith("api/items") && method == "GET" -> handleGetItems(request)
            path.endsWith("api/items") && method == "POST" -> handleCreateItem(request)
            path.contains("api/items") && method == "PUT" -> handleUpdateItem(request)
            path.contains("api/items") && method == "DELETE" -> handleDeleteItem(request)
            else -> chain.proceed(request)
        }
    }

    private fun handleLogin(request: Request): Response {
        val bodyStr = request.body?.let { bodyToString(it) } ?: ""
        val loginReq = try { gson.fromJson(bodyStr, LoginRequest::class.java) } catch (e: Exception) { null }

        val username = loginReq?.username ?: "Utilisateur"
        val user = User(
            id = "usr_" + System.currentTimeMillis(),
            username = username,
            email = "$username@exemple.com",
            firstName = username.replaceFirstChar { it.uppercase() },
            lastName = "Étudiant",
            token = "jwt_token_simulated_" + UUID.randomUUID().toString()
        )
        val responseObj = AuthResponse(user = user, token = user.token!!, message = "Connexion réussie")
        return createJsonResponse(request, 200, gson.toJson(responseObj))
    }

    private fun handleRegister(request: Request): Response {
        val bodyStr = request.body?.let { bodyToString(it) } ?: ""
        val regReq = try { gson.fromJson(bodyStr, RegisterRequest::class.java) } catch (e: Exception) { null }

        val username = regReq?.username ?: "NouvelUtilisateur"
        val user = User(
            id = "usr_" + System.currentTimeMillis(),
            username = username,
            email = regReq?.email ?: "$username@exemple.com",
            firstName = regReq?.firstName ?: username,
            lastName = regReq?.lastName ?: "Membre",
            token = "jwt_token_simulated_" + UUID.randomUUID().toString()
        )
        val responseObj = AuthResponse(user = user, token = user.token!!, message = "Inscription réussie")
        return createJsonResponse(request, 201, gson.toJson(responseObj))
    }

    private fun handleGetItems(request: Request): Response {
        val typeQuery = request.url.queryParameter("type")
        val statusQuery = request.url.queryParameter("status")
        val searchQuery = request.url.queryParameter("search")

        val filtered = items.filter { item ->
            val matchesType = typeQuery.isNull_or_all() || item.type.equals(typeQuery, ignoreCase = true)
            val matchesStatus = statusQuery.isNull_or_all() || item.status.equals(statusQuery, ignoreCase = true)
            val matchesSearch = searchQuery.isNullOrBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    (item.description?.contains(searchQuery, ignoreCase = true) == true)

            matchesType && matchesStatus && matchesSearch
        }

        return createJsonResponse(request, 200, gson.toJson(filtered))
    }

    private fun handleGetItemById(request: Request): Response {
        val id = request.url.pathSegments.last()
        val item = items.find { it.id == id }
        return if (item != null) {
            createJsonResponse(request, 200, gson.toJson(item))
        } else {
            createJsonResponse(request, 404, "{\"message\": \"Élément non trouvé\"}")
        }
    }

    private fun handleCreateItem(request: Request): Response {
        val bodyStr = request.body?.let { bodyToString(it) } ?: ""
        val req = gson.fromJson(bodyStr, AssistantItemRequest::class.java)

        val newItem = AssistantItem(
            id = (items.size + 1).toString(),
            title = req.title,
            description = req.description,
            type = req.type,
            priority = req.priority,
            status = req.status,
            dueDate = req.dueDate ?: getDaysFromNow(1),
            amount = req.amount,
            createdAt = sdf.format(Date())
        )
        items.add(0, newItem)
        return createJsonResponse(request, 201, gson.toJson(newItem))
    }

    private fun handleUpdateItem(request: Request): Response {
        val id = request.url.pathSegments.last()
        val bodyStr = request.body?.let { bodyToString(it) } ?: ""
        val req = gson.fromJson(bodyStr, AssistantItemRequest::class.java)

        val index = items.indexOfFirst { it.id == id }
        return if (index != -1) {
            val updated = items[index].copy(
                title = req.title,
                description = req.description,
                type = req.type,
                priority = req.priority,
                status = req.status,
                dueDate = req.dueDate ?: items[index].dueDate,
                amount = req.amount
            )
            items[index] = updated
            createJsonResponse(request, 200, gson.toJson(updated))
        } else {
            createJsonResponse(request, 404, "{\"message\": \"Élément introuvable\"}")
        }
    }

    private fun handleDeleteItem(request: Request): Response {
        val id = request.url.pathSegments.last()
        val removed = items.removeIf { it.id == id }
        return if (removed) {
            createJsonResponse(request, 200, "{\"message\": \"Élément supprimé\"}")
        } else {
            createJsonResponse(request, 404, "{\"message\": \"Élément introuvable\"}")
        }
    }

    private fun createJsonResponse(request: Request, code: Int, json: String): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaTypeOrNull()))
            .build()
    }

    private fun bodyToString(body: RequestBody): String {
        return try {
            val buffer = okio.Buffer()
            body.writeTo(buffer)
            buffer.readUtf8()
        } catch (e: Exception) {
            ""
        }
    }

    private fun String?.isNull_or_all(): Boolean {
        return this.isNullOrBlank() || this.equals("all", ignoreCase = true)
    }

    private fun getDaysFromNow(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return sdf.format(cal.time)
    }
}
