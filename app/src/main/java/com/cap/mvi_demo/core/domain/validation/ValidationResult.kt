package com.cap.mvi_demo.core.domain.validation

/**
 * Validation result sealed interface following Clean Architecture principles
 * Represents the outcome of any validation operation
 */
sealed interface ValidationResult {
    /**
     * Indicates successful validation with no errors
     */
    object Valid : ValidationResult

    /**
     * Indicates validation failed with specific error messages
     * @param errors List of validation error messages
     */
    data class Invalid(val errors: List<String>) : ValidationResult {
        constructor(error: String) : this(listOf(error))
    }
}

/**
 * Builder class for constructing validation results
 * Provides a fluent API for validation logic
 */
class ValidationBuilder {
    private val errors = mutableListOf<String>()

    /**
     * Validates a condition and adds an error message if the condition is false
     */
    fun validate(condition: Boolean, message: String): ValidationBuilder {
        if (!condition) errors.add(message)
        return this
    }

    /**
     * Validates that a string is not null or empty
     */
    fun validateNotEmpty(value: String?, message: String): ValidationBuilder {
        return validate(!value.isNullOrEmpty(), message)
    }

    /**
     * Validates email format
     */
    fun validateEmail(email: String?, message: String): ValidationBuilder {
        return validate(
            !email.isNullOrEmpty() && email.matches(EMAIL_REGEX),
            message
        )
    }

    /**
     * Validates password strength
     */
    fun validatePassword(password: String?, message: String): ValidationBuilder {
        return validate(
            !password.isNullOrEmpty() &&
            password.length >= 8 &&
            password.matches(PASSWORD_REGEX),
            message
        )
    }

    /**
     * Validates minimum length
     */
    fun validateMinLength(value: String?, minLength: Int, message: String): ValidationBuilder {
        return validate(
            !value.isNullOrEmpty() && value.length >= minLength,
            message
        )
    }

    /**
     * Validates maximum length
     */
    fun validateMaxLength(value: String?, maxLength: Int, message: String): ValidationBuilder {
        return validate(
            value?.length ?: 0 <= maxLength,
            message
        )
    }

    /**
     * Validates that two values are equal
     */
    fun validateEquals(value1: String?, value2: String?, message: String): ValidationBuilder {
        return validate(value1 == value2, message)
    }

    /**
     * Builds the final validation result
     */
    fun build(): ValidationResult =
        if (errors.isEmpty()) ValidationResult.Valid
        else ValidationResult.Invalid(errors)

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val PASSWORD_REGEX = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$")
    }
}

/**
 * Extension function to check if validation result is valid
 */
fun ValidationResult.isValid(): Boolean = this is ValidationResult.Valid

/**
 * Extension function to get error messages from validation result
 */
fun ValidationResult.getErrors(): List<String> = when (this) {
    is ValidationResult.Valid -> emptyList()
    is ValidationResult.Invalid -> errors
}
