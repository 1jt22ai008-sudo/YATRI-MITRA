package com.yatrimitra.app.presentation.screens

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.IntOffset
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.yatrimitra.app.BuildConfig
import com.yatrimitra.app.data.model.RouteInfo
import com.yatrimitra.app.data.model.StopInfo
import com.yatrimitra.app.data.model.VehicleStatus
import com.yatrimitra.app.navigation.Screen
import com.yatrimitra.app.ui.components.*
import com.yatrimitra.app.util.ConfigValidator
import com.yatrimitra.app.viewmodel.*
import kotlinx.coroutines.delay
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { delay(800); navController.navigate(Screen.Login.route) { popUpTo(Screen.Splash.route) { inclusive = true } } }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1F6B3A), Color(0xFF0288D1)))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.DirectionsBus, null, tint = Color.White, modifier = Modifier.size(76.dp)); Text("YatriMitra", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Black); Text("Smart rural shared-auto tracking", color = Color.White) }
    }
}

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var userStartedAuth by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val googleClient = remember { GoogleSignIn.getClient(context, GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestIdToken(BuildConfig.WEB_CLIENT_ID).requestEmail().build()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) GoogleSignIn.getSignedInAccountFromIntent(it.data).result.idToken?.let { token -> userStartedAuth = true; viewModel.loginWithGoogleToken(token) }
    }
    LaunchedEffect(state.isLoggedIn, userStartedAuth) { if (state.isLoggedIn && userStartedAuth) navController.navigate(Screen.CitySelection.route) { popUpTo(Screen.Login.route) { inclusive = true } } }
    LazyColumn(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF061B17), Color(0xFF0D7C66), Color(0xFFF5B642)))),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(Modifier.padding(top = 36.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(76.dp).background(Color.White.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.LocalTaxi, null, tint = Color.White, modifier = Modifier.size(44.dp))
                }
                Text("Yatri-Mitra", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Black)
                Text("Track shared autos live across your city", color = Color.White.copy(alpha = 0.82f), fontSize = 18.sp, lineHeight = 24.sp)
            }
        }
        item { Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f))) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Continue with phone", fontSize = 24.sp, fontWeight = FontWeight.Black)
            OutlinedTextField(
                phone,
                { phone = it.filter { char -> char.isDigit() }.take(10) },
                label = { Text("10 digit mobile number") },
                leadingIcon = { Text("+91", fontWeight = FontWeight.Bold, color = Color(0xFF111816)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = loginFieldColors()
            )
            PrimaryAction("Send OTP", !state.loading && phone.length == 10) { viewModel.sendPhoneOtp(phone) }
            if (state.otpSent) {
                Text("OTP sent to ${state.normalizedPhone}", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    otp,
                    { otp = it.filter { char -> char.isDigit() }.take(6) },
                    label = { Text("OTP") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = loginFieldColors()
                )
                PrimaryAction("Verify and continue", !state.loading && otp.length >= 6) { userStartedAuth = true; viewModel.verifyPhoneOtp(otp) }
            }
            Button(
                onClick = { userStartedAuth = true; launcher.launch(googleClient.signInIntent) },
                modifier = Modifier.fillMaxWidth(),
                enabled = ConfigValidator.isGoogleSignInConfigured(),
                shape = RoundedCornerShape(18.dp)
            ) { Text("Continue with Google", Modifier.padding(vertical = 10.dp), fontSize = 18.sp) }
            if (!ConfigValidator.isGoogleSignInConfigured()) {
                Text("Google sign-in needs WEB_CLIENT_ID in local.properties.", color = MaterialTheme.colorScheme.error)
            }
            if (state.loading) LoadingState("Signing in")
            if (state.error.isNotBlank()) ErrorState(state.error) { viewModel.sendPhoneOtp(phone.ifBlank { "+919019474494" }) }
        } } }
    }
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFF111816),
    unfocusedTextColor = Color(0xFF111816),
    focusedLabelColor = Color(0xFF0D7C66),
    unfocusedLabelColor = Color(0xFF33413D),
    cursorColor = Color(0xFF0D7C66),
    focusedBorderColor = Color(0xFF0D7C66),
    unfocusedBorderColor = Color(0xFF71807A)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(navController: NavController, viewModel: OnboardingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val route = state.routes.first { it.id == state.selectedRouteId }
    var routeOpen by remember { mutableStateOf(false) }; var stopOpen by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item { AppHeader("Choose your route", "Select your usual route and stop") }
        item { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ExposedDropdownMenuBox(routeOpen, { routeOpen = it }) { OutlinedTextField(route.name, {}, readOnly = true, label = { Text("Route") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(routeOpen) }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(routeOpen, { routeOpen = false }) { state.routes.forEach { DropdownMenuItem(text = { Text(it.name) }, onClick = { viewModel.selectRoute(it.id); routeOpen = false }) } } }
            ExposedDropdownMenuBox(stopOpen, { stopOpen = it }) { OutlinedTextField(route.stops.first { it.id == state.selectedStopId }.name, {}, readOnly = true, label = { Text("Preferred stop") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stopOpen) }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(stopOpen, { stopOpen = false }) { route.stops.forEach { DropdownMenuItem(text = { Text(it.name) }, onClick = { viewModel.selectStop(it.id); stopOpen = false }) } } }
            PrimaryAction("Save and start tracking") { viewModel.save { navController.navigate(Screen.Home.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } } } }
        } }
    }
}

@Composable
fun CitySelectionScreen(navController: NavController, viewModel: HomeViewModel = hiltViewModel()) {
    val simulation by viewModel.simulationState.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF7F9F6)),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            FlowHeader(
                title = "Choose your city",
                subtitle = "Live shared-auto routes near you",
                icon = Icons.Default.LocationCity
            )
        }
        items(simulation.cities, key = { it.id }) { city ->
            val activeRoutes = simulation.routes.filter { it.cityId == city.id }
            val activeAutos = simulation.vehicles.count { vehicle -> activeRoutes.any { it.id == vehicle.routeId } }
            AnimatedFlowCard(onClick = {
                viewModel.selectSimulationCity(city.id)
                navController.navigate("route_selection/${city.id}")
            }) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(58.dp).background(Brush.linearGradient(listOf(Color(0xFF0D7C66), Color(0xFFFFC857))), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.LocationCity, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(city.name, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("${activeRoutes.size} routes - $activeAutos autos live", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f), fontWeight = FontWeight.SemiBold)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun RouteSelectionScreen(navController: NavController, cityId: String, viewModel: HomeViewModel = hiltViewModel()) {
    val simulation by viewModel.simulationState.collectAsState()
    val selectedCity = simulation.cities.firstOrNull { it.id == cityId } ?: simulation.cities.first()
    val cityRoutes = simulation.routes.filter { it.cityId == cityId }
    LaunchedEffect(cityId) { viewModel.selectSimulationCity(cityId) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF7F9F6)),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BackFlowHeader(
                title = selectedCity.name,
                subtitle = "Select a shared-auto route",
                icon = Icons.Default.Route,
                onBack = { navController.popBackStack() }
            )
        }
        items(cityRoutes, key = { it.id }) { route ->
            val activeAutos = simulation.vehicles.count { it.routeId == route.id }
            val start = route.stops.firstOrNull()?.name.orEmpty()
            val end = route.stops.lastOrNull()?.name.orEmpty()
            val minutes = estimatedRouteMinutes(route)
            AnimatedFlowCard(onClick = {
                viewModel.selectSimulationRoute(route.id)
                navController.navigate("auto_selection/${route.id}")
            }) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val routeTint = routeUiColor(route)
                        Box(Modifier.size(48.dp).background(routeTint.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Route, contentDescription = null, tint = routeTint)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(route.name, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            Text("$start to $end", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f), fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FlowMetric("Start", start, Modifier.weight(1f))
                        FlowMetric("End", end, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FlowMetric("Autos", "$activeAutos active", Modifier.weight(1f))
                        FlowMetric("Route time", "$minutes min", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun AutoSelectionScreen(navController: NavController, routeId: String, viewModel: HomeViewModel = hiltViewModel()) {
    val simulation by viewModel.simulationState.collectAsState()
    val route = simulation.routes.firstOrNull { it.id == routeId } ?: simulation.routes.first()
    val routeVehicles = simulation.vehicles.filter { it.routeId == route.id }
    LaunchedEffect(routeId) { viewModel.selectSimulationRoute(routeId) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF7F9F6)),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BackFlowHeader(
                title = route.name,
                subtitle = "Choose one live auto to track",
                icon = Icons.Default.LocalTaxi,
                onBack = { navController.popBackStack() }
            )
        }
        items(routeVehicles, key = { it.id }) { vehicle ->
            val currentStop = currentStopFor(vehicle, route)
            val selected = vehicle.id == simulation.selectedAutoId
            AnimatedFlowCard(onClick = {
                viewModel.selectSimulationVehicle(vehicle.id)
                navController.navigate("live_tracking/${route.id}/${vehicle.id}")
            }) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(54.dp).background(if (selected) Color(0xFF0D7C66) else Color(0xFFFFC857), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.LocalTaxi, contentDescription = null, tint = if (selected) Color.White else Color.Black)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(vehicle.label, fontSize = 21.sp, fontWeight = FontWeight.Black)
                            Text("Driver ${vehicle.driverName}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f), fontWeight = FontWeight.SemiBold)
                        }
                        StatusPill(if (selected) "SELECTED" else "LIVE", true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FlowMetric("Occupancy", "${vehicle.occupancy}/${vehicle.capacity}", Modifier.weight(1f))
                        FlowMetric("Current stop", currentStop.name, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FlowMetric("ETA", formatEta(vehicle.etaDisplaySeconds), Modifier.weight(1f))
                        FlowMetric("Speed", "${vehicle.speedKmph.toInt()} km/h", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun LiveTrackingScreen(navController: NavController, routeId: String, autoId: String, viewModel: HomeViewModel = hiltViewModel()) {
    val simulation by viewModel.simulationState.collectAsState()
    val route = simulation.routes.firstOrNull { it.id == routeId } ?: simulation.route
    val routeVehicles = simulation.vehicles.filter { it.routeId == route.id }
    val selected = simulation.vehicles.firstOrNull { it.id == autoId } ?: simulation.selectedVehicle
    val displaySimulation = simulation.copy(selectedCityId = route.cityId, selectedRouteId = route.id, selectedAutoId = selected?.id ?: autoId)
    LaunchedEffect(routeId, autoId) {
        viewModel.selectSimulationRoute(routeId)
        viewModel.selectSimulationVehicle(autoId)
    }
    LaunchedEffect(selected?.id, routeVehicles, routeId) {
        if (selected == null || selected.routeId != routeId) routeVehicles.firstOrNull()?.let { viewModel.selectSimulationVehicle(it.id) }
    }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        SimulatedOsmTrackingMap(
            simulation = displaySimulation,
            modifier = Modifier.fillMaxSize(),
            onSelectVehicle = viewModel::selectSimulationVehicle,
            onSelectStop = viewModel::selectSimulationStop,
            trackOnlySelected = true
        )
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.padding(16.dp).size(48.dp).background(Color.White.copy(alpha = 0.92f), CircleShape)
        ) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            tonalElevation = 10.dp,
            shadowElevation = 18.dp
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Live tracking", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f), fontWeight = FontWeight.Bold)
                        Text(selected?.label ?: "Finding auto", fontSize = 28.sp, fontWeight = FontWeight.Black)
                    }
                    FilledTonalButton(onClick = viewModel::toggleSimulation, shape = RoundedCornerShape(16.dp)) {
                        Icon(if (displaySimulation.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Text(if (displaySimulation.isRunning) "Pause" else "Resume")
                    }
                }
                selected?.let { auto ->
                    val current = currentStopFor(auto, route)
                    val next = nextStopFor(auto, route)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FlowMetric("Current stop", current.name, Modifier.weight(1f))
                        FlowMetric("Next stop", next.name, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FlowMetric("ETA countdown", formatEta(auto.etaDisplaySeconds), Modifier.weight(1f))
                        FlowMetric("Speed", "${auto.speedKmph.toInt()} km/h", Modifier.weight(1f))
                    }
                    SelectedAutoSummary(
                        vehicle = auto,
                        simulation = displaySimulation,
                        onToggleFollow = viewModel::toggleFollowSelectedVehicle,
                        onClearSelection = { navController.navigate("auto_selection/${route.id}") { popUpTo("auto_selection/${route.id}") { inclusive = true } } }
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowHeader(title: String, subtitle: String, icon: ImageVector) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(64.dp).background(Color(0xFF0D7C66), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Text(title, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color(0xFF081F1A))
        Text(subtitle, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF52615C))
    }
}

@Composable
private fun BackFlowHeader(title: String, subtitle: String, icon: ImageVector, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(46.dp).background(Color.White, CircleShape)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Box(Modifier.size(46.dp).background(Color(0xFF0D7C66), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
        }
        Text(title, fontSize = 29.sp, fontWeight = FontWeight.Black, color = Color(0xFF081F1A))
        Text(subtitle, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF52615C))
    }
}

@Composable
private fun AnimatedFlowCard(onClick: () -> Unit, content: @Composable () -> Unit) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, label = "flowCardScale")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            },
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        content()
    }
}

@Composable
private fun FlowMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Color(0xFFF1F5F2), RoundedCornerShape(15.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Color(0xFF64706B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(value.ifBlank { "-" }, color = Color(0xFF10221E), fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 2)
    }
}

@Composable
private fun MovingAutoMapOverlay(vehicle: SimulationVehicle, route: RouteInfo, modifier: Modifier = Modifier) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val routeLengthKm = route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
    val routeOffsets = if (size.width > 0 && size.height > 0) {
        routePointsForSize(size.width.toFloat(), size.height.toFloat(), route.stops, routeLengthKm)
    } else {
        emptyList()
    }
    val point = if (routeOffsets.isNotEmpty()) {
        vehiclePoint(vehicle.kilometer, route.stops, routeOffsets, routeLengthKm)
    } else {
        Offset.Zero
    }
    Box(modifier.onSizeChanged { size = it }) {
        if (routeOffsets.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (point.x - 32.dp.toPx()).toInt().coerceIn(0, (size.width - 64).coerceAtLeast(0)),
                            (point.y - 32.dp.toPx()).toInt().coerceIn(0, (size.height - 64).coerceAtLeast(0))
                        )
                    }
                    .size(64.dp)
                    .background(Color(0xFFFFC857), CircleShape)
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🛺", fontSize = 34.sp)
            }
        }
    }
}

private fun estimatedRouteMinutes(route: RouteInfo): Int {
    val lengthKm = route.stops.maxOfOrNull { it.kilometer } ?: 0.0
    return ceil((lengthKm / 22.0) * 60.0).toInt().coerceAtLeast(8)
}

private fun routeUiColor(route: RouteInfo): Color = Color(
    red = ((route.color shr 16) and 0xFF) / 255f,
    green = ((route.color shr 8) and 0xFF) / 255f,
    blue = (route.color and 0xFF) / 255f,
    alpha = 1f
)

@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val simulation by viewModel.simulationState.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 34.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ReferenceTrackingHeader(simulation) }
        item {
            CitySelectorRow(
                simulation = simulation,
                onSelectCity = viewModel::selectSimulationCity
            )
        }
        item {
            Button(
                onClick = viewModel::toggleSimulation,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black)
            ) {
                Text(if (simulation.isRunning) "Stop Tracking" else "Start Tracking", fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        }
        item {
            Card(Modifier.fillMaxWidth().height(430.dp), shape = RoundedCornerShape(24.dp)) {
                SimulatedOsmTrackingMap(
                    simulation = simulation,
                    modifier = Modifier.fillMaxSize(),
                    onSelectVehicle = viewModel::selectSimulationVehicle,
                    onSelectStop = viewModel::selectSimulationStop
                )
            }
        }
        item { Text("Available Vehicles in ${simulation.city.name}", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black) }
        items(simulation.cityVehicles, key = { it.id }) { vehicle ->
            val route = simulation.routes.firstOrNull { it.id == vehicle.routeId } ?: simulation.route
            ReferenceVehicleCard(
                vehicle = vehicle,
                route = route,
                selectedStop = simulation.selectedStop,
                selected = vehicle.id == simulation.selectedVehicle?.id,
                best = vehicle.id == simulation.nearestVehicle?.id,
                onSelect = { viewModel.selectSimulationVehicle(vehicle.id) }
            )
        }
        item {
            if (simulation.selectedVehicle != null) {
                SelectedAutoSummary(
                    vehicle = simulation.selectedVehicle!!,
                    simulation = simulation,
                    onToggleFollow = viewModel::toggleFollowSelectedVehicle,
                    onClearSelection = viewModel::clearSimulationVehicleSelection
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Status: ", color = if (simulation.isRunning) Color(0xFF4CAF50) else Color(0xFFFF5252), fontSize = 18.sp)
                Text(if (simulation.isRunning) "Running" else "Paused", color = if (simulation.isRunning) Color(0xFF4CAF50) else Color(0xFFFF5252), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (state.error.isNotBlank()) {
            item { ErrorState(state.error) { viewModel.observe() } }
        }
    }
}

@Composable
private fun ReferenceTrackingHeader(simulation: SimulationUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Yatri-Mitra", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black)
        Text("Instant Ride Arrival App\n(Shared Mobility)", color = Color.White.copy(alpha = 0.82f), fontSize = 20.sp, lineHeight = 28.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("🛺", fontSize = 52.sp)
            Column {
                Text("Live Tracking", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
                Text("${simulation.city.name} • ${simulation.route.stops.first().name} → ${simulation.route.stops.last().name}", color = Color.White.copy(alpha = 0.78f), fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun CitySelectorRow(simulation: SimulationUiState, onSelectCity: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Select City", color = Color.White.copy(alpha = 0.78f), fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            simulation.cities.take(5).forEach { city ->
                val selected = city.id == simulation.selectedCityId
                AssistChip(
                    onClick = { onSelectCity(city.id) },
                    label = { Text(city.name, fontWeight = FontWeight.Bold) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selected) Color(0xFFFFC107) else Color(0xFF1E1E1E),
                        labelColor = if (selected) Color.Black else Color.White
                    )
                )
            }
        }
        if (simulation.recentCityIds.size > 1) {
            Text(
                "Recent: ${simulation.recentCityIds.mapNotNull { id -> simulation.cities.firstOrNull { it.id == id }?.name }.joinToString()}",
                color = Color.White.copy(alpha = 0.48f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ReferenceVehicleCard(
    vehicle: SimulationVehicle,
    route: RouteInfo,
    selectedStop: StopInfo,
    selected: Boolean,
    best: Boolean,
    onSelect: () -> Unit
) {
    val progress = (vehicle.kilometer / (route.stops.maxOfOrNull { it.kilometer } ?: 1.0)).coerceIn(0.0, 1.0)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(if (selected) 10.dp else 4.dp)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🛺", fontSize = 34.sp)
            Column(Modifier.weight(1f)) {
                Text(vehicle.label, color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("ETA: ${formatEta(vehicle.etaDisplaySeconds)}", color = Color(0xFF6E6E76), fontSize = 14.sp)
                Text("Progress: ${(progress * 100).toInt()}%", color = Color(0xFF8A8A92), fontSize = 14.sp)
                if (best) Text("★ Best Recommended", color = Color(0xFF6AD15F), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Button(
                onClick = onSelect,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black)
            ) { Text("View Details", fontWeight = FontWeight.Bold) }
            Box(Modifier.size(20.dp).background(if (selected) Color(0xFF4CAF50) else Color(0xFF7BC950), CircleShape))
        }
    }
}

@Composable
private fun FloatingRouteCard(simulation: SimulationUiState, loading: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f)) {
                Text(simulation.route.name, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Text("${simulation.vehicles.size} autos live - Stop: ${simulation.selectedStop.name}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f), fontWeight = FontWeight.SemiBold)
            }
            StatusPill(if (loading) "SYNC" else if (simulation.isRunning) "LIVE" else "PAUSED", simulation.isRunning && !loading)
        }
    }
}

@Composable
private fun UberTrackingSheet(
    simulation: SimulationUiState,
    reportsCount: Int,
    error: String,
    onPreviousStop: () -> Unit,
    onNextStop: () -> Unit,
    onToggleRunning: () -> Unit,
    onToggleFollow: () -> Unit,
    onClearSelection: () -> Unit,
    onReportAvailable: () -> Unit,
    onReportDelay: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedAuto = simulation.selectedVehicle
    val nearestAuto = simulation.nearestVehicle
    val eta = selectedAuto?.let { etaMinutes(it, simulation.route, simulation.selectedStop) } ?: simulation.etaMinutes
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        tonalElevation = 10.dp,
        shadowElevation = 18.dp
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.align(Alignment.CenterHorizontally).width(44.dp).height(5.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f), RoundedCornerShape(99.dp)))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(if (selectedAuto == null) "Nearest auto arriving in" else "Selected auto arriving in", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f), fontWeight = FontWeight.Bold)
                    Text("$eta min", fontSize = 34.sp, fontWeight = FontWeight.Black)
                    Text("Selected stop: ${simulation.selectedStop.name}", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                }
                FilledTonalButton(onClick = onToggleRunning, shape = RoundedCornerShape(18.dp)) {
                    Icon(if (simulation.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                    Text(if (simulation.isRunning) "Pause" else "Resume")
                }
            }
            if (selectedAuto == null && nearestAuto != null) {
                Text("Tap any moving auto on the map to track only that vehicle.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f), fontWeight = FontWeight.SemiBold)
            }
            selectedAuto?.let { auto ->
                SelectedAutoSummary(
                    vehicle = auto,
                    simulation = simulation,
                    onToggleFollow = onToggleFollow,
                    onClearSelection = onClearSelection
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onPreviousStop, Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.ChevronLeft, null); Text("Prev stop") }
                OutlinedButton(onNextStop, Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(16.dp)) { Text("Next stop"); Icon(Icons.Default.ChevronRight, null) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onReportAvailable, Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) { Text("Available") }
                Button(onReportDelay, Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) { Text("Report delay") }
            }
            if (error.isNotBlank()) ErrorState(error, onRetry)
            Text("$reportsCount community reports synced", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SelectedAutoSummary(
    vehicle: SimulationVehicle,
    simulation: SimulationUiState,
    onToggleFollow: () -> Unit,
    onClearSelection: () -> Unit
) {
    val currentStop = currentStopFor(vehicle, simulation.route)
    val nextStop = nextStopFor(vehicle, simulation.route)
    val nextStops = nextStopsFor(vehicle, simulation.route, 3)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.LocalTaxi, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Auto ID ${vehicle.label}", fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text("${simulation.route.name} - Driver ${vehicle.driverName}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f))
                }
                IconButton(onClick = onClearSelection) { Icon(Icons.Default.Close, contentDescription = "Clear selection") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                LightMetric("Speed", "${vehicle.speedKmph.toInt()} km/h", Modifier.weight(1f))
                LightMetric("Seats", "${vehicle.occupancy}/${vehicle.capacity}", Modifier.weight(1f))
                LightMetric("ETA", formatEta(vehicle.etaDisplaySeconds), Modifier.weight(1f))
            }
            Text("Current: ${currentStop.name}   Next: ${nextStop.name}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                nextStops.forEach { stop ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                        Text(stop.name, Modifier.weight(1f).padding(start = 6.dp), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(formatEta(etaSeconds(vehicle, simulation.route, stop)), fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
            OccupancyBarLight(vehicle.occupancy, vehicle.capacity)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Follow vehicle", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Switch(checked = simulation.followSelectedVehicle, onCheckedChange = { onToggleFollow() })
            }
        }
    }
}

@Composable
private fun LightMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f), RoundedCornerShape(15.dp)).padding(10.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(value, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
}

@Composable
private fun OccupancyBarLight(occupancy: Int, capacity: Int) {
    val progress by animateFloatAsState((occupancy.toFloat() / capacity.coerceAtLeast(1)).coerceIn(0f, 1f), label = "lightOccupancy")
    Box(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f), RoundedCornerShape(99.dp))) {
        Box(Modifier.fillMaxWidth(progress).height(8.dp).background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)), RoundedCornerShape(99.dp)))
    }
}

@Composable
private fun SimulatedOsmTrackingMap(
    simulation: SimulationUiState,
    modifier: Modifier = Modifier,
    onSelectVehicle: (String) -> Unit,
    onSelectStop: (String) -> Unit,
    trackOnlySelected: Boolean = false
) {
    val context = LocalContext.current
    val visibleRoutes = if (trackOnlySelected) listOf(simulation.route) else simulation.cityRoutes
    val visibleVehicles = if (trackOnlySelected) listOfNotNull(simulation.selectedVehicle) else simulation.cityVehicles
    val routePointsById = remember(visibleRoutes) { visibleRoutes.associate { it.id to realisticRoutePoints(it) } }
    val selectedVehicle = simulation.selectedVehicle
    val markerCache = remember { mutableMapOf<String, BitmapDrawable>() }
    AndroidView(
        modifier = modifier,
        factory = {
            Configuration.getInstance().userAgentValue = context.packageName
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(14.2)
                controller.setCenter(GeoPoint(simulation.city.centerLatitude, simulation.city.centerLongitude))
            }
        },
        update = { mapView ->
            mapView.overlays.clear()
            visibleRoutes.forEach { route ->
                val routePoints = routePointsById[route.id].orEmpty()
                if (routePoints.size >= 2) {
                    mapView.overlays.add(Polyline().apply {
                        setPoints(routePoints)
                        outlinePaint.color = android.graphics.Color.argb(70, 10, 20, 18)
                        outlinePaint.strokeWidth = 22f
                    })
                    mapView.overlays.add(Polyline().apply {
                        setPoints(routePoints)
                        outlinePaint.color = routeColor(route)
                        outlinePaint.strokeWidth = if (route.id == simulation.route.id) 10f else 6f
                    })
                    if (trackOnlySelected && selectedVehicle?.routeId == route.id) {
                        val progressPoints = progressRoutePoints(route, selectedVehicle, routePoints)
                        if (progressPoints.size >= 2) {
                            mapView.overlays.add(Polyline().apply {
                                setPoints(progressPoints)
                                outlinePaint.color = android.graphics.Color.rgb(255, 193, 7)
                                outlinePaint.strokeWidth = 14f
                            })
                        }
                    }
                }
                if (!trackOnlySelected) {
                    route.stops.forEach { stop ->
                        val selected = route.id == simulation.route.id && stop.id == simulation.selectedStop.id
                        mapView.overlays.add(Marker(mapView).apply {
                            position = stop.toGeoPoint()
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = stop.name
                            snippet = if (selected) "Selected stop - ETA target" else "${route.name} - ${stop.kilometer} km"
                            alpha = if (selected) 1f else 0.64f
                            setOnMarkerClickListener { _, _ ->
                                onSelectStop(stop.id)
                                true
                            }
                        })
                    }
                }
            }

            visibleVehicles.forEach { vehicle ->
                val selected = vehicle.id == selectedVehicle?.id
                val route = simulation.routes.firstOrNull { it.id == vehicle.routeId } ?: simulation.route
                val point = vehicle.toGeoPoint(route)
                val color = autoMarkerColor(visibleVehicles.indexOf(vehicle))
                val cacheKey = "${vehicle.id}-$selected-${vehicle.occupancy}-${vehicle.capacity}-$color-${trackOnlySelected}"
                mapView.overlays.add(Marker(mapView).apply {
                    position = point
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = vehicle.label
                    snippet = "${route.name} - ${etaMinutes(vehicle, route, simulation.selectedStop)} min to ${simulation.selectedStop.name}"
                    alpha = if (selected || selectedVehicle == null) 1f else 0.58f
                    rotation = vehicle.headingDegrees(route).toFloat()
                    icon = markerCache.getOrPut(cacheKey) {
                        createAutoMarkerDrawable(context, vehicle, color, selected)
                    }
                    setOnMarkerClickListener { _, _ ->
                        onSelectVehicle(vehicle.id)
                        if (simulation.followSelectedVehicle) mapView.controller.animateTo(point)
                        true
                    }
                })
            }

            if (trackOnlySelected && selectedVehicle != null) {
                mapView.controller.setZoom(16.4)
                val route = simulation.routes.firstOrNull { it.id == selectedVehicle.routeId } ?: simulation.route
                mapView.controller.animateTo(selectedVehicle.toGeoPoint(route))
            } else if (simulation.followSelectedVehicle && selectedVehicle != null) {
                val route = simulation.routes.firstOrNull { it.id == selectedVehicle.routeId } ?: simulation.route
                mapView.controller.animateTo(selectedVehicle.toGeoPoint(route))
            } else if (selectedVehicle == null) {
                mapView.controller.animateTo(GeoPoint(simulation.city.centerLatitude, simulation.city.centerLongitude))
            }
            mapView.invalidate()
        }
    )
}

@Composable
private fun Project84DemoCard(
    simulation: SimulationUiState,
    onPreviousStop: () -> Unit,
    onNextStop: () -> Unit,
    onToggleRunning: () -> Unit,
    onSelectVehicle: (String) -> Unit
) {
    val selectedAuto = simulation.selectedVehicle ?: simulation.nearestVehicle
    val pulse by rememberInfiniteTransition(label = "trackingPulse").animateFloat(
        initialValue = 0.72f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Card(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(56.dp)
                        .background(
                            Brush.radialGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.30f), Color.Transparent)),
                            CircleShape
                        )
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Realtime tracking", fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text(
                        "${simulation.vehicles.size} active autos on ${simulation.route.name}",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                StatusPill(if (simulation.isRunning) "LIVE" else "PAUSED", simulation.isRunning)
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF091C18)),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(Modifier.background(Brush.verticalGradient(listOf(Color(0xFF0B211D), Color(0xFF06120F))))) {
                    Row(
                        Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Destination stop", color = Color.White.copy(alpha = 0.66f), fontWeight = FontWeight.Bold)
                            Text(simulation.selectedStop.name, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            Text(
                                selectedAuto?.let { "Tracking ${it.label} with ${it.occupancy}/${it.capacity} seats filled" } ?: "Waiting for live vehicle",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ARRIVAL", color = Color.White.copy(alpha = 0.66f), fontWeight = FontWeight.Bold)
                            Text(
                                "${selectedAuto?.let { etaMinutes(it, simulation.route, simulation.selectedStop) } ?: simulation.etaMinutes} min",
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    CanvasRouteMap(simulation, pulse, onSelectVehicle)
                    AnimatedVisibility(selectedAuto != null) {
                        selectedAuto?.let { auto ->
                            SelectedAutoPanel(
                                vehicle = auto,
                                simulation = simulation,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onPreviousStop, Modifier.weight(1f).heightIn(min = 58.dp), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.ChevronLeft, null); Text("Prev") }
                Button(onToggleRunning, Modifier.weight(1f).heightIn(min = 58.dp), shape = RoundedCornerShape(16.dp)) { Icon(if (simulation.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null); Text(if (simulation.isRunning) "Pause" else "Run") }
                Button(onNextStop, Modifier.weight(1f).heightIn(min = 58.dp), shape = RoundedCornerShape(16.dp)) { Text("Next"); Icon(Icons.Default.ChevronRight, null) }
            }
        }
    }
}

@Composable
private fun CanvasRouteMap(simulation: SimulationUiState, pulse: Float, onSelectVehicle: (String) -> Unit) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val hitRadiusPx = with(LocalDensity.current) { 48.dp.toPx() }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(330.dp)
            .onSizeChanged { canvasSize = it }
            .pointerInput(simulation, canvasSize) {
                detectTapGestures { tap ->
                    val routeLengthKm = simulation.route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
                    val points = routePointsForSize(canvasSize.width.toFloat(), canvasSize.height.toFloat(), simulation.route.stops, routeLengthKm)
                    val routeVehicles = simulation.vehicles.filter { it.routeId == simulation.route.id }
                    val tapped = routeVehicles.mapIndexed { index, vehicle ->
                        val point = vehiclePoint(vehicle.kilometer, simulation.route.stops, points, routeLengthKm)
                        val yOffset = if (index % 2 == 0) -28f else 28f
                        vehicle to (Offset(point.x, point.y + yOffset) - tap).getDistance()
                    }.minByOrNull { it.second }
                    tapped?.let { (vehicle, distance) -> if (distance <= hitRadiusPx) onSelectVehicle(vehicle.id) }
                }
            }
            .background(Color(0xFF0A1814), RoundedCornerShape(22.dp))
            .padding(10.dp)
    ) {
        val routeLengthKm = simulation.route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
        val stopOffsets = routePointsForSize(size.width, size.height, simulation.route.stops, routeLengthKm)

        drawRoundRect(Color(0xFF0D221C), size = Size(size.width, size.height), cornerRadius = CornerRadius(28f, 28f))
        repeat(6) { index ->
            val y = 34f + index * 48f
            drawLine(Color.White.copy(alpha = 0.035f), Offset(18f, y), Offset(size.width - 18f, y + 22f), strokeWidth = 1.5f)
        }
        stopOffsets.zipWithNext().forEach { (from, to) ->
            drawLine(Color(0xFF203A33), from, to, strokeWidth = 42f, cap = StrokeCap.Round)
            drawLine(Color(0xFF17342C), from, to, strokeWidth = 32f, cap = StrokeCap.Round)
        }
        stopOffsets.zipWithNext().forEach { (from, to) ->
            drawLine(Color(0xFF3FE29C).copy(alpha = 0.34f), from, to, strokeWidth = 16f, cap = StrokeCap.Round)
            drawLine(Color(0xFF66F3B1), from, to, strokeWidth = 5f, cap = StrokeCap.Round)
        }
        stopOffsets.zipWithNext().forEach { (from, to) ->
            drawLine(Color.White.copy(alpha = 0.45f), from, to, strokeWidth = 1.5f, cap = StrokeCap.Round)
        }

        simulation.route.stops.forEachIndexed { index, stop ->
            val point = stopOffsets[index]
            val selected = index == simulation.selectedStopIndex
            if (selected) drawCircle(Color(0xFFFFD166).copy(alpha = 0.20f), 34f * pulse, point)
            drawCircle(if (selected) Color(0xFFFFD166) else Color(0xFFEAF2ED), if (selected) 18f else 12f, point)
            drawCircle(Color(0xFF091C18), if (selected) 18f else 12f, point, style = Stroke(width = 4f))
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.rgb(234, 242, 237)
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = if (selected) 26f else 21f
                    isFakeBoldText = selected
                }
                val labelY = if (index % 2 == 0) point.y + 52f else point.y - 36f
                drawText(stop.name.take(11), point.x, labelY.coerceIn(30f, size.height - 14f), paint)
            }
        }

        simulation.vehicles.filter { it.routeId == simulation.route.id }.forEachIndexed { index, vehicle ->
            val center = vehiclePoint(vehicle.kilometer, simulation.route.stops, stopOffsets, routeLengthKm)
            val yOffset = if (index % 2 == 0) -28f else 28f
            val selected = vehicle.id == simulation.selectedVehicle?.id
            drawAutoMarker(
                center = Offset(center.x, center.y + yOffset),
                color = listOf(Color(0xFF4DA3FF), Color(0xFF3FE29C), Color(0xFFFFD166))[index % 3],
                label = vehicle.label.takeLast(4),
                selected = selected,
                pulse = pulse
            )
        }
    }
}

private fun routePointsForSize(width: Float, height: Float, stops: List<StopInfo>, routeLengthKm: Double): List<Offset> {
    val roadStart = Offset(42f, height * 0.76f)
    val roadEnd = Offset(width - 42f, height * 0.20f)
    return stops.mapIndexed { index, stop ->
        val progress = (stop.kilometer / routeLengthKm).toFloat().coerceIn(0f, 1f)
        val wave = if (index % 2 == 0) height * 0.09f else -height * 0.07f
        Offset(
            x = roadStart.x + (roadEnd.x - roadStart.x) * progress,
            y = roadStart.y + (roadEnd.y - roadStart.y) * progress + wave
        )
    }
}

private fun vehiclePoint(kilometer: Double, stops: List<StopInfo>, points: List<Offset>, routeLengthKm: Double): Offset {
    if (stops.isEmpty() || points.isEmpty()) return Offset.Zero
    val sortedStops = stops.zip(points).sortedBy { it.first.kilometer }
    val currentKm = kilometer.coerceIn(0.0, routeLengthKm)
    val nextIndex = sortedStops.indexOfFirst { it.first.kilometer >= currentKm }.takeIf { it >= 0 } ?: sortedStops.lastIndex
    val previousIndex = (nextIndex - 1).coerceAtLeast(0)
    val previous = sortedStops[previousIndex]
    val next = sortedStops[nextIndex]
    if (previous.first.id == next.first.id) return previous.second
    val segmentLength = (next.first.kilometer - previous.first.kilometer).coerceAtLeast(0.1)
    val progress = ((currentKm - previous.first.kilometer) / segmentLength).toFloat().coerceIn(0f, 1f)
    return Offset(
        previous.second.x + (next.second.x - previous.second.x) * progress,
        previous.second.y + (next.second.y - previous.second.y) * progress
    )
}

private fun DrawScope.drawAutoMarker(center: Offset, color: Color, label: String, selected: Boolean, pulse: Float) {
    if (selected) {
        drawCircle(color.copy(alpha = 0.22f), 46f * pulse, center)
        drawCircle(color.copy(alpha = 0.12f), 68f * pulse, center)
    }
    val markerSize = if (selected) 76f else 66f
    drawCircle(Color.Black.copy(alpha = 0.22f), markerSize * 0.48f, Offset(center.x + 3f, center.y + 6f))
    drawCircle(Color.White, markerSize * 0.46f, center)
    drawCircle(color.copy(alpha = if (selected) 0.95f else 0.78f), markerSize * 0.40f, center)
    drawCircle(Color.White.copy(alpha = 0.16f), markerSize * 0.30f, Offset(center.x - 7f, center.y - 8f))
    drawContext.canvas.nativeCanvas.apply {
        val emojiPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = if (selected) 38f else 33f
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(110, 0, 0, 0))
        }
        drawText("🛺", center.x, center.y + 12f, emojiPaint)
        val labelPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = android.graphics.Color.WHITE
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = 12f
            isFakeBoldText = true
            setShadowLayer(2f, 0f, 1f, android.graphics.Color.argb(120, 0, 0, 0))
        }
        drawText(label, center.x, center.y + markerSize * 0.58f, labelPaint)
    }
}

@Composable
private fun StatusPill(label: String, active: Boolean) {
    val color by animateColorAsState(if (active) Color(0xFF1ECB7B) else Color(0xFFFFC857), label = "statusColor")
    Surface(color = color.copy(alpha = 0.14f), shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.45f))) {
        Text(label, Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = color, fontWeight = FontWeight.Black, fontSize = 12.sp)
    }
}

@Composable
private fun SelectedAutoPanel(vehicle: SimulationVehicle, simulation: SimulationUiState, modifier: Modifier = Modifier) {
    val eta = etaMinutes(vehicle, simulation.route, simulation.selectedStop)
    val nextStop = nextStopFor(vehicle, simulation.route)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(46.dp).background(Color(0xFF3FE29C).copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.LocalTaxi, contentDescription = null, tint = Color(0xFF3FE29C))
                }
                Column(Modifier.weight(1f)) {
                    Text(vehicle.label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp)
                    Text("Driver ${vehicle.driverName} - Next ${nextStop.name}", color = Color.White.copy(alpha = 0.70f), fontSize = 13.sp)
                }
                Text("${vehicle.speedKmph.toInt()} km/h", color = Color.White, fontWeight = FontWeight.Black)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TrackingMetric("ETA", "$eta min", Modifier.weight(1f))
                TrackingMetric("Delay", if (vehicle.delayMinutes == 0) "On time" else "+${vehicle.delayMinutes} min", Modifier.weight(1f))
                TrackingMetric("Seats", "${vehicle.occupancy}/${vehicle.capacity}", Modifier.weight(1f))
            }
            OccupancyBar(vehicle.occupancy, vehicle.capacity)
        }
    }
}

@Composable
private fun TrackingMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp)).padding(12.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun OccupancyBar(occupancy: Int, capacity: Int) {
    val progress by animateFloatAsState((occupancy.toFloat() / capacity.coerceAtLeast(1)).coerceIn(0f, 1f), label = "occupancy")
    Box(Modifier.fillMaxWidth().height(9.dp).background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(99.dp))) {
        Box(Modifier.fillMaxWidth(progress).height(9.dp).background(Brush.horizontalGradient(listOf(Color(0xFF3FE29C), Color(0xFFFFD166))), RoundedCornerShape(99.dp)))
    }
}

private fun nextStopFor(vehicle: SimulationVehicle, route: RouteInfo): StopInfo =
    route.stops.firstOrNull { it.kilometer >= vehicle.kilometer } ?: route.stops.firstOrNull() ?: StopInfo(name = "Route end")

private fun formatEta(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return "${safe / 60}m ${safe % 60}s"
}

private fun nextStopsFor(vehicle: SimulationVehicle, route: RouteInfo, count: Int): List<StopInfo> {
    val ahead = route.stops.filter { it.kilometer >= vehicle.kilometer }
    val looped = ahead + route.stops.filter { it.kilometer < vehicle.kilometer }
    return looped.take(count)
}

private fun currentStopFor(vehicle: SimulationVehicle, route: RouteInfo): StopInfo =
    route.stops.minByOrNull { kotlin.math.abs(it.kilometer - vehicle.kilometer) } ?: route.stops.firstOrNull() ?: StopInfo(name = "Unknown")

@Composable
private fun SectionTitle(title: String) {
    Text(title, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp), fontWeight = FontWeight.Black, fontSize = 22.sp)
}

@Composable
private fun EmptySection(message: String) {
    Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Text(message, Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}

@Composable
private fun SimAutoStatusCard(vehicle: SimulationVehicle, eta: Int, selectedStopName: String, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.02f else 1f, label = "autoCardScale")
    Card(
        Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(if (selected) 10.dp else 3.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(50.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.LocalTaxi, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(vehicle.label, fontSize = 19.sp, fontWeight = FontWeight.Black)
                Text("Driver ${vehicle.driverName} - ${vehicle.speedKmph.toInt()} km/h - ${(vehicle.kilometer * 10).toInt() / 10.0} km", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                Text("$eta min to $selectedStopName", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
            StatusPill("${vehicle.occupancy}/${vehicle.capacity}", selected)
        }
    }
}

@Composable
private fun ReportCard(type: String, message: String, footer: String) {
    Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(type, fontWeight = FontWeight.Bold)
            Text(message)
            Text(footer, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
        }
    }
}

@Composable
private fun StatusCard(status: String, updated: String) {
    val color = if (status == "AVAILABLE") Color(0xFF2E7D32) else if (status == "DELAYED") Color(0xFFF9A825) else Color(0xFF0288D1)
    Card(colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(24.dp)) { Row(Modifier.fillMaxWidth().padding(22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) { Box(Modifier.size(52.dp).background(Color.White.copy(.25f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Bolt, null, tint = Color.White) }; Column { Text(status, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black); Text(updated, color = Color.White) } } }
}

@Composable
fun ReportScreen(navController: NavController, viewModel: HomeViewModel = hiltViewModel()) {
    var message by remember { mutableStateOf("Passenger queue is high. Auto is delayed.") }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) { AppHeader("Report status", "Help nearby commuters plan better"); Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { OutlinedTextField(message, { message = it }, label = { Text("Report message") }, modifier = Modifier.fillMaxWidth(), minLines = 4); PrimaryAction("Submit delay report") { viewModel.report("DELAYED", message); navController.popBackStack() }; PrimaryAction("Submit available report") { viewModel.report("AVAILABLE", "Auto is available now."); navController.popBackStack() } } }
}

@Composable
fun RouteMapScreen(routeId: String = "blr_a1", navController: NavController? = null, viewModel: HomeViewModel = hiltViewModel()) {
    val simulation by viewModel.simulationState.collectAsState()
    val route = simulation.routes.firstOrNull { it.id == routeId } ?: simulation.route
    val routeVehicles = simulation.vehicles.filter { it.routeId == route.id }
    val selectedAuto = routeVehicles.firstOrNull { it.id == simulation.selectedAutoId } ?: routeVehicles.firstOrNull()
    val displaySimulation = simulation.copy(selectedCityId = route.cityId, selectedRouteId = route.id, selectedAutoId = selectedAuto?.id)
    LaunchedEffect(routeId, selectedAuto?.id) {
        viewModel.selectSimulationRoute(routeId)
        if (selectedAuto != null) viewModel.selectSimulationVehicle(selectedAuto.id)
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { AppHeader("Maps", "${route.cityName} - ${route.name}") }
        item {
            Card(Modifier.padding(18.dp).fillMaxWidth().height(520.dp), shape = RoundedCornerShape(28.dp)) {
                Box(Modifier.fillMaxSize()) {
                    SimulatedOsmTrackingMap(
                        simulation = displaySimulation,
                        modifier = Modifier.fillMaxSize(),
                        onSelectVehicle = viewModel::selectSimulationVehicle,
                        onSelectStop = viewModel::selectSimulationStop,
                        trackOnlySelected = true
                    )
                    selectedAuto?.let {
                        MovingAutoMapOverlay(
                            vehicle = it,
                            route = route,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    StatusPill(
                        if (displaySimulation.isRunning) "LIVE MOVING" else "PAUSED",
                        displaySimulation.isRunning,
                    )
                }
            }
        }
        if (selectedAuto != null && navController != null) {
            item {
                Button(
                    onClick = { navController.navigate("live_tracking/${route.id}/${selectedAuto.id}") },
                    modifier = Modifier.padding(horizontal = 18.dp).fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Text("Track ${selectedAuto.label} live on map", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { SectionTitle("Autos available") }
        items(routeVehicles, key = { it.id }) { vehicle ->
            SimAutoStatusCard(
                vehicle = vehicle,
                eta = etaMinutes(vehicle, route, route.stops.first()),
                selectedStopName = route.stops.firstOrNull()?.name.orEmpty(),
                selected = vehicle.id == displaySimulation.selectedAutoId,
                onClick = { viewModel.selectSimulationVehicle(vehicle.id) }
            )
        }
        item { SectionTitle("Route stops") }
        items(route.stops, key = { it.id }) { stop ->
            Row(Modifier.padding(horizontal = 22.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = { viewModel.selectSimulationStop(stop.id) }, label = { Text(stop.status) })
                Text("  ${stop.name} - ${stop.kilometer} km", fontWeight = FontWeight.SemiBold)
            }
        }
        item {
            Project84DemoCard(
                simulation = displaySimulation,
                onPreviousStop = viewModel::selectPreviousSimulationStop,
                onNextStop = viewModel::selectNextSimulationStop,
                onToggleRunning = viewModel::toggleSimulation,
                onSelectVehicle = viewModel::selectSimulationVehicle
            )
        }
    }
}

@Composable
private fun OpenStreetRouteMap(state: HomeUiState) {
    val context = LocalContext.current
    val routePoints = state.route.stops.map { it.toGeoPoint() }.filter { it.latitude != 0.0 || it.longitude != 0.0 }
    val selectedPoint = state.stop.toGeoPoint()

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            Configuration.getInstance().userAgentValue = context.packageName
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                minZoomLevel = 4.0
                maxZoomLevel = 20.0
                controller.setZoom(13.5)
                controller.setCenter(
                    if (selectedPoint.latitude != 0.0 || selectedPoint.longitude != 0.0) {
                        selectedPoint
                    } else {
                        routePoints.firstOrNull() ?: GeoPoint(12.9716, 77.5946)
                    }
                )
            }
        },
        update = { mapView ->
            mapView.overlays.clear()

            if (routePoints.size >= 2) {
                mapView.overlays.add(
                    Polyline().apply {
                        setPoints(routePoints)
                        outlinePaint.color = android.graphics.Color.rgb(31, 107, 58)
                        outlinePaint.strokeWidth = 10f
                    }
                )
            }

            state.route.stops.forEach { stop ->
                val status = state.stopStatuses.firstOrNull { it.stopId == stop.id }?.crowdLevel ?: stop.status
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = stop.toGeoPoint()
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = stop.name
                        snippet = "$status stop - ${stop.kilometer} km"
                    }
                )
            }

            state.vehicles.forEach { vehicle ->
                mapView.overlays.add(
                    Marker(mapView).apply {
                        position = vehicle.toGeoPoint(state.route)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = vehicle.label
                        snippet = "${etaMinutes(vehicle, state.route, state.stop)} min to ${state.stop.name} - ${vehicle.status}"
                    }
                )
            }

            mapView.invalidate()
        }
    )
}

private fun StopInfo.toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)

private fun progressRoutePoints(route: RouteInfo, vehicle: SimulationVehicle, routePoints: List<GeoPoint>): List<GeoPoint> {
    if (routePoints.size < 2) return routePoints
    val routeLength = route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
    val progress = (vehicle.kilometer / routeLength).coerceIn(0.0, 1.0)
    val lastIndex = ((routePoints.lastIndex) * progress).toInt().coerceIn(0, routePoints.lastIndex)
    return routePoints.take(lastIndex + 1) + vehicle.toGeoPoint(route)
}

private fun realisticRoutePoints(route: RouteInfo): List<GeoPoint> {
    val manual = when (route.id) {
        "mys_a1" -> listOf(
            12.3101 to 76.6574,
            12.3088 to 76.6566,
            12.3052 to 76.6552,
            12.3090 to 76.6548,
            12.3120 to 76.6543,
            12.3147 to 76.6504,
            12.3162 to 76.6451,
            12.3110 to 76.6418,
            12.3051 to 76.6387,
            12.2970 to 76.6310,
            12.2847 to 76.6247
        )
        "mys_b2" -> listOf(
            12.3052 to 76.6552,
            12.3022 to 76.6645,
            12.2997 to 76.6736,
            12.2985 to 76.6924,
            12.2912 to 76.6888,
            12.2819 to 76.6792,
            12.2725 to 76.6704,
            12.2920 to 76.6690,
            12.3081 to 76.6682
        )
        "blr_a1" -> listOf(
            12.9767 to 77.5713, 12.9609 to 77.5761, 12.9507 to 77.5848, 12.9250 to 77.5938,
            12.9166 to 77.6101, 12.9177 to 77.6238, 12.8452 to 77.6602, 12.9352 to 77.6245, 12.9758 to 77.6066
        )
        else -> emptyList()
    }
    if (manual.isNotEmpty()) return manual.map { (lat, lon) -> GeoPoint(lat, lon) }
    return route.stops.zipWithNext().flatMap { (from, to) ->
        listOf(
            from.toGeoPoint(),
            GeoPoint(
                (from.latitude + to.latitude) / 2 + (to.longitude - from.longitude) * 0.08,
                (from.longitude + to.longitude) / 2 - (to.latitude - from.latitude) * 0.08
            )
        )
    } + listOfNotNull(route.stops.lastOrNull()?.toGeoPoint())
}

private fun SimulationVehicle.toGeoPoint(route: RouteInfo): GeoPoint {
    val stops = route.stops.sortedBy { it.kilometer }
    if (stops.isEmpty()) return GeoPoint(12.9716, 77.5946)
    val next = stops.firstOrNull { it.kilometer >= kilometer } ?: stops.first()
    val prev = stops.lastOrNull { it.kilometer <= kilometer } ?: stops.last()
    if (prev.id == next.id) return prev.toGeoPoint()
    val segment = (next.kilometer - prev.kilometer).coerceAtLeast(0.1)
    val ratio = ((kilometer - prev.kilometer) / segment).coerceIn(0.0, 1.0)
    return GeoPoint(
        prev.latitude + (next.latitude - prev.latitude) * ratio,
        prev.longitude + (next.longitude - prev.longitude) * ratio
    )
}

private fun SimulationVehicle.headingDegrees(route: RouteInfo): Double {
    val stops = route.stops.sortedBy { it.kilometer }
    if (stops.size < 2) return 0.0
    val next = stops.firstOrNull { it.kilometer >= kilometer } ?: stops.first()
    val prev = stops.lastOrNull { it.kilometer <= kilometer } ?: stops.last()
    val from = if (prev.id == next.id) stops.getOrNull((stops.indexOf(prev) - 1).coerceAtLeast(0)) ?: prev else prev
    val dLon = next.longitude - from.longitude
    val y = sin(Math.toRadians(dLon)) * cos(Math.toRadians(next.latitude))
    val x = cos(Math.toRadians(from.latitude)) * sin(Math.toRadians(next.latitude)) -
        sin(Math.toRadians(from.latitude)) * cos(Math.toRadians(next.latitude)) * cos(Math.toRadians(dLon))
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}

private fun autoMarkerColor(index: Int): Int = listOf(
    android.graphics.Color.rgb(255, 193, 7),
    android.graphics.Color.rgb(0, 150, 136),
    android.graphics.Color.rgb(33, 150, 243),
    android.graphics.Color.rgb(255, 112, 67)
)[index.mod(4)]

private fun routeColor(route: RouteInfo): Int = android.graphics.Color.rgb(
    ((route.color shr 16) and 0xFF).toInt(),
    ((route.color shr 8) and 0xFF).toInt(),
    (route.color and 0xFF).toInt()
)

private fun createAutoMarkerDrawable(context: Context, vehicle: SimulationVehicle, color: Int, selected: Boolean): BitmapDrawable {
    val size = if (selected) 116 else 98
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f
    val radius = size * 0.36f

    val shadowPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.argb(if (selected) 92 else 62, 0, 0, 0)
    }
    canvas.drawCircle(cx + 3f, cy + 6f, radius + 7f, shadowPaint)

    if (selected) {
        val glowPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = android.graphics.Color.argb(68, android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color))
        }
        canvas.drawCircle(cx, cy, radius + 17f, glowPaint)
    }

    val outerPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.WHITE
    }
    canvas.drawCircle(cx, cy, radius + 5f, outerPaint)

    val badgePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
    }
    canvas.drawCircle(cx, cy, radius, badgePaint)

    val emojiPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = if (selected) 48f else 41f
        setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(130, 0, 0, 0))
    }
    canvas.drawText("🛺", cx, cy + size * 0.13f, emojiPaint)

    val occupancyWidth = size * 0.50f
    val occupancyTop = size * 0.78f
    val bg = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.argb(210, 14, 20, 18)
    }
    canvas.drawRoundRect(
        cx - occupancyWidth / 2,
        occupancyTop,
        cx + occupancyWidth / 2,
        occupancyTop + 10f,
        8f,
        8f,
        bg
    )
    val fill = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.WHITE
    }
    val progress = (vehicle.occupancy.toFloat() / vehicle.capacity.coerceAtLeast(1)).coerceIn(0f, 1f)
    canvas.drawRoundRect(
        cx - occupancyWidth / 2,
        occupancyTop,
        cx - occupancyWidth / 2 + occupancyWidth * progress,
        occupancyTop + 10f,
        8f,
        8f,
        fill
    )

    val platePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        this.color = android.graphics.Color.WHITE
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(vehicle.label.takeLast(4), cx, size * 0.94f, platePaint)
    return BitmapDrawable(context.resources, bitmap)
}

private fun VehicleStatus.toGeoPoint(route: RouteInfo): GeoPoint {
    if (latitude != 0.0 || longitude != 0.0) return GeoPoint(latitude, longitude)
    val stops = route.stops.sortedBy { it.kilometer }
    if (stops.isEmpty()) return GeoPoint(12.9716, 77.5946)
    val next = stops.firstOrNull { it.kilometer >= kilometer } ?: stops.last()
    val prev = stops.lastOrNull { it.kilometer <= kilometer } ?: stops.first()
    if (prev.id == next.id) return prev.toGeoPoint()
    val segment = (next.kilometer - prev.kilometer).coerceAtLeast(0.1)
    val ratio = ((kilometer - prev.kilometer) / segment).coerceIn(0.0, 1.0)
    return GeoPoint(
        prev.latitude + (next.latitude - prev.latitude) * ratio,
        prev.longitude + (next.longitude - prev.longitude) * ratio
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PumpTimerScreen(viewModel: PumpTimerViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState(); var cropOpen by remember { mutableStateOf(false) }; var intensityOpen by remember { mutableStateOf(false) }
    LaunchedEffect(state.remainingSeconds) { if (state.remainingSeconds > 0) { delay(1000); viewModel.tick() } }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { AppHeader("Pump timer", "Estimate waiting and irrigation duration") }
        item { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ExposedDropdownMenuBox(cropOpen, { cropOpen = it }) { OutlinedTextField(state.crop, {}, readOnly = true, label = { Text("Crop type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(cropOpen) }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(cropOpen, { cropOpen = false }) { listOf("Paddy", "Sugarcane", "Vegetables", "Groundnut").forEach { DropdownMenuItem(text = { Text(it) }, onClick = { viewModel.setCrop(it); cropOpen = false }) } } }
            OutlinedTextField(state.fieldSize, viewModel::setFieldSize, label = { Text("Field size in acres") }, modifier = Modifier.fillMaxWidth())
            ExposedDropdownMenuBox(intensityOpen, { intensityOpen = it }) { OutlinedTextField(state.intensity, {}, readOnly = true, label = { Text("Water intensity") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(intensityOpen) }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(intensityOpen, { intensityOpen = false }) { listOf("Low", "Medium", "High").forEach { DropdownMenuItem(text = { Text(it) }, onClick = { viewModel.setIntensity(it); intensityOpen = false }) } } }
            MetricCard("Estimated duration", "${state.result.hours}h ${state.result.minutes}m", "${state.crop} - ${state.intensity} water")
            PrimaryAction("Start countdown") { viewModel.startCountdown() }
            if (state.remainingSeconds > 0) Text("Remaining: ${state.remainingSeconds / 60}m ${state.remainingSeconds % 60}s", fontSize = 24.sp, fontWeight = FontWeight.Black)
        } }
    }
}

@Composable
fun AiTipsScreen(viewModel: AiViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) { item { AppHeader("AI travel assistant", "Gemini-powered commute guidance") }; item { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!ConfigValidator.isGeminiConfigured()) {
            ErrorState("Gemini API key missing. Add GEMINI_API_KEY in local.properties to enable AI Tips.") {}
        } else {
            PrimaryAction("Generate smart recommendation", !state.loading) { viewModel.generate() }
        }
        if (state.loading) LoadingState("Asking Gemini")
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { Text(state.suggestion.recommendation, fontSize = 20.sp, fontWeight = FontWeight.Black); state.suggestion.tips.forEach { Text("- $it") } } }
        if (state.error.isNotBlank()) ErrorState(state.error) { if (ConfigValidator.isGeminiConfigured()) viewModel.generate() }
    } } }
}

@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel = hiltViewModel()) {
    val items by viewModel.items.collectAsState()
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) { item { AppHeader("Notifications", "Vehicle nearing and delay alerts") }; if (items.isEmpty()) item { Text("No alerts yet", Modifier.padding(24.dp), fontSize = 18.sp) }; items(items) { Card(Modifier.padding(horizontal = 18.dp).fillMaxWidth(), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) { Text(it.title, fontWeight = FontWeight.Black); Text(it.body); Text(time(it.timestamp)) } } } }
}

@Composable
fun ProfileScreen(navController: NavController, viewModel: ProfileViewModel = hiltViewModel()) {
    val profile by viewModel.profile.collectAsState(); var name by remember(profile.name) { mutableStateOf(profile.name) }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) { item { AppHeader("Profile", "Your commuter details and followed routes") }; item { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth()); PrimaryAction("Update profile") { viewModel.updateName(name) }; MetricCard("Phone", profile.phone.ifBlank { "Not linked" }, profile.email.ifBlank { "Google email not linked" }); MetricCard("Followed route", profile.preferredRouteId, "Preferred stop: ${profile.preferredStopId}"); TextButton({ navController.navigate(Screen.Settings.route) }) { Text("Open settings") } } } }
}

@Composable
fun SettingsScreen(navController: NavController, viewModel: SettingsViewModel = hiltViewModel()) {
    val profile by viewModel.profile.collectAsState()
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) { item { AppHeader("Settings", "Control notifications and app preferences") }; item { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { SettingRow("Dark mode", profile.darkMode) { viewModel.setDark(it) }; SettingRow("Mute notifications", profile.mutedNotifications) { viewModel.setMuted(it) }; MetricCard("Language", "English", "Kannada support ready"); PrimaryAction("Change city and route") { navController.navigate(Screen.CitySelection.route) }; PrimaryAction("Logout") { viewModel.logout { navController.navigate(Screen.Login.route) { popUpTo(0) } } } } } }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) { Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Text(label, Modifier.weight(1f), fontWeight = FontWeight.Bold); Switch(checked, onChecked) } }
}

private fun time(value: Long): String = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(value))
