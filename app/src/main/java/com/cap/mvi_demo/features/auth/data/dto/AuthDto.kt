/**
 * Data Transfer Objects (DTOs) for API communication
 * These handle serialization/deserialization and map to domain entities
 */
package com.cap.mvi_demo.features.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.cap.mvi_demo.features.auth.domain.entities.User
import com.cap.mvi_demo.features.auth.domain.entities.AccessToken
import com.cap.mvi_demo.features.auth.domain.entities.RefreshToken
import com.cap.mvi_demo.features.auth.domain.repositories.AuthResult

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
    val subscriber: Int = 0,
    @SerialName("Modules")
    val modules: String = "",
    @SerialName("Notes")
    val notes: String = "",
    @SerialName("Surveys")
    val surveys: String = "",
    @SerialName("hwScore")
    val hwScore: String = "",
    @SerialName("hwPrevScore")
    val hwPrevScore: String = "",
    @SerialName("Streak")
    val streak: String = "",
    @SerialName("WkDays")
    val wkDays: String = "",
    @SerialName("WkHours")
    val wkHours: String = "",
    @SerialName("IsCoach")
    val isCoach: Boolean = false,
    @SerialName("Email")
    val email: String = "",
    @SerialName("Errors")
    val errors: String = "",
    @SerialName("ActKeys")
    val actKeys: List<String> = emptyList(),
    @SerialName("BkMrkScrs")
    val bkMrkScrs: List<String> = emptyList(),
    @SerialName("refresh_token")
    val refreshToken: String = "",
    @SerialName("NoOfVisits")
    val noOfVisits: Int = 0
)

/**
 * Extension functions for mapping DTOs to domain entities
 * Following Single Responsibility Principle for data transformation
 */
fun LoginResponseDto.toDomain(): AuthResult {
    if (errors.isNotEmpty()) {
        throw Exception(errors)
    }

    return AuthResult(
        user = User(
            userId = userId,
            roleId = roleId,
            name = name,
            email = email,
            points = points,
            lastVisit = lastVisit,
            lastScrId = lastScrId,
            subscriber = subscriber,
            modules = modules,
            notes = notes,
            surveys = surveys,
            hwScore = hwScore,
            hwPrevScore = hwPrevScore,
            streak = streak,
            wkDays = wkDays,
            wkHours = wkHours,
            isCoach = isCoach,
            noOfVisits = noOfVisits,
            actKeys = actKeys,
            bkMrkScrs = bkMrkScrs
        ),
        accessToken = AccessToken(accessToken),
        refreshToken = RefreshToken(refreshToken)
    )
}

/**
 * Extension functions for mapping domain entities to DTOs
 */
fun com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials.toDto(): LoginRequestDto {
    return LoginRequestDto(
        email = email.value,
        password = password.value,
        device = com.cap.mvi_demo.core.common.AppConstants.DEVICE_TYPE,
        vCode = com.cap.mvi_demo.core.common.AppConstants.DEFAULT_VCODE,
        progId = com.cap.mvi_demo.core.common.AppConstants.DEFAULT_PROG_ID
    )
}
