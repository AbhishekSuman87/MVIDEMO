package com.cap.mvi_demo.features.auth.domain.entities

/**
 * Domain entity for email following Clean Architecture principles
 * Encapsulates email validation logic within the domain
 */
@JvmInline
value class Email(val value: String) {
    init {
        require(value.isNotBlank()) { "Email cannot be blank" }
        require(isValidFormat(value)) { "Invalid email format" }
        require(value.length <= MAX_LENGTH) { "Email is too long" }
    }

    private fun isValidFormat(email: String): Boolean {
        return EMAIL_REGEX.matches(email)
    }

    companion object {
        private const val MAX_LENGTH = 254
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

/**
 * Domain entity for password following Clean Architecture principles
 * Encapsulates password validation logic within the domain
 */
@JvmInline
value class Password(val value: String) {
    init {
        require(value.isNotBlank()) { "Password cannot be blank" }
        require(value.length >= MIN_LENGTH) { "Password is too short" }
        require(value.length <= MAX_LENGTH) { "Password is too long" }
    }

    companion object {
        private const val MIN_LENGTH = 8
        private const val MAX_LENGTH = 128
    }
}

/**
 * Domain entity for login credentials
 * Combines email and password in a type-safe manner
 */
data class LoginCredentials(
    val email: Email,
    val password: Password
) {
    // Additional validation can be added here if needed
    fun toStringForLogging(): String = "LoginCredentials(email=${email.value}, password=***)"
}
