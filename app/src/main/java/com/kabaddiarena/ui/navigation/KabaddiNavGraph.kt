package com.kabaddiarena.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kabaddiarena.ui.auth.AuthScreen
import com.kabaddiarena.ui.auth.LoginScreen
import com.kabaddiarena.ui.auth.SignUpScreen
import com.kabaddiarena.ui.court.CourtLayoutScreen
import com.kabaddiarena.ui.defender.DefenderDashboardScreen
import com.kabaddiarena.ui.history.MatchHistoryScreen
import com.kabaddiarena.ui.home.HomeScreen
import com.kabaddiarena.ui.match.MatchStartScreen
import com.kabaddiarena.ui.performance.HeatmapAnalysisScreen
import com.kabaddiarena.ui.performance.HeatmapOverviewScreen
import com.kabaddiarena.ui.performance.LiveActionScreen
import com.kabaddiarena.ui.performance.PerformanceCardScreen
import com.kabaddiarena.ui.profile.ProfileScreen
import com.kabaddiarena.ui.raider.RaiderDashboardScreen
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun KabaddiNavGraph(
    navController: NavHostController,
    viewModel: KabaddiViewModel,
    innerPadding: PaddingValues   // ✅ received from Scaffold
) {
    NavHost(navController = navController, startDestination = Screen.Auth.route) {

        composable(Screen.Auth.route) {
            AuthScreen(
                viewModel = viewModel,
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel = viewModel,
                onSignUpSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Bottom-nav root destinations ──────────────────────────────────

        composable(Screen.Home.route) {
            HomeScreen(
                innerPadding = innerPadding,
                onStartMatch = { navController.navigate(Screen.MatchStart.route) },
                onViewHistory = { navController.navigate(Screen.MatchHistory.route) }
            )
        }

        composable(Screen.MatchStart.route) {
            MatchStartScreen(
                viewModel = viewModel,
                innerPadding = innerPadding,
                onMatchStarted = { matchId ->
                    navController.navigate(Screen.RaiderDashboard.createRoute(matchId))
                },
                onNavigateToHistory = { navController.navigate(Screen.MatchHistory.route) },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.MatchHistory.route) {
            MatchHistoryScreen(
                viewModel = viewModel,
                innerPadding = innerPadding,
                onMatchSelected = { matchId ->
                    navController.navigate(Screen.RaiderDashboard.createRoute(matchId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = viewModel,
                innerPadding = innerPadding,
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.HeatmapOverview.route) {
            HeatmapOverviewScreen(
                viewModel = viewModel,
                innerPadding = innerPadding
            )
        }

        // ── Match flow screens ────────────────────────────────────────────

        composable(
            route = Screen.RaiderDashboard.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: return@composable
            RaiderDashboardScreen(
                matchId = matchId,
                viewModel = viewModel,
                innerPadding = innerPadding,
                onNext = { navController.navigate(Screen.DefenderDashboard.createRoute(matchId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.DefenderDashboard.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: return@composable
            DefenderDashboardScreen(
                matchId = matchId,
                viewModel = viewModel,
                innerPadding = innerPadding,
                onNext = { navController.navigate(Screen.CourtLayout.createRoute(matchId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CourtLayout.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: return@composable
            CourtLayoutScreen(
                matchId = matchId,
                viewModel = viewModel,
                innerPadding = innerPadding,
                onNext = { navController.navigate(Screen.LiveAction.createRoute(matchId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.LiveAction.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: return@composable
            LiveActionScreen(
                matchId = matchId,
                viewModel = viewModel,
                innerPadding = innerPadding,
                onNext = { navController.navigate(Screen.PerformanceCard.createRoute(matchId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PerformanceCard.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: return@composable
            PerformanceCardScreen(
                matchId = matchId,
                viewModel = viewModel,
                innerPadding = innerPadding,
                onNext = { navController.navigate(Screen.HeatmapAnalysis.createRoute(matchId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.HeatmapAnalysis.route,
            arguments = listOf(navArgument("matchId") { type = NavType.IntType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getInt("matchId") ?: return@composable
            HeatmapAnalysisScreen(
                matchId = matchId,
                viewModel = viewModel,
                innerPadding = innerPadding,
                onNext = {
                    // Pop the entire match flow (Raider → Defender → Court → Live → Performance → Heatmap)
                    // off the back stack so that pressing Back from MatchHistory returns to Home,
                    // not back into the completed match screens.
                    navController.navigate(Screen.MatchHistory.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
