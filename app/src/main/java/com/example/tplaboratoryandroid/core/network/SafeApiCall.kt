package com.example.tplaboratoryandroid.core.network

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.data.remote.dto.ApiErrorResponse
import com.example.tplaboratoryandroid.domain.model.UploadFilePart
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

suspend fun <T, R> safeApiCall(
    gson: Gson,
    apiCall: suspend () -> Response<T>,
    transform: (T) -> R
): Resource<R> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body == null) {
                Resource.Error(
                    message = "Respons server kosong.",
                    httpCode = response.code()
                )
            } else {
                Resource.Success(transform(body))
            }
        } else {
            parseHttpError(gson, response.code(), response.errorBody()?.string())
        }
    } catch (e: SocketTimeoutException) {
        Resource.Error(
            message = "Waktu koneksi ke server habis. Silakan coba lagi.",
            cause = e
        )
    } catch (e: UnknownHostException) {
        Resource.Error(
            message = "Server tidak dapat dijangkau. Periksa koneksi internet Anda.",
            cause = e
        )
    } catch (e: IOException) {
        Resource.Error(
            message = "Gagal terhubung ke server. Periksa jaringan Anda.",
            cause = e
        )
    } catch (e: JsonSyntaxException) {
        Resource.Error(
            message = "Format data dari server tidak sesuai.",
            cause = e
        )
    } catch (e: JsonParseException) {
        Resource.Error(
            message = "Gagal memproses data dari server.",
            cause = e
        )
    } catch (e: IllegalArgumentException) {
        Resource.Error(
            message = e.message ?: "Konfigurasi permintaan tidak valid.",
            cause = e
        )
    } catch (e: IllegalStateException) {
        Resource.Error(
            message = e.message ?: "Data respons tidak valid.",
            cause = e
        )
    }
}

private fun parseHttpError(
    gson: Gson,
    httpCode: Int,
    rawErrorBody: String?
): Resource.Error {
    val parsedError = rawErrorBody
        ?.takeIf { it.isNotBlank() }
        ?.let {
            runCatching { gson.fromJson(it, ApiErrorResponse::class.java) }.getOrNull()
        }

    val fieldErrors = parsedError?.errors.orEmpty()
    val firstFieldMessage = fieldErrors.values.firstOrNull()?.firstOrNull()
    val message = parsedError?.message
        ?.takeIf { it.isNotBlank() }
        ?: firstFieldMessage
        ?: defaultHttpErrorMessage(httpCode)

    return Resource.Error(
        message = message,
        httpCode = httpCode,
        fieldErrors = fieldErrors
    )
}

private fun defaultHttpErrorMessage(httpCode: Int): String = when (httpCode) {
    400 -> "Permintaan tidak valid."
    401 -> "Sesi tidak valid atau kredensial salah."
    403 -> "Anda tidak memiliki izin untuk aksi ini."
    404 -> "Data tidak ditemukan."
    422 -> "Periksa kembali data yang dimasukkan."
    429 -> "Terlalu banyak percobaan. Coba lagi beberapa saat."
    in 500..599 -> "Terjadi kesalahan pada server."
    else -> "Terjadi kesalahan jaringan (kode $httpCode)."
}

fun String.toTextRequestBody(): RequestBody =
    toRequestBody("text/plain; charset=utf-8".toMediaType())

fun UploadFilePart.toMultipartPart(partName: String): MultipartBody.Part {
    val mediaType = mimeType.toMediaTypeOrNull() ?: "application/octet-stream".toMediaType()
    val body = bytes.toRequestBody(mediaType)
    return MultipartBody.Part.createFormData(partName, fileName, body)
}
