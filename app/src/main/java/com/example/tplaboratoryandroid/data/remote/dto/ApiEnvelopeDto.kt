package com.example.tplaboratoryandroid.data.remote.dto

import com.google.gson.annotations.SerializedName

// Envelope returned by ProyekRiset GET endpoints, /me, and all POST/PUT mutations.
data class ApiDataResponse<T>(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: T? = null
)

data class ApiMessageResponse(
    @SerializedName("message")
    val message: String? = null
)

data class ApiErrorResponse(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("errors")
    val errors: Map<String, List<String>>? = null
)
