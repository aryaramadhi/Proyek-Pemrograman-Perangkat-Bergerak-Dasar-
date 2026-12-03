package com.example.tplaboratoryandroid.core.network

import com.example.tplaboratoryandroid.BuildConfig
import java.net.URI

object ImageUrlNormalizer {
    private const val EMULATOR_HOST = "10.0.2.2"
    private val LOCAL_HOSTS = setOf("localhost", "127.0.0.1")

    fun normalize(
        rawUrl: String?,
        isDebug: Boolean = BuildConfig.DEBUG,
        apiBaseUrl: String = BuildConfig.API_BASE_URL
    ): String? {
        val trimmed = rawUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        val resolved = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            resolveRelativePath(trimmed, apiBaseUrl) ?: return null
        }

        if (!isDebug) {
            return resolved
        }

        val uri = runCatching { URI(resolved) }.getOrNull() ?: return resolved
        val scheme = uri.scheme?.lowercase() ?: return resolved
        val host = uri.host?.lowercase() ?: return resolved

        // Only rewrite cleartext local dev hosts on debug emulator; never touch HTTPS or non-local hosts.
        if (scheme != "http" || host !in LOCAL_HOSTS) {
            return resolved
        }

        return runCatching {
            URI(
                uri.scheme,
                uri.userInfo,
                EMULATOR_HOST,
                uri.port,
                uri.path,
                uri.query,
                uri.fragment
            ).toString()
        }.getOrDefault(resolved)
    }

    private fun resolveRelativePath(relativePath: String, apiBaseUrl: String): String? {
        val baseUri = runCatching { URI(apiBaseUrl.trim()) }.getOrNull() ?: return null
        val scheme = baseUri.scheme ?: return null
        val host = baseUri.host ?: return null
        val normalizedPath = if (relativePath.startsWith("/")) relativePath else "/$relativePath"
        return runCatching {
            URI(scheme, baseUri.userInfo, host, baseUri.port, normalizedPath, null, null).toString()
        }.getOrNull()
    }
}
