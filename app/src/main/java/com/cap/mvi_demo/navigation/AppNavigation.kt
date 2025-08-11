package com.cap.mvi_demo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cap.mvi_demo.features.auth.presentation.login.LoginScreen
import com.cap.mvi_demo.core.navigation.NavigationRoutes

/**
 * Main navigation component following Clean Architecture + MVI principles
 * Self-contained within app module
 */
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = NavigationRoutes.LOGIN,
        modifier = modifier
    ) {
        composable(NavigationRoutes.LOGIN) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(NavigationRoutes.HOME) {
                        popUpTo(NavigationRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToForgotPassword = {
                    navController.navigate(NavigationRoutes.FORGOT_PASSWORD)
                }
            )
        }

        composable(NavigationRoutes.HOME) {
            // HomeScreen() - Will be implemented
        }

        composable(NavigationRoutes.REGISTER) {
            // RegisterScreen implementation - Will be implemented
        }

        composable(NavigationRoutes.FORGOT_PASSWORD) {
            // ForgotPasswordScreen implementation - Will be implemented
        }
    }
}
