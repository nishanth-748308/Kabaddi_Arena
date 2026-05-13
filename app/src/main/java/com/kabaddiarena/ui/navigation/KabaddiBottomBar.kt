package com.kabaddiarena.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.kabaddiarena.ui.KabaddiDark
import com.kabaddiarena.ui.KabaddiDarkSurface
import com.kabaddiarena.ui.KabaddiGold
import com.kabaddiarena.ui.KabaddiOrange

/** Routes where the bottom nav should be hidden (auth flow + match flow). */
private val hiddenRoutes = setOf(
    Screen.Auth.route,
    Screen.Login.route,
    Screen.SignUp.route
)

/**
 * Base route prefixes for parameterized match-flow screens that should
 * also hide the bottom nav (e.g. "raider_dashboard" matches
 * "raider_dashboard/{matchId}").
 */
private val hiddenRoutePrefixes = setOf(
    "raider_dashboard",
    "defender_dashboard",
    "court_layout",
    "live_action",
    "performance_card",
    "heatmap"          // covers heatmap/{matchId} (HeatmapAnalysis)
)

/**
 * Returns true if the bottom navigation bar should be shown for the
 * current destination.
 */
@Composable
fun shouldShowBottomBar(navController: NavController): Boolean {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: return false
    // Strip dynamic segments so "heatmap/{matchId}" → "heatmap"
    val baseRoute = currentRoute.substringBefore("/")
    return baseRoute !in hiddenRoutes && baseRoute !in hiddenRoutePrefixes
}

@Composable
fun KabaddiBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(KabaddiDark.copy(alpha = 0f), KabaddiDark)
                )
            )
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp)),
            containerColor = KabaddiDarkSurface,
            tonalElevation = 0.dp
        ) {
            bottomNavItems.forEach { item ->
                val isSelected = currentRoute == item.screen.route

                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            navController.navigate(item.screen.route) {
                                // Pop up to the nav graph root so the back stack never
                                // grows unbounded, even if Home isn't in the stack yet.
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isSelected) {
                                // Orange indicator pill above the icon
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(KabaddiOrange)
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(24.dp),
                                tint = if (isSelected) KabaddiOrange else Color.White.copy(alpha = 0.5f)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) KabaddiOrange else Color.White.copy(alpha = 0.5f)
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
