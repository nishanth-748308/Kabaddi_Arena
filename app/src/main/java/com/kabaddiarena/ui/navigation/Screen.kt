package com.kabaddiarena.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object MatchStart : Screen("match_start")
    object RaiderDashboard : Screen("raider_dashboard/{matchId}") {
        fun createRoute(matchId: Int) = "raider_dashboard/$matchId"
    }
    object DefenderDashboard : Screen("defender_dashboard/{matchId}") {
        fun createRoute(matchId: Int) = "defender_dashboard/$matchId"
    }
    object CourtLayout : Screen("court_layout/{matchId}") {
        fun createRoute(matchId: Int) = "court_layout/$matchId"
    }
    object LiveAction : Screen("live_action/{matchId}") {
        fun createRoute(matchId: Int) = "live_action/$matchId"
    }
    object PerformanceCard : Screen("performance_card/{matchId}") {
        fun createRoute(matchId: Int) = "performance_card/$matchId"
    }
    object HeatmapAnalysis : Screen("heatmap/{matchId}") {
        fun createRoute(matchId: Int) = "heatmap/$matchId"
    }
    object HeatmapOverview : Screen("heatmap_overview")
    object MatchHistory : Screen("match_history")
    object Profile : Screen("profile")
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

val bottomNavItems = listOf(
    BottomNavItem("Home",    Icons.Filled.Home,               Screen.Home),
    BottomNavItem("Match",   Icons.Filled.SportsMartialArts,  Screen.MatchStart),
    BottomNavItem("Heatmap", Icons.Filled.GridOn,             Screen.HeatmapOverview),
    BottomNavItem("History", Icons.Filled.History,            Screen.MatchHistory),
    BottomNavItem("Profile", Icons.Filled.Person,             Screen.Profile)
)
