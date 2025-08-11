package com.cap.mvi_demo.common

/**
 * Centralized error messages following Clean Architecture principles
 * Single source of truth for all error messages displayed to the user
 */
object ErrorMessages {
    // Network Errors
    const val NETWORK_ERROR = "Network connection failed. Please check your internet connection."
    const val TIMEOUT_ERROR = "Request timed out. Please try again."
    const val SERVER_ERROR = "A server error occurred. Please try again later."

    // Authentication Errors
    const val INVALID_CREDENTIALS = "Invalid email or password. Please try again."
    const val UNAUTHORIZED = "You are not authorized to access this resource."
    const val SESSION_EXPIRED = "Your session has expired. Please login again."

    // Validation Errors
    const val REQUIRED_FIELD = "This field is required"
    const val INVALID_EMAIL = "Please enter a valid email address"
    const val INVALID_PASSWORD = "Password must be at least 8 characters and include uppercase, lowercase, and numbers"
    const val PASSWORD_MISMATCH = "Passwords do not match"
    const val USERNAME_TOO_SHORT = "Username must be at least 3 characters"
    const val USERNAME_TOO_LONG = "Username cannot exceed 50 characters"
    const val INVALID_USERNAME = "Username can only contain letters, numbers, and underscores"

    // Resource Errors
    const val NOT_FOUND = "The requested resource was not found"
    const val ALREADY_EXISTS = "This resource already exists"

    // Generic Errors
    const val UNKNOWN_ERROR = "An unknown error occurred. Please try again."
    const val OPERATION_FAILED = "Operation failed. Please try again."
    const val PERMISSION_DENIED = "You don't have permission to perform this action."
}
