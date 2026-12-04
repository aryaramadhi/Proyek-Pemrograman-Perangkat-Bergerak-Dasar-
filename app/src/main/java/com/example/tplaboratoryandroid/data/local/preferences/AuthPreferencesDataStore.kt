package com.example.tplaboratoryandroid.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.tplaboratoryandroid.domain.model.AdminProfile
import com.example.tplaboratoryandroid.domain.model.AdminSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tp_laboratory_auth_preferences"
)

class AuthPreferencesDataStore(
    private val context: Context
) {
    private object Keys {
        val AccessToken = stringPreferencesKey("access_token")
        val AdminId = intPreferencesKey("admin_id")
        val AdminEmail = stringPreferencesKey("admin_email")
        val AdminName = stringPreferencesKey("admin_name")
        val AdminRole = stringPreferencesKey("admin_role")
        val AdminAccessEnabled = booleanPreferencesKey("admin_access_enabled")
        val AdminLastLogin = stringPreferencesKey("admin_last_login")
    }

    val accessTokenFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[Keys.AccessToken]?.takeIf { it.isNotBlank() }
    }

    val sessionFlow: Flow<AdminSession?> = context.authDataStore.data.map { prefs ->
        val token = prefs[Keys.AccessToken]?.takeIf { it.isNotBlank() } ?: return@map null
        val id = prefs[Keys.AdminId] ?: return@map null
        val email = prefs[Keys.AdminEmail]?.takeIf { it.isNotBlank() } ?: return@map null
        AdminSession(
            accessToken = token,
            admin = AdminProfile(
                id = id,
                email = email,
                fullName = prefs[Keys.AdminName],
                role = prefs[Keys.AdminRole],
                accessEnabled = prefs[Keys.AdminAccessEnabled] ?: true,
                lastLogin = prefs[Keys.AdminLastLogin]
            )
        )
    }

    suspend fun readToken(): String? = accessTokenFlow.first()

    suspend fun saveSession(token: String, admin: AdminProfile) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.AccessToken] = token
            prefs[Keys.AdminId] = admin.id
            prefs[Keys.AdminEmail] = admin.email
            if (admin.fullName != null) prefs[Keys.AdminName] = admin.fullName else prefs.remove(Keys.AdminName)
            if (admin.role != null) prefs[Keys.AdminRole] = admin.role else prefs.remove(Keys.AdminRole)
            prefs[Keys.AdminAccessEnabled] = admin.accessEnabled
            if (admin.lastLogin != null) prefs[Keys.AdminLastLogin] = admin.lastLogin else prefs.remove(Keys.AdminLastLogin)
        }
    }

    suspend fun updateAdminProfile(admin: AdminProfile) {
        context.authDataStore.edit { prefs ->
            if (prefs[Keys.AccessToken].isNullOrBlank()) return@edit
            prefs[Keys.AdminId] = admin.id
            prefs[Keys.AdminEmail] = admin.email
            if (admin.fullName != null) prefs[Keys.AdminName] = admin.fullName else prefs.remove(Keys.AdminName)
            if (admin.role != null) prefs[Keys.AdminRole] = admin.role else prefs.remove(Keys.AdminRole)
            prefs[Keys.AdminAccessEnabled] = admin.accessEnabled
            if (admin.lastLogin != null) prefs[Keys.AdminLastLogin] = admin.lastLogin else prefs.remove(Keys.AdminLastLogin)
        }
    }

    suspend fun clearSession() {
        context.authDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
