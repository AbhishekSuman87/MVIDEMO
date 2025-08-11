/**
 * Domain exceptions representing business errors
 * These are pure domain concepts with no framework dependencies
 */
package com.cap.mvi_demo.core.domain.exceptions

/**
 * Base domain exception for all business logic errors
 */
sealed class DomainException(message: String, cause: Throwable? = null) : Exception(message, cause) {

    /**
     * Network-related errors that can be retried
     */
    data class NetworkError(override val message: String) : DomainException(message)

    /**
     * Validation errors that require user input correction
     */
    data class ValidationError(val errors: List<String>) : DomainException(
        message = errors.joinToString("; ")
    )

    /**
     * Authentication errors for invalid credentials
     */
    data class AuthenticationError(override val message: String) : DomainException(message)

    /**
     * Resource not found errors
     */
    data class NotFoundError(override val message: String) : DomainException(message)

    /**
     * Server errors (5xx responses)
     */
    data class ServerError(override val message: String) : DomainException(message)

    /**
     * Unknown errors for unexpected scenarios
     */
    data class UnknownError(override val message: String) : DomainException(message)
}

/**
 * Business rule: Determine if an exception allows retry operations
 */
fun DomainException.isRetryable(): Boolean = when (this) {
    is DomainException.NetworkError -> true
    is DomainException.ServerError -> true
    is DomainException.UnknownError -> true
    is DomainException.ValidationError -> false
    is DomainException.AuthenticationError -> false
    is DomainException.NotFoundError -> false
}

/**
 * Validation result sealed interface for type-safe validation
 */
sealed interface ValidationResult {
    object Valid : ValidationResult
    data class Invalid(val errors: List<String>) : ValidationResult
}

/**
 * Custom exceptions for specific scenarios
 */
class ValidationException(val errors: List<String>) : Exception(errors.joinToString("; "))
class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause)
class NotFoundException(message: String) : Exception(message)
