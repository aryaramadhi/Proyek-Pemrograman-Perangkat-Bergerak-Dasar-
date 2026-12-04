package com.example.tplaboratoryandroid.data.remote.api

import com.example.tplaboratoryandroid.data.remote.dto.ApiDataResponse
import com.example.tplaboratoryandroid.data.remote.dto.ApiMessageResponse
import com.example.tplaboratoryandroid.data.remote.dto.PublicationGrantDto
import com.example.tplaboratoryandroid.data.remote.dto.PublicationGrantRequestDto
import com.example.tplaboratoryandroid.data.remote.interceptor.AuthHeaderMarker
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PublicationApiService {
    // PublikasiHibahController returns raw JSON arrays/objects on GET endpoints.
    @GET("publikasi-hibah")
    suspend fun getAll(): Response<List<PublicationGrantDto>>

    @GET("publikasi-hibah/{id}")
    suspend fun getById(
        @Path("id") id: Int
    ): Response<PublicationGrantDto>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @POST("publikasi-hibah")
    suspend fun create(
        @Body request: PublicationGrantRequestDto
    ): Response<ApiDataResponse<PublicationGrantDto>>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @PUT("publikasi-hibah/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: PublicationGrantRequestDto
    ): Response<ApiDataResponse<PublicationGrantDto>>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @DELETE("publikasi-hibah/{id}")
    suspend fun delete(
        @Path("id") id: Int
    ): Response<ApiMessageResponse>
}
