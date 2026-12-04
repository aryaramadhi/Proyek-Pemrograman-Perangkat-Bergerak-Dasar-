package com.example.tplaboratoryandroid.domain.model

data class AdminProfile(
    val id: Int,
    val email: String,
    val fullName: String?,
    val role: String?,
    val accessEnabled: Boolean,
    val lastLogin: String?
)

data class AdminSession(
    val accessToken: String,
    val admin: AdminProfile
)

data class ResearchProject(
    val id: Int,
    val title: String,
    val author: String?,
    val description: String,
    val mainImagePath: String?,
    val mainImageUrl: String?,
    val supportingImage1Path: String?,
    val supportingImage1Url: String?,
    val supportingImage2Path: String?,
    val supportingImage2Url: String?,
    val startDate: String?,
    val endDate: String?,
    val status: String,
    val adminId: Int?,
    val adminName: String?,
    val createdAt: String?,
    val updatedAt: String?
)

data class PublicationGrant(
    val id: Int,
    val type: String?,
    val title: String,
    val author: String?,
    val journalOrScheme: String?,
    val year: Int?,
    val description: String?,
    val externalLink: String?,
    val projectId: Int?,
    val adminId: Int?,
    val createdAt: String?,
    val updatedAt: String?
)

data class NewsArticle(
    val id: Int,
    val title: String,
    val author: String?,
    val releaseDate: String?,
    val content: String?,
    val mainImagePath: String?,
    val mainImageUrl: String?,
    val supportingImage1Path: String?,
    val supportingImage1Url: String?,
    val supportingImage2Path: String?,
    val supportingImage2Url: String?,
    val topic: String?,
    val adminId: Int?,
    val adminName: String?,
    val createdAt: String?,
    val updatedAt: String?
)

data class Achievement(
    val id: Int,
    val title: String,
    val author: String?,
    val organizer: String?,
    val level: String?,
    val year: Int?,
    val description: String?,
    val mainImagePath: String?,
    val mainImageUrl: String?,
    val proofDocumentPath: String?,
    val proofDocumentUrl: String?,
    val supportingImage1Path: String?,
    val supportingImage1Url: String?,
    val supportingImage2Path: String?,
    val supportingImage2Url: String?,
    val projectId: Int?,
    val createdAt: String?,
    val updatedAt: String?
)

data class UploadFilePart(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UploadFilePart) return false
        return fileName == other.fileName && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

data class ResearchUpsertInput(
    val title: String,
    val author: String?,
    val description: String,
    val startDate: String,
    val endDate: String?,
    val status: String,
    val mainImage: UploadFilePart? = null,
    val supportingImage1: UploadFilePart? = null,
    val supportingImage2: UploadFilePart? = null,
    val removeSupportingImages: Boolean = false
)

data class PublicationUpsertInput(
    val type: String?,
    val title: String,
    val author: String?,
    val journalOrScheme: String?,
    val year: Int?,
    val description: String?,
    val externalLink: String?,
    val projectId: Int? = null
)

data class NewsUpsertInput(
    val title: String,
    val author: String?,
    val releaseDate: String?,
    val content: String?,
    val topic: String?,
    val mainImage: UploadFilePart? = null,
    val supportingImage1: UploadFilePart? = null,
    val supportingImage2: UploadFilePart? = null,
    val removeSupportingImages: Boolean = false
)

data class AchievementUpsertInput(
    val title: String,
    val author: String?,
    val organizer: String?,
    val level: String?,
    val year: Int?,
    val description: String?,
    val projectId: Int? = null,
    val mainImage: UploadFilePart? = null,
    val proofDocument: UploadFilePart? = null,
    val supportingImage1: UploadFilePart? = null,
    val supportingImage2: UploadFilePart? = null,
    val removeSupportingImages: Boolean = false
)
