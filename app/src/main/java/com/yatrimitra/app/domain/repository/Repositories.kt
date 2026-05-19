package com.yatrimitra.app.domain.repository

import com.google.firebase.auth.FirebaseUser
import com.yatrimitra.app.data.model.*
import kotlinx.coroutines.flow.Flow

data class PhoneVerificationResult(
    val verificationId: String,
    val normalizedPhone: String
)

interface AuthRepository {
    val currentUser: FirebaseUser?
    fun authState(): Flow<FirebaseUser?>
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser>
    suspend fun sendPhoneOtp(phoneNumber: String): Result<PhoneVerificationResult>
    suspend fun verifyPhoneOtp(verificationId: String, otp: String): Result<FirebaseUser>
    suspend fun logout()
}
interface UserPreferencesRepository {
    val profile: Flow<UserProfile>
    suspend fun saveProfile(profile: UserProfile)
    suspend fun setRouteAndStop(routeId: String, stopId: String)
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setMuted(enabled: Boolean)
}
interface RouteRepository {
    val routes: List<RouteInfo>
    fun observeVehicles(routeId: String): Flow<List<VehicleStatus>>
    fun observeReports(routeId: String): Flow<List<AvailabilityReport>>
    fun observeNotifications(uid: String): Flow<List<AppNotification>>
    fun observeStopStatuses(routeId: String): Flow<List<StopStatus>>
    suspend fun seedRouteIfNeeded(routeId: String)
    suspend fun reportAvailability(report: AvailabilityReport): Result<Unit>
    suspend fun saveFcmToken(uid: String, token: String): Result<Unit>
    suspend fun addNotification(uid: String, notification: AppNotification): Result<Unit>
}
interface GeminiRepository {
    suspend fun getTravelAdvice(routeName: String, stopName: String, etaMinutes: Int, vehicleStatus: String): Result<AiSuggestion>
}
