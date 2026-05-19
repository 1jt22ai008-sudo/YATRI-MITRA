package com.yatrimitra.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Map
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.yatrimitra.app.presentation.screens.*

@Composable
fun YatriMitraNavGraph() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination
    val currentRoute = current?.route.orEmpty()
    val routeId = entry?.arguments?.getString("routeId") ?: "blr_a1"
    val autoId = entry?.arguments?.getString("autoId") ?: "sim_${routeId}_0"
    val showBottom = currentRoute == Screen.Profile.route ||
        currentRoute == Screen.RouteMap.route ||
        currentRoute.startsWith("map") ||
        currentRoute.startsWith("auto_selection") ||
        currentRoute.startsWith("live_tracking")
    Scaffold(bottomBar = {
        if (showBottom) {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                tonalElevation = 10.dp
            ) {
                listOf(
                    Triple(Screen.Profile.route, "Profile", Icons.Default.AccountCircle),
                    Triple("map/$routeId", "Maps", Icons.Default.Map),
                    Triple("auto_selection/$routeId", "Autos", Icons.Default.LocalTaxi),
                    Triple("live_tracking/$routeId/$autoId", "Tracking", Icons.Default.LocationOn)
                ).forEach { tab ->
                    val selected = when (tab.first.substringBefore('/')) {
                        Screen.Profile.route -> currentRoute == Screen.Profile.route
                        "map" -> currentRoute.startsWith("map")
                        "auto_selection" -> currentRoute.startsWith("auto_selection")
                        "live_tracking" -> currentRoute.startsWith("live_tracking")
                        else -> false
                    }
                    NavigationBarItem(
                        selected,
                        { nav.navigate(tab.first) { launchSingleTop = true; restoreState = true } },
                        icon = { Icon(tab.third, tab.second) },
                        label = { Text(tab.second) },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    )
                }
            }
        }
    }) { padding ->
        NavHost(nav, Screen.Splash.route, Modifier.padding(padding)) {
            composable(Screen.Splash.route) { SplashScreen(nav) }; composable(Screen.Login.route) { LoginScreen(nav) }; composable(Screen.Onboarding.route) { OnboardingScreen(nav) }
            composable(Screen.CitySelection.route) { CitySelectionScreen(nav) }
            composable("route_selection/{cityId}", arguments = listOf(navArgument("cityId") { type = NavType.StringType })) {
                RouteSelectionScreen(nav, it.arguments?.getString("cityId") ?: "bengaluru")
            }
            composable("auto_selection/{routeId}", arguments = listOf(navArgument("routeId") { type = NavType.StringType })) {
                AutoSelectionScreen(nav, it.arguments?.getString("routeId") ?: "blr_a1")
            }
            composable(
                "live_tracking/{routeId}/{autoId}",
                arguments = listOf(navArgument("routeId") { type = NavType.StringType }, navArgument("autoId") { type = NavType.StringType })
            ) {
                LiveTrackingScreen(nav, it.arguments?.getString("routeId") ?: "blr_a1", it.arguments?.getString("autoId") ?: "sim_blr_a1_0")
            }
            composable("map/{routeId}", arguments = listOf(navArgument("routeId") { type = NavType.StringType })) {
                RouteMapScreen(it.arguments?.getString("routeId") ?: "blr_a1", nav)
            }
            composable(Screen.Home.route) { HomeScreen(nav) }; composable(Screen.Report.route) { ReportScreen(nav) }; composable(Screen.PumpTimer.route) { PumpTimerScreen() }
            composable(Screen.AiTips.route) { AiTipsScreen() }; composable(Screen.Notifications.route) { NotificationsScreen() }; composable(Screen.Profile.route) { ProfileScreen(nav) }
            composable(Screen.Settings.route) { SettingsScreen(nav) }; composable(Screen.RouteMap.route) { RouteMapScreen(navController = nav) }
        }
    }
}
