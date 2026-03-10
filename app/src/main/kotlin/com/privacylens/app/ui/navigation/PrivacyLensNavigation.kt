package com.privacylens.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.privacylens.app.ui.screens.DashboardScreen
import com.privacylens.app.ui.viewmodel.DashboardViewModel

@Composable
fun PrivacyLensNavigation(dashboardViewModel: DashboardViewModel) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(dashboardViewModel)
        }
        composable("app_detail/{packageName}") { backStackEntry ->
            val packageName = backStackEntry.arguments?.getString("packageName")
            // AppDetailScreen(packageName)
        }
        composable("alerts") {
            // AlertsScreen()
        }
    }
}
