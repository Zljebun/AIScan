package com.aiscan.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aiscan.ui.capture.CaptureScreen
import com.aiscan.ui.processing.ProcessingScreen
import com.aiscan.ui.results.ResultsScreen

object Routes {
    const val CAPTURE = "capture"
    const val PROCESSING = "processing/{imageUri}"
    const val RESULTS = "results"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.CAPTURE) {
        composable(Routes.CAPTURE) {
            CaptureScreen(
                onImageSelected = { uri ->
                    val encoded = Uri.encode(uri.toString())
                    navController.navigate("processing/$encoded")
                }
            )
        }

        composable(
            route = Routes.PROCESSING,
            arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
        ) { backStackEntry ->
            val imageUri = backStackEntry.arguments?.getString("imageUri")?.let { Uri.decode(it) }
            ProcessingScreen(
                imageUri = imageUri ?: "",
                onComplete = { navController.navigate(Routes.RESULTS) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RESULTS) {
            ResultsScreen(
                onBack = { navController.popBackStack(Routes.CAPTURE, inclusive = false) }
            )
        }
    }
}
