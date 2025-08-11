/**
 * Updated API service interface with modern Kotlinx Serialization support
 * Uses latest Retrofit patterns with suspend functions and proper error handling
 */
package com.cap.mvi_demo.features.auth.data.api

import com.cap.mvi_demo.features.auth.data.dto.LoginRequestDto
import com.cap.mvi_demo.features.auth.data.dto.LoginResponseDto
import com.cap.mvi_demo.features.auth.data.dto.RefreshTokenResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(@Body loginRequest: LoginRequestDto): Response<LoginResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body registerRequest: LoginRequestDto): Response<LoginResponseDto>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Header("Authorization") refreshToken: String): Response<RefreshTokenResponseDto>

    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<Unit>
}
