package com.example.project.data.model

/**
 * Enum des catégories d'éléments dans l'application Assistant Personnel.
 */
enum class ItemType(val labelFr: String, val routeKey: String, val iconName: String) {
    ALL("Tous", "all", "Dashboard"),
    TASK("Tâches", "task", "CheckCircle"),
    APPOINTMENT("Rendez-vous", "appointment", "CalendarToday"),
    BILL("Factures", "bill", "ReceiptLong"),
    MEDICINE("Médicaments", "medicine", "Medication"),
    DEBT("Dettes", "debt", "AccountBalanceWallet"),
    GOAL("Objectifs", "goal", "Flag");

    companion object {
        fun fromRouteKey(key: String?): ItemType {
            return entries.find { it.routeKey.equals(key, ignoreCase = true) } ?: ALL
        }
    }
}
