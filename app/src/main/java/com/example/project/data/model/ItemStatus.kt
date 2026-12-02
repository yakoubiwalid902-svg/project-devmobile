package com.example.project.data.model

/**
 * Statut d'avancement d'un élément.
 */
enum class ItemStatus(val labelFr: String, val valueKey: String) {
    PENDING("En attente", "pending"),
    COMPLETED("Terminé", "completed");

    companion object {
        fun fromString(value: String?): ItemStatus {
            return entries.find { it.valueKey.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}
