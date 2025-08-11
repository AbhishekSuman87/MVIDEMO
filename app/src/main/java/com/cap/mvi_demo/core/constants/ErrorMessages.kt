package com.cap.mvi_demo.core.constants

/**
 * Centralized error messages for consistent user experience
 * Following Clean Architecture principles for maintainable error handling
 */
object ErrorMessages {
    // Network errors
    const val NETWORK_ERROR_MESSAGE = "Network connection failed. Please check your internet connection."
    const val TIMEOUT_ERROR_MESSAGE = "Request timed out. Please try again."
    const val CONNECTION_ERROR_MESSAGE = "Unable to connect to server. Please try again later."

    // Authentication errors
    const val INVALID_CREDENTIALS_MESSAGE = "Invalid email or password. Please try again."
    const val UNAUTHORIZED_MESSAGE = "You are not authorized to perform this action."
    const val SESSION_EXPIRED_MESSAGE = "Your session has expired. Please log in again."
    const val ACCOUNT_LOCKED_MESSAGE = "Your account has been temporarily locked. Please try again later."

    // Validation errors
    const val VALIDATION_ERROR_MESSAGE = "Please check your input and try again."
    const val REQUIRED_FIELD_MESSAGE = "This field is required."
    const val INVALID_EMAIL_MESSAGE = "Please enter a valid email address."
    const val EMAIL_REQUIRED_MESSAGE = "Email is required."
    const val INVALID_EMAIL_FORMAT_MESSAGE = "Please enter a valid email address."
    const val PASSWORD_REQUIRED_MESSAGE = "Password is required."
    const val PASSWORD_TOO_SHORT_MESSAGE = "Password must be at least 8 characters long."
    const val PASSWORD_TOO_WEAK_MESSAGE = "Password must contain at least one uppercase letter, one lowercase letter, and one number."
    const val PASSWORDS_DO_NOT_MATCH_MESSAGE = "Passwords do not match."
    const val USERNAME_TOO_SHORT_MESSAGE = "Username must be at least 3 characters long."
    const val INVALID_PHONE_MESSAGE = "Please enter a valid phone number."

    // General errors
    const val NOT_FOUND_MESSAGE = "The requested resource was not found."
    const val SERVER_ERROR_MESSAGE = "Server error occurred. Please try again later."
    const val UNKNOWN_ERROR_MESSAGE = "An unexpected error occurred. Please try again."
    const val PERMISSION_DENIED_MESSAGE = "Permission denied. You don't have access to this resource."

    // Feature-specific errors
    const val USER_NOT_FOUND_MESSAGE = "User not found."
    const val EMAIL_ALREADY_EXISTS_MESSAGE = "An account with this email already exists."
    const val USERNAME_ALREADY_EXISTS_MESSAGE = "This username is already taken."
    const val PROFILE_UPDATE_FAILED_MESSAGE = "Failed to update profile. Please try again."

    // File and data errors
    const val FILE_UPLOAD_FAILED_MESSAGE = "Failed to upload file. Please try again."
    const val INVALID_FILE_FORMAT_MESSAGE = "Invalid file format. Please select a valid file."
    const val FILE_TOO_LARGE_MESSAGE = "File is too large. Please select a smaller file."
    const val DATA_SYNC_FAILED_MESSAGE = "Failed to sync data. Please try again."

    // Offline/connectivity errors
    const val OFFLINE_MESSAGE = "You are currently offline. Please check your internet connection."
    const val CACHE_ERROR_MESSAGE = "Failed to load cached data."

    // Generic action errors
    const val OPERATION_FAILED_MESSAGE = "Operation failed. Please try again."
    const val SAVE_FAILED_MESSAGE = "Failed to save changes. Please try again."
    const val DELETE_FAILED_MESSAGE = "Failed to delete item. Please try again."
    const val LOAD_FAILED_MESSAGE = "Failed to load data. Please try again."
}
