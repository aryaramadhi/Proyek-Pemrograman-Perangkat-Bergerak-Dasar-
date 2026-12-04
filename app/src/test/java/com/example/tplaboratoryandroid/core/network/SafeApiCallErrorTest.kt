package com.example.tplaboratoryandroid.core.network

import com.example.tplaboratoryandroid.core.common.Resource
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class SafeApiCallErrorTest {

    private val gson = Gson()
    private val jsonMediaType = "application/json".toMediaType()

    @Test
    fun mapsHttp422ValidationErrorsAndFieldMessages() = runBlocking {
        val rawBody = """
            {
              "message": "The tautan eksternal has already been taken.",
              "errors": {
                "tautan_eksternal": ["The tautan eksternal has already been taken."]
              }
            }
        """.trimIndent()
        val result = safeApiCall(
            gson = gson,
            apiCall = { Response.error<String>(422, rawBody.toResponseBody(jsonMediaType)) },
            transform = { it }
        )

        assertTrue(result is Resource.Error)
        val error = result as Resource.Error
        assertEquals(422, error.httpCode)
        assertEquals("The tautan eksternal has already been taken.", error.message)
        assertEquals(
            listOf("The tautan eksternal has already been taken."),
            error.fieldErrors["tautan_eksternal"]
        )
    }

    @Test
    fun mapsHttp401And403ErrorsWithStatusCodes() = runBlocking {
        val unauth = safeApiCall(
            gson = gson,
            apiCall = {
                Response.error<String>(401, """{"message":"Unauthenticated."}""".toResponseBody(jsonMediaType))
            },
            transform = { it }
        ) as Resource.Error
        assertEquals(401, unauth.httpCode)
        assertEquals("Unauthenticated.", unauth.message)

        val forbidden = safeApiCall(
            gson = gson,
            apiCall = {
                Response.error<String>(403, """{"message":"Akses ditolak."}""".toResponseBody(jsonMediaType))
            },
            transform = { it }
        ) as Resource.Error
        assertEquals(403, forbidden.httpCode)
        assertEquals("Akses ditolak.", forbidden.message)
    }

    @Test
    fun mapsNetworkFailureAndTimeoutCleanly() = runBlocking {
        val ioError = safeApiCall<String, String>(
            gson = gson,
            apiCall = { throw IOException("Failed to connect") },
            transform = { it }
        ) as Resource.Error
        assertEquals("Gagal terhubung ke server. Periksa jaringan Anda.", ioError.message)

        val timeoutError = safeApiCall<String, String>(
            gson = gson,
            apiCall = { throw SocketTimeoutException("timeout") },
            transform = { it }
        ) as Resource.Error
        assertEquals("Waktu koneksi ke server habis. Silakan coba lagi.", timeoutError.message)
    }
}
