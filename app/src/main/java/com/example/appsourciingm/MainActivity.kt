package com.example.appsourciingm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appsourciingm.ui.screen.*
import com.example.appsourciingm.ui.theme.AppSourciingMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            AppSourciingMTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSucces = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                navController = navController
            )
        }
        
        composable("home") {
            DashboardScreen(navController = navController)
        }

        composable("besoins") {
            BesoinScreen(
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("besoin_form") {
            BesoinFormScreen(
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable("candidats") {
            CandidatsScreen(
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Route unique pour le formulaire (création ou modification)
        composable(
            route = "candidat_form?candidatId={candidatId}",
            arguments = listOf(
                navArgument("candidatId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val candidatId = backStackEntry.arguments?.getString("candidatId")?.toIntOrNull()
            CandidatFormScreen(
                navController = navController,
                candidatId = candidatId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("props") {
            PropositionsScreen(
                navController = navController,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("scanning") {
            Scranningscreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
