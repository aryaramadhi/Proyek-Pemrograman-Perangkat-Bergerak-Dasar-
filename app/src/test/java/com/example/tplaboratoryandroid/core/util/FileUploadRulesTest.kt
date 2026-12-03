package com.example.tplaboratoryandroid.core.util

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FileUploadRulesTest {

    @Test
    fun acceptsValidImagesWithinSizeLimit() {
        assertNull(
            FileUploadRules.validateFileMetadata(
                mimeType = "image/jpeg",
                sizeBytes = 500_000L,
                allowedMimeTypes = FileUploadRules.ALLOWED_IMAGE_MIME_TYPES,
                maxBytes = FileUploadRules.MAX_IMAGE_BYTES,
                allowedLabel = "JPEG, PNG, atau WEBP"
            )
        )
        assertNull(
            FileUploadRules.validateFileMetadata(
                mimeType = "image/webp",
                sizeBytes = FileUploadRules.MAX_IMAGE_BYTES.toLong(),
                allowedMimeTypes = FileUploadRules.ALLOWED_IMAGE_MIME_TYPES,
                maxBytes = FileUploadRules.MAX_IMAGE_BYTES,
                allowedLabel = "JPEG, PNG, atau WEBP"
            )
        )
    }

    @Test
    fun rejectsOversizedOrUnsupportedImage() {
        assertNotNull(
            FileUploadRules.validateFileMetadata(
                mimeType = "image/png",
                sizeBytes = FileUploadRules.MAX_IMAGE_BYTES.toLong() + 1L,
                allowedMimeTypes = FileUploadRules.ALLOWED_IMAGE_MIME_TYPES,
                maxBytes = FileUploadRules.MAX_IMAGE_BYTES,
                allowedLabel = "JPEG, PNG, atau WEBP"
            )
        )
        assertNotNull(
            FileUploadRules.validateFileMetadata(
                mimeType = "application/pdf",
                sizeBytes = 100_000L,
                allowedMimeTypes = FileUploadRules.ALLOWED_IMAGE_MIME_TYPES,
                maxBytes = FileUploadRules.MAX_IMAGE_BYTES,
                allowedLabel = "JPEG, PNG, atau WEBP"
            )
        )
    }

    @Test
    fun acceptsPdfProofDocumentUpToFiveMegabytes() {
        assertNull(
            FileUploadRules.validateFileMetadata(
                mimeType = "application/pdf",
                sizeBytes = FileUploadRules.MAX_DOCUMENT_BYTES.toLong(),
                allowedMimeTypes = FileUploadRules.ALLOWED_DOCUMENT_MIME_TYPES,
                maxBytes = FileUploadRules.MAX_DOCUMENT_BYTES,
                allowedLabel = "PDF, JPEG, PNG, atau WEBP"
            )
        )
        assertNotNull(
            FileUploadRules.validateFileMetadata(
                mimeType = "application/pdf",
                sizeBytes = FileUploadRules.MAX_DOCUMENT_BYTES.toLong() + 1L,
                allowedMimeTypes = FileUploadRules.ALLOWED_DOCUMENT_MIME_TYPES,
                maxBytes = FileUploadRules.MAX_DOCUMENT_BYTES,
                allowedLabel = "PDF, JPEG, PNG, atau WEBP"
            )
        )
    }
}
