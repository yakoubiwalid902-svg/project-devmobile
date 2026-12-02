package com.example.project.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project.data.model.ItemType
import com.example.project.ui.components.AppDrawerContent
import com.example.project.ui.components.AppTopBar
import com.example.project.ui.screens.*
import com.example.project.ui.theme.ProjectTheme
import com.example.project.ui.viewmodel.AuthViewModel
import com.example.project.ui.viewmodel.DashboardViewModel
import com.example.project.ui.viewmodel.ItemsViewModel
import com.example.project.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel = viewModel(),
    dashboardViewModel: DashboardViewModel = viewModel(),
    itemsViewModel: ItemsViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

    ProjectTheme(darkTheme = isDarkMode) {
        val navController = rememberNavController()
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        val currentUser by authViewModel.currentUser.collectAsState()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

        LaunchedEffect(currentUser) {
            if (currentUser == null && currentRoute != Screen.Login.route && currentRoute != Screen.Register.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }

        val showNavigationBars = currentRoute != Screen.Login.route && currentRoute != Screen.Register.route

        val screenTitle = when {
            currentRoute == Screen.Dashboard.route -> "Tableau de bord"
            currentRoute == Screen.Settings.route -> "Paramètres"
            currentRoute.startsWith("items/") -> {
                val typeArg = navBackStackEntry?.arguments?.getString("type")
                val itemType = ItemType.fromRouteKey(typeArg)
                if (itemType == ItemType.ALL) "Tous les éléments" else itemType.labelFr
            }
            else -> "Assistant Personnel"
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = showNavigationBars,
            drawerContent = {
                AppDrawerContent(
                    currentRoute = currentRoute,
                    currentUser = currentUser,
                    onNavigateToCategory = { type ->
                        if (type == ItemType.ALL) {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Dashboard.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.ItemsList.createRoute(type))
                        }
                    },
                    onNavigateToSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onLogout = {
                        authViewModel.logout()
                    },
                    onCloseDrawer = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    if (showNavigationBars) {
                        AppTopBar(
                            title = screenTitle,
                            onOpenDrawer = {
                                scope.launch { drawerState.open() }
                            },
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = {
                                settingsViewModel.toggleDarkMode(!isDarkMode)
                            },
                            onRefresh = {
                                dashboardViewModel.loadDashboardData()
                                itemsViewModel.loadItems()
                            },
                            onLogout = {
                                authViewModel.logout()
                            }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = if (currentUser != null) Screen.Dashboard.route else Screen.Login.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(Screen.Login.route) {
                        LoginScreen(
                            authViewModel = authViewModel,
                            onNavigateToRegister = {
                                navController.navigate(Screen.Register.route)
                            },
                            onLoginSuccess = {
                                navController.navigate(Screen.Dashboard.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.Register.route) {
                        RegisterScreen(
                            authViewModel = authViewModel,
                            onNavigateToLogin = {
                                navController.navigate(Screen.Login.route)
                            },
                            onRegisterSuccess = {
                                navController.navigate(Screen.Dashboard.route) {
                                    popUpTo(Screen.Register.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.Dashboard.route) {
                        DashboardScreen(
                            dashboardViewModel = dashboardViewModel,
                            itemsViewModel = itemsViewModel,
                            currentUser = currentUser,
                            onNavigateToCategory = { type ->
                                navController.navigate(Screen.ItemsList.createRoute(type))
                            },
                            onEditItem = { item ->
                                navController.navigate(Screen.ItemsList.createRoute(item.getItemType()))
                            }
                        )
                    }

                    composable(
                        route = Screen.ItemsList.route,
                        arguments = listOf(navArgument("type") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val typeKey = backStackEntry.arguments?.getString("type")
                        val itemType = ItemType.fromRouteKey(typeKey)

                        ItemsListScreen(
                            categoryType = itemType,
                            itemsViewModel = itemsViewModel,
                            onEditItem = { _ -> }
                        )
                    }

                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            settingsViewModel = settingsViewModel,
                            authViewModel = authViewModel,
                            onLogout = {
                                authViewModel.logout()
                            }
                        )
                    }
                }
            }
        }
    }
}
