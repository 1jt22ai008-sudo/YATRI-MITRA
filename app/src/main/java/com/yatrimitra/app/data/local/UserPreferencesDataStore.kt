package com.yatrimitra.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.yatrimitra.app.data.model.UserProfile
import com.yatrimitra.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("yatri_preferences")

@Singleton
class UserPreferencesDataStore @Inject constructor(@ApplicationContext private val context: Context) : UserPreferencesRepository {
    private val uidKey = stringPreferencesKey("uid")
    private val nameKey = stringPreferencesKey("name")
    private val phoneKey = stringPreferencesKey("phone")
    private val emailKey = stringPreferencesKey("email")
    private val routeKey = stringPreferencesKey("route")
    private val stopKey = stringPreferencesKey("stop")
    private val mutedKey = booleanPreferencesKey("muted")
    private val darkKey = booleanPreferencesKey("dark")
    override val profile: Flow<UserProfile> = context.dataStore.data.map {
        UserProfile(
            uid = it[uidKey].orEmpty(),
            name = it[nameKey] ?: "Yatri user",
            phone = it[phoneKey].orEmpty(),
            email = it[emailKey].orEmpty(),
            preferredRouteId = it[routeKey] ?: "blr_a1",
            preferredStopId = it[stopKey] ?: "blr_majestic",
            followedRouteIds = listOf(it[routeKey] ?: "blr_a1"),
            mutedNotifications = it[mutedKey] ?: false,
            darkMode = it[darkKey] ?: false
        )
    }
    override suspend fun saveProfile(profile: UserProfile) { context.dataStore.edit {
        it[uidKey] = profile.uid; it[nameKey] = profile.name; it[phoneKey] = profile.phone; it[emailKey] = profile.email
        it[routeKey] = profile.preferredRouteId; it[stopKey] = profile.preferredStopId; it[mutedKey] = profile.mutedNotifications; it[darkKey] = profile.darkMode
    } }
    override suspend fun setRouteAndStop(routeId: String, stopId: String) { context.dataStore.edit { it[routeKey] = routeId; it[stopKey] = stopId } }
    override suspend fun setDarkMode(enabled: Boolean) { context.dataStore.edit { it[darkKey] = enabled } }
    override suspend fun setMuted(enabled: Boolean) { context.dataStore.edit { it[mutedKey] = enabled } }
}
