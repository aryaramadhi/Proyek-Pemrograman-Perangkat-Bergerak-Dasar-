package com.example.tplaboratoryandroid.data.remote.api

import com.example.tplaboratoryandroid.data.remote.dto.ApiDataResponse
import com.example.tplaboratoryandroid.data.remote.dto.ApiMessageResponse
import com.example.tplaboratoryandroid.data.remote.dto.ResearchProjectDto
import com.example.tplaboratoryandroid.data.remote.interceptor.AuthHeaderMarker
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path

interface ResearchApiService {
    // ProyekRisetController wraps GET responses in { message, data }.
    @GET("proyek-riset")
    suspend fun getAll(): Response<ApiDataResponse<List<ResearchProjectDto>>>

    @GET("proyek-riset/{id}")
    suspend fun getById(
        @Path("id") id: Int
    ): Response<ApiDataResponse<ResearchProjectDto>>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @Multipart
    @POST("proyek-riset")
    suspend fun create(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
        @Part supportingImage1: MultipartBody.Part?,
        @Part supportingImage2: MultipartBody.Part?
    ): Response<ApiDataResponse<ResearchProjectDto>>

    // Backend registers Route::match(['put', 'post'], '/proyek-riset/{id}') to support multipart uploads.
    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @Multipart
    @POST("proyek-riset/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
        @Part supportingImage1: MultipartBody.Part?,
        @Part supportingImage2: MultipartBody.Part?
    ): Response<ApiDataResponse<ResearchProjectDto>>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @DELETE("proyek-riset/{id}")
    suspend fun delete(
        @Path("id") id: Int
    ): Response<ApiMessageResponse>
}
