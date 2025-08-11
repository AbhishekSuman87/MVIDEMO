package com.cap.mvi_demo.common.validation

/**
 * Validation result sealed interface for type-safe validation handling
 * Following Clean Architecture principles for domain-level validation
 */
sealed interface ValidationResult {
    /**
     * Represents a successful validation with no errors
     */
    object Valid : ValidationResult

    /**
     * Represents a failed validation with error messages
     */
    data class Invalid(val errors: List<String>) : ValidationResult {
        constructor(error: String) : this(listOf(error))
    }
}

/**
 * Extension function for ValidationResult to check if valid
 */
val ValidationResult.isValid: Boolean
    get() = this is ValidationResult.Valid

/**
 * Extension function to get error messages
 */
val ValidationResult.errorMessages: List<String>
    get() = when (this) {
        is ValidationResult.Valid -> emptyList()
        is ValidationResult.Invalid -> this.errors
    }

/**
 * Extension function to get first error message or null
 */
val ValidationResult.firstErrorOrNull: String?
    get() = when (this) {
        is ValidationResult.Valid -> null
        is ValidationResult.Invalid -> this.errors.firstOrNull()
    }
