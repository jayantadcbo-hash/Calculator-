package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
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
import com.example.ui.calculator.CalculatorScreen
import com.example.ui.calculator.CalculatorViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.vault.VaultDashboardScreen
import com.example.ui.vault.VaultViewModel
import com.example.ui.viewer.PhotoViewerScreen
import com.example.ui.viewer.VideoPlayerScreen

class MainActivity : ComponentActivity() {

    private val calculatorViewModel: CalculatorViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        calculatorViewModel = calculatorViewModel,
                        vaultViewModel = vaultViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    calculatorViewModel: CalculatorViewModel,
    vaultViewModel: VaultViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "calculator"
    ) {
        // 1. Standard Calculator Screen (Home Screen)
        composable(
            route = "calculator",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            }
        ) {
            CalculatorScreen(
                viewModel = calculatorViewModel,
                onUnlockVault = {
                    navController.navigate("vault_dashboard") {
                        popUpTo("calculator") { inclusive = false }
                    }
                }
            )
        }

        // 2. Hidden Vault Dashboard
        composable(
            route = "vault_dashboard",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(350)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(350)
                )
            }
        ) {
            VaultDashboardScreen(
                viewModel = vaultViewModel,
                onLockVault = {
                    navController.navigate("calculator") {
                        popUpTo("calculator") { inclusive = true }
                    }
                },
                onPhotoClick = { photoId ->
                    navController.navigate("photo_viewer/$photoId")
                },
                onVideoClick = { videoId ->
                    navController.navigate("video_player/$videoId")
                }
            )
        }

        // 3. Photo Viewer
        composable(
            route = "photo_viewer/{mediaId}",
            arguments = listOf(navArgument("mediaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: 0
            PhotoViewerScreen(
                mediaId = mediaId,
                viewModel = vaultViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 4. Video Player
        composable(
            route = "video_player/{mediaId}",
            arguments = listOf(navArgument("mediaId") { type = NavType.IntType })
        ) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: 0
            VideoPlayerScreen(
                mediaId = mediaId,
                viewModel = vaultViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
