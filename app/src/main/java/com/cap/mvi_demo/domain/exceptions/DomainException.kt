package com.cap.mvi_demo.domain.exceptions

/**
 * Domain exceptions following Clean Architecture + MVI principles
 * Self-contained within app module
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
     * Data validation errors
     */
    data class ValidationError(
        val errors: List<String>,
        override val cause: Throwable? = null
    ) : DomainException(
        message = errors.joinToString(", "),
        cause = cause
    )

    /**
     * Resource not found errors
     */
    data class NotFoundError(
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
     * Business logic violation errors
     */
    data class BusinessLogicError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Server-side errors
     */
    data class ServerError(
        override val message: String,
        val code: Int? = null,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)

    /**
     * Unknown or unexpected errors
     */
    data class UnknownError(
        override val message: String,
        override val cause: Throwable? = null
    ) : DomainException(message, cause)
}

/**
 * Extension function to determine if an exception is retryable
 */
fun DomainException.isRetryable(): Boolean = when (this) {
    is DomainException.NetworkError -> true
    is DomainException.ServerError -> true
    is DomainException.UnknownError -> true
    is DomainException.AuthenticationError -> false
    is DomainException.ValidationError -> false
    is DomainException.NotFoundError -> false
    is DomainException.PermissionDeniedError -> false
    is DomainException.BusinessLogicError -> false
}
