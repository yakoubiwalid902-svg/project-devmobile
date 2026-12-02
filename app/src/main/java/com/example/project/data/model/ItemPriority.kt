package com.example.project.data.model

/**
 * Niveau de priorité pour un élément.
 */
enum class ItemPriority(val labelFr: String) {
    LOW("Basse"),
    MEDIUM("Moyenne"),
    HIGH("Haute");

    companion object {
        fun fromString(value: String?): ItemPriority {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.labelFr.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}
