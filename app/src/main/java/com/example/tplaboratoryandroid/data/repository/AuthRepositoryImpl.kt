package com.example.tplaboratoryandroid.data.repository

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.core.network.safeApiCall
import com.example.tplaboratoryandroid.data.local.preferences.AuthPreferencesDataStore
import com.example.tplaboratoryandroid.data.mapper.toDomainOrNull
import com.example.tplaboratoryandroid.data.remote.api.AuthApiService
import com.example.tplaboratoryandroid.data.remote.dto.LoginRequestDto
import com.example.tplaboratoryandroid.domain.model.AdminProfile
import com.example.tplaboratoryandroid.domain.model.AdminSession
import com.example.tplaboratoryandroid.domain.repository.AuthRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val authApiService: AuthApiService,
    private val authPreferences: AuthPreferencesDataStore,
    private val gson: Gson
) : AuthRepository {

    override val sessionFlow: Flow<AdminSession?> = authPreferences.sessionFlow

    override suspend fun login(email: String, password: String): Resource<AdminSession> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { authApiService.login(LoginRequestDto(email = email.trim(), password = password)) },
            transform = { dto ->
                val token = dto.accessToken?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Token autentikasi tidak ditemukan pada respons server.")
                val admin = dto.admin?.toDomainOrNull()
                    ?: throw IllegalStateException("Data profil admin tidak ditemukan pada respons server.")
                AdminSession(accessToken = token, admin = admin)
            }
        )

        if (result is Resource.Success) {
            authPreferences.saveSession(result.data.accessToken, result.data.admin)
        }
        return result
    }

    override suspend fun fetchCurrentAdmin(): Resource<AdminProfile> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { authApiService.getMe() },
            transform = { envelope ->
                envelope.data?.toDomainOrNull()
                    ?: throw IllegalStateException("Data profil admin kosong.")
            }
        )

        when (result) {
            is Resource.Success -> authPreferences.updateAdminProfile(result.data)
            is Resource.Error -> {
                if (result.httpCode == 401) {
                    authPreferences.clearSession()
                }
            }
            Resource.Loading -> Unit
        }
        return result
    }

    override suspend fun logout(): Resource<Unit> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { authApiService.logout() },
            transform = { Unit }
        )

        if (result is Resource.Success || (result is Resource.Error && result.httpCode == 401)) {
            authPreferences.clearSession()
        }
        return result
    }

    override suspend fun clearLocalSession() {
        authPreferences.clearSession()
    }
}
