/**
 * Updated API service interface with modern Kotlinx Serialization support
 * Uses latest Retrofit patterns with suspend functions and proper error handling
 */
package com.cap.mvi_demo.features.auth.data.api

import com.cap.mvi_demo.features.auth.data.dto.LoginRequestDto
import com.cap.mvi_demo.features.auth.data.dto.LoginResponseDto
import com.cap.mvi_demo.core.common.AppConstants
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    
    @POST(AppConstants.LOGIN_ENDPOINT)
    suspend fun login(@Body loginRequest: LoginRequestDto): Response<LoginResponseDto>
    
    // Future enhancement: Token refresh endpoint
    // @POST("api/refresh_token")
    // suspend fun refreshToken(@Body request: RefreshTokenRequestDto): Response<LoginResponseDto>
    
    // Future enhancement: Logout endpoint
    // @POST("api/logout")
    // suspend fun logout(@Header("Authorization") token: String): Response<Unit>
}
