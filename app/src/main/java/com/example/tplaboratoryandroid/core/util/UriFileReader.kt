package com.example.tplaboratoryandroid.core.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.tplaboratoryandroid.domain.model.UploadFilePart

object FileUploadRules {
    const val MAX_IMAGE_BYTES = 2 * 1024 * 1024
    const val MAX_DOCUMENT_BYTES = 5 * 1024 * 1024

    val ALLOWED_IMAGE_MIME_TYPES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    val ALLOWED_DOCUMENT_MIME_TYPES = ALLOWED_IMAGE_MIME_TYPES + setOf(
        "application/pdf"
    )

    fun validateFileMetadata(
        mimeType: String?,
        sizeBytes: Long,
        allowedMimeTypes: Set<String>,
        maxBytes: Int,
        allowedLabel: String
    ): String? {
        val normalizedMime = mimeType?.lowercase()?.trim()
        if (normalizedMime.isNullOrEmpty() || normalizedMime !in allowedMimeTypes) {
            return "Format file tidak didukung. Gunakan $allowedLabel."
        }
        if (sizeBytes <= 0L) {
            return "File kosong atau tidak dapat dibaca."
        }
        if (sizeBytes > maxBytes) {
            val maxMb = maxBytes / (1024 * 1024)
            return "Ukuran file melebihi batas maksimal ${maxMb}MB."
        }
        return null
    }
}

sealed interface FileReadResult {
    data class Success(val part: UploadFilePart) : FileReadResult
    data class Error(val message: String) : FileReadResult
}

object UriFileReader {
    fun readImage(context: Context, uri: Uri): FileReadResult = readFile(
        context = context,
        uri = uri,
        allowedMimeTypes = FileUploadRules.ALLOWED_IMAGE_MIME_TYPES,
        maxBytes = FileUploadRules.MAX_IMAGE_BYTES,
        allowedLabel = "JPEG, PNG, atau WEBP"
    )

    fun readProofDocument(context: Context, uri: Uri): FileReadResult = readFile(
        context = context,
        uri = uri,
        allowedMimeTypes = FileUploadRules.ALLOWED_DOCUMENT_MIME_TYPES,
        maxBytes = FileUploadRules.MAX_DOCUMENT_BYTES,
        allowedLabel = "PDF, JPEG, PNG, atau WEBP"
    )

    private fun readFile(
        context: Context,
        uri: Uri,
        allowedMimeTypes: Set<String>,
        maxBytes: Int,
        allowedLabel: String
    ): FileReadResult {
        val resolver = context.contentResolver
        val fileName = queryDisplayName(context, uri) ?: "upload_${System.currentTimeMillis()}"
        val mimeType = resolver.getType(uri) ?: inferMimeTypeFromName(fileName)

        val bytes = try {
            resolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            } ?: return FileReadResult.Error("Gagal membuka file yang dipilih.")
        } catch (_: Exception) {
            return FileReadResult.Error("Gagal membaca file yang dipilih.")
        }

        val validationError = FileUploadRules.validateFileMetadata(
            mimeType = mimeType,
            sizeBytes = bytes.size.toLong(),
            allowedMimeTypes = allowedMimeTypes,
            maxBytes = maxBytes,
            allowedLabel = allowedLabel
        )
        if (validationError != null) {
            return FileReadResult.Error(validationError)
        }

        return FileReadResult.Success(
            UploadFilePart(
                fileName = fileName,
                mimeType = mimeType ?: "application/octet-stream",
                bytes = bytes
            )
        )
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun inferMimeTypeFromName(fileName: String): String? {
        val lower = fileName.lowercase()
        return when {
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".webp") -> "image/webp"
            lower.endsWith(".pdf") -> "application/pdf"
            else -> null
        }
    }
}
