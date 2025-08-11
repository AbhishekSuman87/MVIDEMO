/**
 * Domain layer entities representing core business objects
 * These are pure business logic with no external dependencies
 */
package com.cap.mvi_demo.features.auth.domain.entities

import kotlinx.serialization.Serializable

/**
 * User entity representing authenticated user
 * Contains business rules and validation logic
 */
@Serializable
data class User(
    val userId: Int,
    val roleId: Int,
    val name: String,
    val email: String,
    val points: Int,
    val lastVisit: String,
    val lastScrId: String,
    val subscriber: Int,
    val modules: String,
    val notes: String,
    val surveys: String,
    val hwScore: String,
    val hwPrevScore: String,
    val streak: String,
    val wkDays: String,
    val wkHours: String,
    val isCoach: Boolean,
    val noOfVisits: Int,
    val actKeys: List<String> = emptyList(),
    val bkMrkScrs: List<String> = emptyList()
) {
    /**
     * Business rule: Check if user has coaching privileges
     */
    fun hasCoachingAccess(): Boolean = isCoach

    /**
     * Business rule: Check if user is an active subscriber
     */
    fun isActiveSubscriber(): Boolean = subscriber > 0

    /**
     * Business rule: Get user display name with fallback
     */
    fun getDisplayName(): String = name.ifEmpty { email.substringBefore("@") }
}

/**
 * Authentication credentials value object
 * Ensures immutability and validation
 */
@JvmInline
value class Email(val value: String) {
    init {
        require(value.isNotBlank()) { "Email cannot be blank" }
        require(value.matches(EMAIL_REGEX)) { "Invalid email format" }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

@JvmInline
value class Password(val value: String) {
    init {
        require(value.isNotBlank()) { "Password cannot be blank" }
    }
}

/**
 * Authentication tokens value objects
 */
@JvmInline
value class AccessToken(val value: String) {
    init {
        require(value.isNotBlank()) { "Access token cannot be blank" }
    }
}

@JvmInline
value class RefreshToken(val value: String) {
    init {
        require(value.isNotBlank()) { "Refresh token cannot be blank" }
    }
}

/**
 * Login credentials combining email and password
 */
data class LoginCredentials(
    val email: Email,
    val password: Password
)
