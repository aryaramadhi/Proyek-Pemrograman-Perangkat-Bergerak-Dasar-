package com.example.tplaboratoryandroid.data.remote.interceptor

import com.example.tplaboratoryandroid.data.local.preferences.AuthPreferencesDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

object AuthHeaderMarker {
    const val HEADER_NAME = "X-Requires-Auth"
    const val HEADER_REQUIRED = "$HEADER_NAME: true"
}

// Attaches Bearer token only for endpoints annotated with AuthHeaderMarker.HEADER_REQUIRED.
class AuthInterceptor(
    private val authPreferences: AuthPreferencesDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requiresAuth = original.header(AuthHeaderMarker.HEADER_NAME) == "true"

        val builder = original.newBuilder()
            .removeHeader(AuthHeaderMarker.HEADER_NAME)
            .header("Accept", "application/json")

        if (requiresAuth) {
            val token = runBlocking { authPreferences.readToken() }
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(builder.build())
        if (requiresAuth && response.code == 401) {
            runBlocking { authPreferences.clearSession() }
        }
        return response
    }
}
