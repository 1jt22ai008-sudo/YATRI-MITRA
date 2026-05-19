package com.yatrimitra.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.yatrimitra.app.data.model.*
import com.yatrimitra.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

data class AuthUiState(
    val loading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String = "",
    val otpSent: Boolean = false,
    val verificationId: String = "",
    val normalizedPhone: String = ""
)
@HiltViewModel
class AuthViewModel @Inject constructor(private val auth: AuthRepository, private val prefs: UserPreferencesRepository, private val routes: RouteRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState(isLoggedIn = auth.currentUser != null))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    init { viewModelScope.launch { auth.authState().collect { _uiState.value = _uiState.value.copy(isLoggedIn = it != null) } } }
    fun loginWithGoogleToken(idToken: String) = viewModelScope.launch {
        _uiState.value = AuthUiState(loading = true)
        auth.signInWithGoogle(idToken).fold({ saveUser(it.uid, it.displayName ?: "Yatri user", it.phoneNumber.orEmpty(), it.email.orEmpty()); _uiState.value = AuthUiState(isLoggedIn = true) }, { _uiState.value = AuthUiState(error = it.message ?: "Google sign-in failed") })
    }
    fun sendPhoneOtp(phone: String) = viewModelScope.launch {
        _uiState.value = AuthUiState(loading = true)
        auth.sendPhoneOtp(phone).fold(
            onSuccess = {
                _uiState.value = AuthUiState(
                    otpSent = true,
                    verificationId = it.verificationId,
                    normalizedPhone = it.normalizedPhone
                )
            },
            onFailure = { _uiState.value = AuthUiState(error = it.message ?: "Phone OTP failed") }
        )
    }

    fun verifyPhoneOtp(otp: String) = viewModelScope.launch {
        val state = _uiState.value
        _uiState.value = state.copy(loading = true, error = "")
        auth.verifyPhoneOtp(state.verificationId, otp).fold(
            onSuccess = {
                saveUser(it.uid, "Farmer ${state.normalizedPhone.takeLast(4)}", state.normalizedPhone, "")
                _uiState.value = AuthUiState(isLoggedIn = true)
            },
            onFailure = { _uiState.value = state.copy(loading = false, error = it.message ?: "OTP verification failed") }
        )
    }
    private suspend fun saveUser(uid: String, name: String, phone: String, email: String) {
        prefs.saveProfile(UserProfile(uid = uid, name = name, phone = phone, email = email))
        runCatching { routes.saveFcmToken(uid, FirebaseMessaging.getInstance().token.await()) }
    }
}

data class OnboardingUiState(val routes: List<RouteInfo> = emptyList(), val selectedRouteId: String = "blr_a1", val selectedStopId: String = "blr_majestic")
@HiltViewModel
class OnboardingViewModel @Inject constructor(private val routeRepository: RouteRepository, private val prefs: UserPreferencesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState(routes = routeRepository.routes))
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    fun selectRoute(routeId: String) { _uiState.value = _uiState.value.copy(selectedRouteId = routeId, selectedStopId = routeRepository.routes.first { it.id == routeId }.stops.first().id) }
    fun selectStop(stopId: String) { _uiState.value = _uiState.value.copy(selectedStopId = stopId) }
    fun save(done: () -> Unit) = viewModelScope.launch { val s = _uiState.value; prefs.setRouteAndStop(s.selectedRouteId, s.selectedStopId); routeRepository.seedRouteIfNeeded(s.selectedRouteId); done() }
}

data class HomeUiState(val loading: Boolean = true, val profile: UserProfile = UserProfile(), val route: RouteInfo = RouteInfo(), val stop: StopInfo = StopInfo(), val vehicles: List<VehicleStatus> = emptyList(), val reports: List<AvailabilityReport> = emptyList(), val stopStatuses: List<StopStatus> = emptyList(), val error: String = "") {
    val nearestVehicle: VehicleStatus? = vehicles.minByOrNull { etaMinutes(it, route, stop) }
    val etaMinutes: Int = nearestVehicle?.let { etaMinutes(it, route, stop) } ?: 0
}

data class SimulationVehicle(
    val id: String,
    val label: String,
    val driverName: String,
    val routeId: String,
    val kilometer: Double,
    val speedKmph: Double,
    val targetSpeedKmph: Double,
    val etaDisplaySeconds: Int,
    val occupancy: Int,
    val capacity: Int = 4,
    val delayMinutes: Int = 0
)

data class SimulationUiState(
    val cities: List<CityInfo> = sampleCities,
    val routes: List<RouteInfo> = sampleRoutes,
    val selectedCityId: String = "bengaluru",
    val recentCityIds: List<String> = listOf("bengaluru"),
    val selectedRouteId: String = sampleRoutes.first().id,
    val selectedStopIndex: Int = 2,
    val vehicles: List<SimulationVehicle> = demoVehiclesForRoutes(sampleRoutes),
    val isRunning: Boolean = true,
    val selectedAutoId: String? = null,
    val followSelectedVehicle: Boolean = true
) {
    val selectedVehicle: SimulationVehicle? = vehicles.firstOrNull { it.id == selectedAutoId }
    val city: CityInfo = cities.firstOrNull { it.id == selectedCityId } ?: cities.first()
    val cityRoutes: List<RouteInfo> = routes.filter { it.cityId == selectedCityId }.ifEmpty { routes }
    val cityVehicles: List<SimulationVehicle> = vehicles.filter { vehicle -> cityRoutes.any { it.id == vehicle.routeId } }
    val route: RouteInfo = cityRoutes.firstOrNull { it.id == selectedRouteId } ?: cityRoutes.first()
    val selectedRouteVehicles: List<SimulationVehicle> = vehicles.filter { it.routeId == route.id }
    val selectedStop: StopInfo = route.stops.getOrElse(selectedStopIndex) { route.stops.first() }
    val nearestVehicle: SimulationVehicle? = vehicles.filter { it.routeId == route.id }.minByOrNull { etaMinutes(it, route, selectedStop) }
    val etaMinutes: Int = nearestVehicle?.let { etaMinutes(it, route, selectedStop) } ?: 0
    val etaSeconds: Int = nearestVehicle?.let { etaSeconds(it, route, selectedStop) } ?: 0
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(private val routeRepository: RouteRepository, private val prefs: UserPreferencesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private val _simulationState = MutableStateFlow(SimulationUiState(routes = routeRepository.routes))
    val simulationState: StateFlow<SimulationUiState> = _simulationState.asStateFlow()

    init {
        observe()
        startSimulation()
    }

    fun observe() = viewModelScope.launch {
        prefs.profile.flatMapLatest { p ->
            routeRepository.seedRouteIfNeeded(p.preferredRouteId)
            val route = routeRepository.routes.firstOrNull { it.id == p.preferredRouteId } ?: routeRepository.routes.first()
            val stop = route.stops.firstOrNull { it.id == p.preferredStopId } ?: route.stops.first()
            combine(routeRepository.observeVehicles(route.id), routeRepository.observeReports(route.id), routeRepository.observeStopStatuses(route.id)) { v, r, stops -> HomeUiState(false, p, route, stop, v, r, stops) }
        }.catch { _uiState.value = _uiState.value.copy(loading = false, error = it.message ?: "Sync failed") }.collect { _uiState.value = it }
    }
    fun report(type: String, message: String = "") = viewModelScope.launch {
        val s = _uiState.value; val vehicle = s.nearestVehicle ?: return@launch
        routeRepository.reportAvailability(AvailabilityReport(routeId = s.route.id, vehicleId = vehicle.vehicleId, type = type, message = message, reporterName = s.profile.name)).onFailure { _uiState.value = s.copy(error = it.message ?: "Report failed") }
    }

    fun selectPreviousSimulationStop() {
        _simulationState.update { state ->
            val previous = if (state.selectedStopIndex == 0) state.route.stops.lastIndex else state.selectedStopIndex - 1
            state.copy(selectedStopIndex = previous)
        }
    }

    fun selectNextSimulationStop() {
        _simulationState.update { state ->
            state.copy(selectedStopIndex = (state.selectedStopIndex + 1) % state.route.stops.size)
        }
    }

    fun toggleSimulation() {
        _simulationState.update { it.copy(isRunning = !it.isRunning) }
    }

    fun selectSimulationVehicle(vehicleId: String) {
        _simulationState.update { state ->
            val vehicle = state.vehicles.firstOrNull { it.id == vehicleId }
            val route = state.routes.firstOrNull { it.id == vehicle?.routeId } ?: state.route
            state.copy(
                selectedAutoId = vehicleId,
                selectedCityId = route.cityId,
                selectedRouteId = route.id,
                followSelectedVehicle = true,
                selectedStopIndex = min(state.selectedStopIndex, route.stops.lastIndex)
            )
        }
    }

    fun selectSimulationRoute(routeId: String) {
        _simulationState.update { state ->
            val route = state.routes.firstOrNull { it.id == routeId } ?: state.route
            state.copy(
                selectedCityId = route.cityId,
                selectedRouteId = route.id,
                selectedStopIndex = 0,
                selectedAutoId = null,
                followSelectedVehicle = true
            )
        }
    }

    fun clearSimulationVehicleSelection() {
        _simulationState.update { it.copy(selectedAutoId = null, followSelectedVehicle = false) }
    }

    fun toggleFollowSelectedVehicle() {
        _simulationState.update { it.copy(followSelectedVehicle = !it.followSelectedVehicle) }
    }

    fun selectSimulationStop(stopId: String) {
        _simulationState.update { state ->
            val route = state.routes.firstOrNull { route -> route.stops.any { it.id == stopId } } ?: state.route
            val index = route.stops.indexOfFirst { it.id == stopId }.takeIf { it >= 0 } ?: state.selectedStopIndex
            state.copy(selectedCityId = route.cityId, selectedRouteId = route.id, selectedStopIndex = index)
        }
    }

    fun selectSimulationCity(cityId: String) {
        _simulationState.update { state ->
            val cityRoutes = state.routes.filter { it.cityId == cityId }.ifEmpty { state.routes }
            val firstRoute = cityRoutes.first()
            state.copy(
                selectedCityId = cityId,
                selectedRouteId = firstRoute.id,
                selectedStopIndex = 0,
                selectedAutoId = null,
                followSelectedVehicle = true,
                recentCityIds = (listOf(cityId) + state.recentCityIds.filterNot { it == cityId }).take(3)
            )
        }
    }

    private fun startSimulation() = viewModelScope.launch {
        var previousTick = System.currentTimeMillis()
        while (isActive) {
            delay(16)
            val now = System.currentTimeMillis()
            val elapsedHours = ((now - previousTick) / 3_600_000.0) * DEMO_SPEED_MULTIPLIER
            val elapsedSeconds = ((now - previousTick) / 1000.0).coerceAtLeast(0.0)
            previousTick = now

            _simulationState.update { state ->
                if (!state.isRunning) return@update state
                val selectedStop = state.selectedStop
                state.copy(
                    vehicles = state.vehicles.map { vehicle ->
                        // Project 84 simulation logic:
                        // Distance = Speed * Time. Elapsed time drives every frame so
                        // vehicles move smoothly and continue after rotation because
                        // this StateFlow lives inside the ViewModel. The screen animation
                        // is sped up for classroom visibility; ETA still uses real speed.
                        val vehicleRoute = state.routes.firstOrNull { it.id == vehicle.routeId } ?: state.route
                        val routeLengthKm = vehicleRoute.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
                        val nearestStopDistance = vehicleRoute.stops.minOfOrNull { kotlin.math.abs(it.kilometer - vehicle.kilometer) } ?: 5.0
                        val stopSlowdown = when {
                            nearestStopDistance < 0.08 -> 0.18
                            nearestStopDistance < 0.35 -> 0.62
                            else -> 1.0
                        }
                        val routeLoadFactor = 1.0 - (vehicle.occupancy.toDouble() / vehicle.capacity.coerceAtLeast(1)) * 0.08
                        val desiredSpeed = vehicle.targetSpeedKmph * stopSlowdown * routeLoadFactor
                        val smoothedSpeed = vehicle.speedKmph + (desiredSpeed - vehicle.speedKmph) * 0.045
                        val nextKm = (vehicle.kilometer + smoothedSpeed * elapsedHours) % routeLengthKm
                        val occupancyShift = nearestStopDistance < 0.12
                        val nextOccupancy = if (occupancyShift) {
                            1 + ((now / 4000 + vehicle.id.takeLast(1).toIntOrNull().orEmpty()) % vehicle.capacity).toInt()
                        } else {
                            vehicle.occupancy
                        }
                        val rawEta = etaSeconds(vehicle.copy(kilometer = nextKm, speedKmph = smoothedSpeed), vehicleRoute, selectedStop)
                        val nextEta = smoothEtaSeconds(vehicle.etaDisplaySeconds, rawEta, elapsedSeconds)
                        vehicle.copy(kilometer = nextKm, speedKmph = smoothedSpeed, etaDisplaySeconds = nextEta, occupancy = nextOccupancy)
                    }
                )
            }
        }
    }

    private companion object {
        const val DEMO_SPEED_MULTIPLIER = 120.0
    }
}

private fun Int?.orEmpty(): Int = this ?: 0

private fun demoVehiclesForRoutes(routes: List<RouteInfo>): List<SimulationVehicle> {
    val drivers = listOf("Ramesh", "Suresh", "Mahesh", "Naveen", "Imran", "Prakash", "Arun", "Kiran", "Farhan", "Manjunath")
    return routes.flatMapIndexed { routeIndex, route ->
        val routeLength = route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
        List(3) { autoIndex ->
            val idNumber = routeIndex * 3 + autoIndex + 1
            val startKm = (routeLength * (autoIndex + 1) / 4.2) % routeLength
            SimulationVehicle(
                id = "sim_${route.id}_$autoIndex",
                label = "Auto $idNumber",
                driverName = drivers[idNumber % drivers.size],
                routeId = route.id,
                kilometer = startKm,
                speedKmph = 18.0 + (autoIndex * 3),
                targetSpeedKmph = 24.0 + ((routeIndex + autoIndex) % 5) * 2,
                etaDisplaySeconds = 420 + idNumber * 47,
                occupancy = 1 + ((routeIndex + autoIndex) % 4),
                delayMinutes = if ((routeIndex + autoIndex) % 4 == 0) 2 else 0
            )
        }
    }
}

private fun smoothEtaSeconds(current: Int, target: Int, elapsedSeconds: Double): Int {
    if (current <= 0) return target
    val maxDrop = max(1, ceil(elapsedSeconds).toInt())
    val maxRise = max(3, maxDrop * 3)
    return when {
        target < current -> max(target, current - maxDrop)
        target > current -> min(target, current + maxRise)
        else -> current
    }
}

fun etaMinutes(vehicle: SimulationVehicle, route: RouteInfo, stop: StopInfo): Int {
    return ceil(etaSeconds(vehicle, route, stop) / 60.0).toInt()
}

fun etaSeconds(vehicle: SimulationVehicle, route: RouteInfo, stop: StopInfo): Int {
    val routeLengthKm = route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
    val forwardDistanceKm = if (vehicle.kilometer <= stop.kilometer) {
        stop.kilometer - vehicle.kilometer
    } else {
        routeLengthKm - vehicle.kilometer + stop.kilometer
    }
    if (forwardDistanceKm < 0.05) return 1
    val waitPenalty = route.stops.count { it.kilometer > vehicle.kilometer && it.kilometer < stop.kilometer } * 0.35
    val hours = forwardDistanceKm / max(vehicle.targetSpeedKmph, 1.0)
    return max(1, ceil(hours * 3600 + waitPenalty * 60 + vehicle.delayMinutes * 60).toInt())
}

fun etaMinutes(vehicle: VehicleStatus, route: RouteInfo, stop: StopInfo): Int {
    val len = route.stops.maxOfOrNull { it.kilometer }?.coerceAtLeast(1.0) ?: 1.0
    val dist = if (vehicle.kilometer <= stop.kilometer) stop.kilometer - vehicle.kilometer else len - vehicle.kilometer + stop.kilometer
    return if (dist < .05) 0 else ceil((dist / vehicle.speedKmph.coerceAtLeast(1.0)) * 60).toInt() + vehicle.delayMinutes
}

data class PumpTimerUiState(val crop: String = "Paddy", val fieldSize: String = "1.0", val intensity: String = "Medium", val result: PumpTimerResult = PumpTimerResult("Paddy", 1.0, "Medium", 95), val remainingSeconds: Int = 0)
class PumpTimerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PumpTimerUiState()); val uiState: StateFlow<PumpTimerUiState> = _uiState.asStateFlow()
    fun setCrop(v: String) = update(crop = v); fun setFieldSize(v: String) = update(fieldSize = v); fun setIntensity(v: String) = update(intensity = v)
    fun startCountdown() { _uiState.value = _uiState.value.copy(remainingSeconds = _uiState.value.result.totalMinutes * 60) }
    fun tick() { if (_uiState.value.remainingSeconds > 0) _uiState.value = _uiState.value.copy(remainingSeconds = _uiState.value.remainingSeconds - 1) }
    private fun update(crop: String = _uiState.value.crop, fieldSize: String = _uiState.value.fieldSize, intensity: String = _uiState.value.intensity) {
        val acres = fieldSize.toDoubleOrNull()?.coerceIn(.1, 25.0) ?: 1.0
        val base = mapOf("Paddy" to 95, "Sugarcane" to 120, "Vegetables" to 55, "Groundnut" to 45)[crop] ?: 60
        val multi = mapOf("Low" to .75, "Medium" to 1.0, "High" to 1.35)[intensity] ?: 1.0
        _uiState.value = PumpTimerUiState(crop, fieldSize, intensity, PumpTimerResult(crop, acres, intensity, (base * acres * multi).toInt().coerceAtLeast(10)))
    }
}

data class AiUiState(val loading: Boolean = false, val suggestion: AiSuggestion = AiSuggestion("Ask for travel guidance based on your current route and ETA."), val error: String = "")
@HiltViewModel
class AiViewModel @Inject constructor(private val gemini: GeminiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AiUiState()); val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()
    fun generate(routeName: String = "Market Chowk - College Gate", stopName: String = "College Gate", eta: Int = 8, status: String = "AVAILABLE") = viewModelScope.launch {
        _uiState.value = AiUiState(loading = true)
        gemini.getTravelAdvice(routeName, stopName, eta, status).fold({ _uiState.value = AiUiState(suggestion = it) }, { _uiState.value = AiUiState(error = it.message ?: "AI request failed") })
    }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(private val prefs: UserPreferencesRepository, private val auth: AuthRepository) : ViewModel() {
    private val _profile = MutableStateFlow(UserProfile()); val profile: StateFlow<UserProfile> = _profile.asStateFlow()
    init { viewModelScope.launch { prefs.profile.collect { _profile.value = it } } }
    fun setDark(v: Boolean) = viewModelScope.launch { prefs.setDarkMode(v) }; fun setMuted(v: Boolean) = viewModelScope.launch { prefs.setMuted(v) }
    fun logout(done: () -> Unit) = viewModelScope.launch { auth.logout(); done() }
}
@HiltViewModel
class ProfileViewModel @Inject constructor(private val prefs: UserPreferencesRepository) : ViewModel() {
    private val _profile = MutableStateFlow(UserProfile()); val profile: StateFlow<UserProfile> = _profile.asStateFlow()
    init { viewModelScope.launch { prefs.profile.collect { _profile.value = it } } }
    fun updateName(name: String) = viewModelScope.launch { prefs.saveProfile(_profile.value.copy(name = name.ifBlank { "Yatri user" })) }
}
@HiltViewModel
class NotificationsViewModel @Inject constructor(private val routeRepository: RouteRepository, private val prefs: UserPreferencesRepository) : ViewModel() {
    private val _items = MutableStateFlow<List<AppNotification>>(emptyList()); val items: StateFlow<List<AppNotification>> = _items.asStateFlow()
    init { viewModelScope.launch { prefs.profile.collect { if (it.uid.isNotBlank()) routeRepository.observeNotifications(it.uid).collect { items -> _items.value = items } } } }
}
