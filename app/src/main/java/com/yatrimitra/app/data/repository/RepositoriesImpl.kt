package com.yatrimitra.app.data.repository

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.*
import com.yatrimitra.app.BuildConfig
import com.yatrimitra.app.data.model.*
import com.yatrimitra.app.domain.repository.*
import com.yatrimitra.app.util.ConfigValidator
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class AuthRepositoryImpl @Inject constructor(private val auth: FirebaseAuth) : AuthRepository {
    private val tag = "YatriMitraAuth"

    override val currentUser: FirebaseUser? get() = auth.currentUser
    override fun authState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }
    override suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = runCatching {
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await().user ?: error("Google sign-in failed")
    }.onFailure { ConfigValidator.logFirebaseAuthFailure(it) }

    override suspend fun sendPhoneOtp(phoneNumber: String): Result<PhoneVerificationResult> = runCatching {
        val normalizedPhone = normalizeIndianPhone(phoneNumber)
        Log.i(tag, "Starting Firebase phone verification for $normalizedPhone")
        suspendCancellableCoroutine { continuation ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    Log.i(tag, "Firebase phone auto-verification completed for $normalizedPhone")
                    auth.signInWithCredential(credential)
                        .addOnSuccessListener {
                            if (continuation.isActive) continuation.resume(PhoneVerificationResult(AUTO_VERIFIED, normalizedPhone))
                        }
                        .addOnFailureListener {
                            logAuthException("phone_auto_sign_in", it)
                            if (continuation.isActive) continuation.resumeWith(Result.failure(it))
                        }
                }

                override fun onVerificationFailed(error: FirebaseException) {
                    logAuthException("phone_verify_failed", error)
                    if (continuation.isActive) continuation.resumeWith(Result.failure(error))
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    Log.i(tag, "Firebase phone OTP sent for $normalizedPhone")
                    if (continuation.isActive) continuation.resume(PhoneVerificationResult(verificationId, normalizedPhone))
                }
            }
            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(normalizedPhone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setCallbacks(callbacks)
                .build()
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }.onFailure { logAuthException("send_phone_otp", it) }

    override suspend fun verifyPhoneOtp(verificationId: String, otp: String): Result<FirebaseUser> = runCatching {
        if (verificationId == AUTO_VERIFIED) {
            auth.currentUser ?: error("Phone number auto-verified but no Firebase user is available yet.")
        } else {
            val credential = PhoneAuthProvider.getCredential(verificationId, otp.trim())
            auth.signInWithCredential(credential).await().user ?: error("Phone OTP sign-in failed")
        }
    }.onFailure { logAuthException("verify_phone_otp", it) }

    override suspend fun logout() { auth.signOut() }

    private fun normalizeIndianPhone(input: String): String {
        val digits = input.filter { it.isDigit() }
        val normalized = when {
            input.trim().startsWith("+") -> "+$digits"
            digits.length == 10 -> "+91$digits"
            digits.length == 12 && digits.startsWith("91") -> "+$digits"
            else -> error("Enter a valid 10 digit Indian phone number.")
        }
        require(Regex("^\\+91\\d{10}$").matches(normalized)) {
            "Phone number must be in +91XXXXXXXXXX format."
        }
        return normalized
    }

    private fun logAuthException(stage: String, error: Throwable) {
        if (error is FirebaseAuthException) {
            Log.e(tag, "FirebaseAuthException at $stage: code=${error.errorCode}, message=${error.message}", error)
        } else {
            Log.e(tag, "Firebase auth error at $stage: ${error.message}", error)
        }
        ConfigValidator.logFirebaseAuthFailure(error)
    }

    private companion object {
        const val AUTO_VERIFIED = "AUTO_VERIFIED"
    }
}

@Singleton
class RouteRepositoryImpl @Inject constructor(private val database: FirebaseDatabase) : RouteRepository {
    override val routes: List<RouteInfo> = sampleRoutes
    override fun observeVehicles(routeId: String): Flow<List<VehicleStatus>> = listen("routes/$routeId/vehicles") { snap ->
        snap.children.mapNotNull { it.getValue(VehicleStatus::class.java) }.ifEmpty { localVehicles(routeId) }
    }
    override fun observeReports(routeId: String): Flow<List<AvailabilityReport>> = listen("routes/$routeId/reports") { snap ->
        snap.children.mapNotNull { it.getValue(AvailabilityReport::class.java) }.sortedByDescending { it.timestamp }
    }
    override fun observeNotifications(uid: String): Flow<List<AppNotification>> = listen("users/$uid/notifications") { snap ->
        snap.children.mapNotNull { it.getValue(AppNotification::class.java) }.sortedByDescending { it.timestamp }
    }
    override fun observeStopStatuses(routeId: String): Flow<List<StopStatus>> = listen("routes/$routeId/stopStatus") { snap ->
        snap.children.mapNotNull { it.getValue(StopStatus::class.java) }.ifEmpty {
            routes.firstOrNull { it.id == routeId }?.stops.orEmpty().map { StopStatus(it.id, it.status, "Live stop data ready") }
        }
    }
    override suspend fun seedRouteIfNeeded(routeId: String) {
        val ref = database.reference.child("routes").child(routeId).child("vehicles")
        if (!ref.get().await().exists()) localVehicles(routeId).forEach { ref.child(it.vehicleId).setValue(it).await() }
    }
    override suspend fun reportAvailability(report: AvailabilityReport): Result<Unit> = runCatching {
        val id = database.reference.push().key ?: report.timestamp.toString()
        database.reference.child("routes").child(report.routeId).child("reports").child(id).setValue(report.copy(id = id)).await()
        database.reference.child("routes").child(report.routeId).child("vehicles").child(report.vehicleId).child("status").setValue(report.type).await()
    }
    override suspend fun saveFcmToken(uid: String, token: String): Result<Unit> = runCatching {
        database.reference.child("users").child(uid).child("fcmToken").setValue(token).await()
    }
    override suspend fun addNotification(uid: String, notification: AppNotification): Result<Unit> = runCatching {
        val id = database.reference.push().key ?: notification.timestamp.toString()
        database.reference.child("users").child(uid).child("notifications").child(id).setValue(notification.copy(id = id)).await()
    }
    private fun <T> listen(path: String, map: (DataSnapshot) -> T): Flow<T> = callbackFlow {
        val ref = database.reference.child(path)
        ref.keepSynced(true)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) { trySend(map(snapshot)) }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
    private fun localVehicles(routeId: String): List<VehicleStatus> {
        val route = routes.firstOrNull { it.id == routeId }
        val stops = route?.stops.orEmpty()
        return List(3) { index ->
            val stop = stops.getOrNull(((index + 1) * stops.size / 4).coerceIn(0, (stops.size - 1).coerceAtLeast(0)))
            VehicleStatus(
                vehicleId = "auto_${routeId}_0${index + 1}",
                label = "Auto ${index + 1}",
                routeId = routeId,
                status = listOf("AVAILABLE", "ON_ROUTE", "DELAYED")[index % 3],
                currentStopId = stop?.id.orEmpty(),
                kilometer = stop?.kilometer ?: (index + 1) * 2.0,
                speedKmph = 20.0 + index * 3,
                updatedBy = "System",
                delayMinutes = if (index == 2) 5 else 0,
                latitude = stop?.latitude ?: route?.stops?.firstOrNull()?.latitude ?: 12.9716,
                longitude = stop?.longitude ?: route?.stops?.firstOrNull()?.longitude ?: 77.5946
            )
        }
    }
}

@Singleton
class GeminiRepositoryImpl @Inject constructor() : GeminiRepository {
    override suspend fun getTravelAdvice(routeName: String, stopName: String, etaMinutes: Int, vehicleStatus: String): Result<AiSuggestion> = runCatching {
        if (!ConfigValidator.isGeminiConfigured()) {
            ConfigValidator.logGeminiDisabled()
            error("Gemini API key missing. Add GEMINI_API_KEY in local.properties.")
        }
        val prompt = "Suggest practical rural shared-auto travel timing for route $routeName, stop $stopName, ETA $etaMinutes minutes, status $vehicleStatus. Include three short tips."
        val text = GenerativeModel("gemini-1.5-flash", BuildConfig.GEMINI_API_KEY).generateContent(prompt).text.orEmpty()
        AiSuggestion(text.ifBlank { "Travel early and keep checking live ETA." }, text.lines().drop(1).filter { it.isNotBlank() }.take(3))
    }
}
