package com.example.tplaboratoryandroid.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class LoginResponseDto(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("access_token")
    val accessToken: String? = null,
    @SerializedName("token_type")
    val tokenType: String? = null,
    @SerializedName("admin")
    val admin: AdminDto? = null
)

data class AdminDto(
    @SerializedName("admin_id")
    val adminId: Int? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("nama_lengkap")
    val namaLengkap: String? = null,
    @SerializedName("peran")
    val peran: String? = null,
    @SerializedName("status_akses")
    val statusAkses: Boolean? = null,
    @SerializedName("last_login")
    val lastLogin: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)
