package com.example.tripplan.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tripplan.firebase.AuthManager
import com.example.tripplan.screens.HomeScreen
import com.example.tripplan.screens.LoginScreen
import com.example.tripplan.screens.SignUpScreen

// The name ("route") of every screen. Using constants avoids typos.
object Routes {
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val HOME = "home"
}

@Composable
fun AppNavigation() {
    // navController = the "driver" that moves between screens
    val navController = rememberNavController()

    // If the user already logged in before -> open Home. Otherwise -> Login.
    val startScreen = if (AuthManager.isLoggedIn()) Routes.HOME else Routes.LOGIN

    NavHost(navController = navController, startDestination = startScreen) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    // Go to Home and clear history, so "Back" doesn't return to Login
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onSignUpClick = { navController.navigate(Routes.SIGN_UP) }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onLoginClick = {
                    // If Login is behind us go back to it, otherwise open it
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.LOGIN)
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavItemClick = { label ->
                    // TEMPORARY: until we build the Profile screen,
                    // pressing "Profile" logs you out (so you can test Login again).
                    if (label == "Profile") {
                        AuthManager.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}