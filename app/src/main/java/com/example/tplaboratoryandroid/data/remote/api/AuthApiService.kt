package com.example.tplaboratoryandroid.data.remote.api

import com.example.tplaboratoryandroid.data.remote.dto.AdminDto
import com.example.tplaboratoryandroid.data.remote.dto.ApiDataResponse
import com.example.tplaboratoryandroid.data.remote.dto.ApiMessageResponse
import com.example.tplaboratoryandroid.data.remote.dto.LoginRequestDto
import com.example.tplaboratoryandroid.data.remote.dto.LoginResponseDto
import com.example.tplaboratoryandroid.data.remote.interceptor.AuthHeaderMarker
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST

interface AuthApiService {
    @POST("login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<LoginResponseDto>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @GET("me")
    suspend fun getMe(): Response<ApiDataResponse<AdminDto>>

    @Headers(AuthHeaderMarker.HEADER_REQUIRED)
    @POST("logout")
    suspend fun logout(): Response<ApiMessageResponse>
}
