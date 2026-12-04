package com.example.tplaboratoryandroid.core.common

sealed interface Resource<out T> {
    data object Loading : Resource<Nothing>

    data class Success<T>(val data: T) : Resource<T>

    data class Error(
        val message: String,
        val httpCode: Int? = null,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
        val cause: Throwable? = null
    ) : Resource<Nothing>
}
