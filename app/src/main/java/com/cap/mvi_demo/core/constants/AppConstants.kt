package com.cap.mvi_demo.core.constants

/**
 * Application-wide constants following Clean Architecture principles
 * Single source of truth for all constant values
 */
object AppConstants {
    // Database configuration
    const val DATABASE_NAME = "mvi_demo_database"
    const val DATABASE_VERSION = 1

    // Network configuration
    const val BASE_URL = "https://api.example.com/"
    const val NETWORK_TIMEOUT_SECONDS = 30L
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L

    // API Endpoints
    const val LOGIN_ENDPOINT = "api/auth/login"
    const val REGISTER_ENDPOINT = "api/auth/register"
    const val REFRESH_TOKEN_ENDPOINT = "api/auth/refresh"
    const val LOGOUT_ENDPOINT = "api/auth/logout"

    // DataStore preferences
    const val PREFERENCES_NAME = "mvi_demo_preferences"
    const val TOKEN_KEY = "auth_token"
    const val ACCESS_TOKEN_KEY = "access_token"
    const val REFRESH_TOKEN_KEY = "refresh_token"
    const val USER_ID_KEY = "user_id"

    // Validation constants
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PASSWORD_LENGTH = 128
    const val MIN_USERNAME_LENGTH = 3
    const val MAX_USERNAME_LENGTH = 50
    const val EMAIL_MAX_LENGTH = 254

    // UI constants
    const val SPLASH_DELAY_MS = 2000L
    const val ANIMATION_DURATION_MS = 300L
    const val DEBOUNCE_DELAY_MS = 500L

    // Cache constants
    const val CACHE_EXPIRY_HOURS = 24L
    const val MAX_CACHE_SIZE_MB = 50L

    // Legacy endpoint constants for backward compatibility
    const val LEGACY_LOGIN_ENDPOINT = LOGIN_ENDPOINT
    const val LEGACY_REGISTER_ENDPOINT = REGISTER_ENDPOINT
    const val LEGACY_REFRESH_TOKEN_ENDPOINT = REFRESH_TOKEN_ENDPOINT

    // Error codes
    object ErrorCodes {
        const val NETWORK_ERROR = 1001
        const val AUTHENTICATION_ERROR = 1002
        const val VALIDATION_ERROR = 1003
        const val NOT_FOUND_ERROR = 1004
        const val SERVER_ERROR = 1005
        const val UNKNOWN_ERROR = 1999
    }
}
