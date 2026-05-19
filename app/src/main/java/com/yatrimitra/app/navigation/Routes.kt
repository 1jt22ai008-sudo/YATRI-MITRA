package com.yatrimitra.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Splash : Screen("splash"); data object Login : Screen("login"); data object Onboarding : Screen("onboarding"); data object Home : Screen("home")
    data object Report : Screen("report"); data object PumpTimer : Screen("pump"); data object AiTips : Screen("ai"); data object Notifications : Screen("notifications")
    data object Profile : Screen("profile"); data object Settings : Screen("settings"); data object RouteMap : Screen("map")
    data object CitySelection : Screen("city_selection"); data object RouteSelection : Screen("route_selection"); data object AutoSelection : Screen("auto_selection")
    data object LiveTracking : Screen("live_tracking")
}
data class BottomTab(val screen: Screen, val label: String, val icon: ImageVector)
val bottomTabs = listOf(BottomTab(Screen.Home, "Home", Icons.Default.Home), BottomTab(Screen.RouteMap, "Map", Icons.Default.Map), BottomTab(Screen.Report, "Reports", Icons.Default.Campaign), BottomTab(Screen.AiTips, "AI Tips", Icons.Default.Lightbulb), BottomTab(Screen.Profile, "Profile", Icons.Default.AccountCircle))
val mapTab = BottomTab(Screen.RouteMap, "Map", Icons.Default.Map)
