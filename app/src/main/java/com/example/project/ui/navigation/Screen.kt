package com.example.project.ui.navigation

import com.example.project.data.model.ItemType

/**
 * Définition des routes de navigation de l'application.
 */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object Settings : Screen("settings")
    data object ItemsList : Screen("items/{type}") {
        fun createRoute(type: ItemType): String = "items/${type.routeKey}"
    }
}
