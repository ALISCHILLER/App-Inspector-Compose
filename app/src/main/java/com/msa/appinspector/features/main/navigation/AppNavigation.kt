package com.msa.appinspector.features.main.navigation

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.msa.appinspector.features.main.ui.screens.*

@Composable
fun AppNavigation(
    windowSize: WindowSizeClass
) {
    val navController = rememberNavController()
    var selectedApp by remember { mutableStateOf<String?>(null) }

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onAppSelected = { app ->
                    selectedApp = app.packageName
                    navController.navigate("logs")
                },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable("logs") {
            if (selectedApp != null) {
                LogsScreen(
                    packageName = selectedApp!!,
                    onBack = { navController.popBackStack() }
                )
            } else {
                navController.popBackStack()
            }
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("analytics") {
            AnalyticsScreen(
                packageName = selectedApp ?: "",
                onBack = { navController.popBackStack() }
            )
        }
    }
}