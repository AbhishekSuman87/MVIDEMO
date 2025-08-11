/**
 * Data Transfer Objects (DTOs) for API communication
 * These handle serialization/deserialization and map to domain entities
 */
@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)

package com.cap.mvi_demo.features.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.cap.mvi_demo.features.auth.domain.entities.User
import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.domain.repositories.AuthResult
import com.cap.mvi_demo.features.auth.domain.repositories.TokenPair

/**
 * Login request DTO matching API contract
 */
@Serializable
data class LoginRequestDto(
    @SerialName("Email")
    val email: String,
    @SerialName("Pwd")
    val password: String,
    @SerialName("Device")
    val device: String,
    @SerialName("VCode")
    val vCode: String,
    @SerialName("ProgID")
    val progId: String
)

/**
 * Login response DTO matching API contract
 */
@Serializable
data class LoginResponseDto(
    @SerialName("access_token")
    val accessToken: String = "",
    @SerialName("refresh_token")
    val refreshToken: String = "",
    @SerialName("expires_in")
    val expiresIn: Long = 3600L,
    @SerialName("UserId")
    val userId: Int = 0,
    @SerialName("RoleID")
    val roleId: Int = 0,
    @SerialName("Name")
    val name: String = "",
    @SerialName("Points")
    val points: Int = 0,
    @SerialName("LastVisit")
    val lastVisit: String = "",
    @SerialName("LastScrId")
    val lastScrId: String = "",
    @SerialName("Subscriber")
    val subscriber: Int = 0
)

/**
 * Refresh token response DTO
 */
@Serializable
data class RefreshTokenResponseDto(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("refresh_token")
    val refreshToken: String,
    @SerialName("expires_in")
    val expiresIn: Long = 3600L
)

// Mapping extensions from DTO to Domain
fun LoginResponseDto.toDomain(): AuthResult = AuthResult(
    user = User(
        id = userId.toString(),
        name = name,
        email = "", // Not provided in response, would need separate call
        roleId = roleId,
        points = points,
        lastVisit = lastVisit,
        isSubscriber = subscriber == 1
    ),
    accessToken = accessToken,
    refreshToken = refreshToken,
    expiresIn = expiresIn
)

fun RefreshTokenResponseDto.toDomain(): TokenPair = TokenPair(
    accessToken = accessToken,
    refreshToken = refreshToken,
    expiresIn = expiresIn
)

// Mapping extensions from Domain to DTO
fun LoginCredentials.toDto(): LoginRequestDto = LoginRequestDto(
    email = email.value, // Extract string value from Email value class
    password = password.value, // Extract string value from Password value class
    device = "Android", // Default device type
    vCode = "", // Can be empty for basic login
    progId = "MVI_DEMO" // Application identifier
)
