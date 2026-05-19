package com.example.appsourciingm.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appsourciingm.data.local.TokenManager
import com.example.appsourciingm.ui.screen.LoginScreen

@Composable
fun AppNavGraph(tokenManager: TokenManager) {
    val navController = rememberNavController()

    val startDestination = if (tokenManager.getToken() != null) "home" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("home") {
            // TODO: Remplace par ton écran d'accueil réel (ex: BesoinScreen)
            // MainScreen(navController = navController)
        }
    }
}
