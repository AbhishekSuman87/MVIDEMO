package com.cap.mvi_demo.core.domain.exceptions

/**
 * Domain-specific exceptions following Clean Architecture principles
 * Represents business logic errors that can occur across the application
 */
sealed class DomainException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    /**
     * Network-related errors
     */
    data class NetworkError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Authentication and authorization errors
     */
    data class AuthenticationError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Resource not found errors
     */
    data class NotFoundError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Server-side errors
     */
    data class ServerError(
        override val message: String,
        val statusCode: Int = 500,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Validation errors
     */
    data class ValidationError(
        val errors: List<String>,
        override val cause: Throwable? = null
    ) : DomainException(
        message = errors.joinToString("; "),
        cause = cause
    ) {
        constructor(error: String, cause: Throwable? = null) : this(listOf(error), cause)
    }

    /**
     * Business logic errors
     */
    data class BusinessLogicError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Permission denied errors
     */
    data class PermissionDeniedError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Unknown/unexpected errors
     */
    data class UnknownError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)
}

/**
 * Extension function to check if an exception is retryable
 */
fun DomainException.isRetryable(): Boolean = when (this) {
    is DomainException.NetworkError -> true
    is DomainException.ServerError -> statusCode >= 500
    is DomainException.UnknownError -> true
    is DomainException.AuthenticationError -> false
    is DomainException.NotFoundError -> false
    is DomainException.ValidationError -> false
    is DomainException.BusinessLogicError -> false
    is DomainException.PermissionDeniedError -> false
}

/**
 * Extension function to get user-friendly error messages
 */
fun DomainException.getUserMessage(): String = when (this) {
    is DomainException.NetworkError -> "Network connection failed. Please check your internet connection."
    is DomainException.AuthenticationError -> "Authentication failed. Please log in again."
    is DomainException.NotFoundError -> "The requested resource was not found."
    is DomainException.ServerError -> "Server error occurred. Please try again later."
    is DomainException.ValidationError -> "Please check your input and try again."
    is DomainException.BusinessLogicError -> message
    is DomainException.PermissionDeniedError -> "You don't have permission to perform this action."
    is DomainException.UnknownError -> "An unexpected error occurred. Please try again."
}

/**
 * Extension function to convert regular exceptions to domain exceptions
 */
fun Throwable.toDomainException(): DomainException = when (this) {
    is DomainException -> this
    is java.net.UnknownHostException -> DomainException.NetworkError("No internet connection")
    is java.net.SocketTimeoutException -> DomainException.NetworkError("Request timed out")
    is java.net.ConnectException -> DomainException.NetworkError("Unable to connect to server")
    is SecurityException -> DomainException.PermissionDeniedError(message ?: "Permission denied")
    else -> DomainException.UnknownError(message ?: "An unknown error occurred", this)
}
