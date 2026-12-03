package com.example.tplaboratoryandroid.data.remote.api

import com.example.tplaboratoryandroid.data.remote.dto.ApiDataResponse
import com.example.tplaboratoryandroid.data.remote.dto.ApiMessageResponse
import com.example.tplaboratoryandroid.data.remote.dto.NewsArticleDto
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

interface NewsApiService {
    // BeritaIsuController returns raw JSON arrays/objects on GET endpoints.
    @GET("berita-isu")
    suspend fun getAll(): Response<List<NewsArticleDto>>

    @GET("berita-isu/{id}")
    suspend fun getById(
        @Path("id") id: Int
    ): Response<NewsArticleDto>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @Multipart
    @POST("berita-isu")
    suspend fun create(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
        @Part supportingImage1: MultipartBody.Part?,
        @Part supportingImage2: MultipartBody.Part?
    ): Response<ApiDataResponse<NewsArticleDto>>

    // Backend registers Route::match(['put', 'post'], '/berita-isu/{id}') to support multipart uploads.
    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @Multipart
    @POST("berita-isu/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
        @Part supportingImage1: MultipartBody.Part?,
        @Part supportingImage2: MultipartBody.Part?
    ): Response<ApiDataResponse<NewsArticleDto>>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @DELETE("berita-isu/{id}")
    suspend fun delete(
        @Path("id") id: Int
    ): Response<ApiMessageResponse>
}
