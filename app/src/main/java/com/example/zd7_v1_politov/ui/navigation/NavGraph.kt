package com.example.zd7_v1_politov.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.zd7_v1_politov.ui.screens.*

@Composable
fun AppNavGraph(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(navController, isDarkTheme, onThemeChange)
        }
        composable("home") {
            HomeScreen(navController, isDarkTheme, onThemeChange)
        }
        composable("tours/{country}") { backStackEntry ->
            val country = backStackEntry.arguments?.getString("country") ?: ""
            ToursScreen(country, navController)
        }
        composable("detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
            DetailScreen(id, navController)
        }
        composable("clients") {
            ClientScreen(navController)
        }
        composable("orders") {
            OrdersScreen(navController)
        }
    }
}