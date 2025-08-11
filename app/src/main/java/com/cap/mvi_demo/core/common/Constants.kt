/**
 * Application-wide constants following zero magic numbers principle
 * All numeric literals are defined with clear semantic meaning
 */
package com.cap.mvi_demo.core.common

import androidx.compose.ui.unit.dp

object AppConstants {
    // Network Configuration
    const val BASE_URL = "https://humanwisdom.info/"
    const val NETWORK_TIMEOUT_SECONDS = 30L
    const val MAX_RETRY_ATTEMPTS = 3
    const val RETRY_DELAY_MS = 1000L

    // Authentication
    const val ACCESS_TOKEN_KEY = "access_token"
    const val REFRESH_TOKEN_KEY = "refresh_token"
    const val USER_ID_KEY = "user_id"
    const val TOKEN_EXPIRY_BUFFER_MINUTES = 5L

    // API Endpoints
    const val LOGIN_ENDPOINT = "api/login_IOS"

    // Device Information
    const val DEVICE_TYPE = "Android"
    const val DEFAULT_PROG_ID = "MVI_DEMO_APP"
    const val DEFAULT_VCODE = "1.0"

    // Database
    const val DATABASE_NAME = "mvi_demo_database"
    const val DATABASE_VERSION = 1

    // Validation
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_EMAIL_LENGTH = 254
    const val MAX_PASSWORD_LENGTH = 128
}

object Dimensions {
    // Spacing
    val EXTRA_SMALL_SPACING = 4.dp
    val SMALL_SPACING = 8.dp
    val MEDIUM_SPACING = 16.dp
    val LARGE_SPACING = 24.dp
    val EXTRA_LARGE_SPACING = 32.dp

    // Padding
    val CONTENT_PADDING = 16.dp
    val CARD_PADDING = 12.dp
    val SCREEN_PADDING = 16.dp
    val BUTTON_PADDING = 16.dp

    // Sizes
    val BUTTON_HEIGHT = 48.dp
    val TEXT_FIELD_HEIGHT = 56.dp
    val ICON_SIZE_SMALL = 16.dp
    val ICON_SIZE_MEDIUM = 24.dp
    val ICON_SIZE_LARGE = 32.dp
    val PROGRESS_INDICATOR_SIZE = 20.dp
    val LOADING_INDICATOR_SIZE = 48.dp
    val EMPTY_STATE_ICON_SIZE = 72.dp
    val LOGO_SIZE = 120.dp

    // Spacing between elements
    val BUTTON_SPACING = 8.dp
    val LIST_ITEM_SPACING = 4.dp
    val FORM_FIELD_SPACING = 16.dp

    // Stroke and border widths
    val PROGRESS_STROKE_WIDTH = 2.dp
    val BORDER_WIDTH = 1.dp
    val DIVIDER_WIDTH = 0.5.dp

    // Corner radius
    val BUTTON_CORNER_RADIUS = 8.dp
    val CARD_CORNER_RADIUS = 12.dp
    val TEXT_FIELD_CORNER_RADIUS = 8.dp
}

object ErrorMessages {
    const val NETWORK_ERROR_MESSAGE = "Network connection failed. Please check your internet connection."
    const val INVALID_CREDENTIALS_MESSAGE = "Invalid email or password. Please try again."
    const val VALIDATION_ERROR_MESSAGE = "Please check your input and try again."
    const val UNKNOWN_ERROR_MESSAGE = "An unknown error occurred. Please try again."
    const val EMAIL_REQUIRED_MESSAGE = "Email is required"
    const val PASSWORD_REQUIRED_MESSAGE = "Password is required"
    const val INVALID_EMAIL_FORMAT_MESSAGE = "Please enter a valid email address"
    const val PASSWORD_TOO_SHORT_MESSAGE = "Password must be at least ${AppConstants.MIN_PASSWORD_LENGTH} characters"
}
