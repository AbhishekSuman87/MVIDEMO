package com.cap.mvi_demo.features.auth.domain.entities

/**
 * Access token value class following Clean Architecture principles
 * Provides type safety for access tokens
 */
@JvmInline
value class AccessToken(val value: String) {
    init {
        require(value.isNotBlank()) { "Access token cannot be blank" }
    }

    fun isExpired(currentTimeMillis: Long, expiresIn: Long): Boolean {
        return currentTimeMillis > expiresIn
    }

    companion object {
        fun empty(): AccessToken = AccessToken("")
    }
}

/**
 * Refresh token value class following Clean Architecture principles
 * Provides type safety for refresh tokens
 */
@JvmInline
value class RefreshToken(val value: String) {
    init {
        require(value.isNotBlank()) { "Refresh token cannot be blank" }
    }

    companion object {
        fun empty(): RefreshToken = RefreshToken("")
    }
}
