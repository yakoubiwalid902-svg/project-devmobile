package com.example.project.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modèle représentant un élément (Tâche, Rendez-vous, Facture, Médicament, Dette, Objectif).
 */
data class AssistantItem(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("type") val type: String, // task, appointment, bill, medicine, debt, goal
    @SerializedName("priority") val priority: String = "medium", // low, medium, high
    @SerializedName("status") val status: String = "pending", // pending, completed
    @SerializedName("dueDate") val dueDate: String? = null,
    @SerializedName("amount") val amount: Double? = null,
    @SerializedName("createdAt") val createdAt: String? = null
) {
    fun getItemType(): ItemType = ItemType.fromRouteKey(type)
    fun getItemPriority(): ItemPriority = ItemPriority.fromString(priority)
    fun getItemStatus(): ItemStatus = ItemStatus.fromString(status)
}

/**
 * Modèle pour la création ou mise à jour d'un élément.
 */
data class AssistantItemRequest(
    val title: String,
    val description: String? = null,
    val type: String,
    val priority: String = "medium",
    val status: String = "pending",
    val dueDate: String? = null,
    val amount: Double? = null
)
