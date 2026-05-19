package com.yatrimitra.app.util

import android.util.Log
import com.google.firebase.FirebaseApp
import com.yatrimitra.app.BuildConfig

object ConfigValidator {
    private const val TAG = "YatriMitraConfig"

    fun isGeminiConfigured(): Boolean = isUsableKey(BuildConfig.GEMINI_API_KEY)

    fun isGoogleSignInConfigured(): Boolean = BuildConfig.WEB_CLIENT_ID.isNotBlank() &&
        !looksLikePlaceholder(BuildConfig.WEB_CLIENT_ID) &&
        !BuildConfig.WEB_CLIENT_ID.contains("demo", ignoreCase = true)

    fun logFirebaseConfig(app: FirebaseApp?) {
        if (app == null) {
            Log.e(TAG, "Firebase invalid: FirebaseApp is null. Check app/google-services.json and google-services Gradle plugin.")
            return
        }
        val options = app.options
        val projectId = options.projectId.orEmpty()
        val appId = options.applicationId.orEmpty()
        val apiKey = options.apiKey.orEmpty()
        if (projectId != "yatrimitranew") {
            Log.w(TAG, "Firebase config warning: projectId is '$projectId', expected 'yatrimitranew'.")
        } else {
            Log.i(TAG, "Firebase config OK: projectId=yatrimitranew.")
        }
        if (appId.isBlank()) {
            Log.e(TAG, "Firebase invalid: google_app_id is blank. Regenerate app/google-services.json.")
        }
        if (!isUsableKey(apiKey)) {
            Log.e(TAG, "Firebase invalid: API key from google-services.json is blank or placeholder.")
        } else {
            Log.i(TAG, "Firebase API key present from google-services.json.")
        }
    }

    fun logOptionalFeatureConfig() {
        Log.i(TAG, "Maps config OK: OpenStreetMap/OSMDroid active. No MAPS_API_KEY required.")

        if (isGeminiConfigured()) Log.i(TAG, "Gemini config OK: GEMINI_API_KEY present.")
        else Log.w(TAG, "Gemini disabled: GEMINI_API_KEY is missing or placeholder in local.properties.")

        if (isGoogleSignInConfigured()) Log.i(TAG, "Google sign-in config OK: WEB_CLIENT_ID present.")
        else Log.w(TAG, "Google sign-in warning: WEB_CLIENT_ID is missing or placeholder in local.properties.")
    }

    fun logFirebaseAuthFailure(error: Throwable) {
        Log.e(TAG, "Firebase Auth failed. Check provider enablement, SHA fingerprints, package com.yatrimitra.app, and google-services.json API key.", error)
    }

    fun logGeminiDisabled() {
        Log.w(TAG, "Gemini request skipped: GEMINI_API_KEY is missing or placeholder.")
    }

    private fun isUsableKey(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isNotBlank() &&
            !looksLikePlaceholder(trimmed) &&
            !trimmed.contains("demo", ignoreCase = true)
    }

    private fun looksLikePlaceholder(value: String): Boolean {
        val normalized = value.uppercase()
        return normalized.startsWith("PASTE") && normalized.contains("YOUR")
    }
}
