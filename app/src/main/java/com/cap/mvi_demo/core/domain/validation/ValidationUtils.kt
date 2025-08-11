package com.cap.mvi_demo.core.domain.validation

import com.cap.mvi_demo.core.constants.AppConstants
import com.cap.mvi_demo.core.constants.ErrorMessages

/**
 * Validation utilities following Clean Architecture principles
 * Provides reusable validation functions across the application
 */
object ValidationUtils {

    /**
     * Validates email format
     */
    fun validateEmail(email: String?): ValidationResult {
        return ValidationBuilder()
            .validateNotEmpty(email, ErrorMessages.REQUIRED_FIELD_MESSAGE)
            .validate(
                !email.isNullOrEmpty() && email.matches(EMAIL_REGEX),
                ErrorMessages.INVALID_EMAIL_MESSAGE
            )
            .validateMaxLength(email, AppConstants.EMAIL_MAX_LENGTH, "Email is too long")
            .build()
    }

    /**
     * Validates password strength
     */
    fun validatePassword(password: String?): ValidationResult {
        return ValidationBuilder()
            .validateNotEmpty(password, ErrorMessages.REQUIRED_FIELD_MESSAGE)
            .validateMinLength(password, AppConstants.MIN_PASSWORD_LENGTH, ErrorMessages.PASSWORD_TOO_SHORT_MESSAGE)
            .validateMaxLength(password, AppConstants.MAX_PASSWORD_LENGTH, "Password is too long")
            .validate(
                !password.isNullOrEmpty() && password.matches(PASSWORD_REGEX),
                ErrorMessages.PASSWORD_TOO_WEAK_MESSAGE
            )
            .build()
    }

    /**
     * Validates username
     */
    fun validateUsername(username: String?): ValidationResult {
        return ValidationBuilder()
            .validateNotEmpty(username, ErrorMessages.REQUIRED_FIELD_MESSAGE)
            .validateMinLength(username, AppConstants.MIN_USERNAME_LENGTH, ErrorMessages.USERNAME_TOO_SHORT_MESSAGE)
            .validateMaxLength(username, AppConstants.MAX_USERNAME_LENGTH, "Username is too long")
            .validate(
                !username.isNullOrEmpty() && username.matches(USERNAME_REGEX),
                "Username can only contain letters, numbers, and underscores"
            )
            .build()
    }

    /**
     * Validates that passwords match
     */
    fun validatePasswordConfirmation(password: String?, confirmPassword: String?): ValidationResult {
        return ValidationBuilder()
            .validateNotEmpty(confirmPassword, ErrorMessages.REQUIRED_FIELD_MESSAGE)
            .validateEquals(password, confirmPassword, ErrorMessages.PASSWORDS_DO_NOT_MATCH_MESSAGE)
            .build()
    }

    /**
     * Validates phone number format
     */
    fun validatePhoneNumber(phoneNumber: String?): ValidationResult {
        return ValidationBuilder()
            .validate(
                phoneNumber.isNullOrEmpty() || phoneNumber.matches(PHONE_REGEX),
                ErrorMessages.INVALID_PHONE_MESSAGE
            )
            .build()
    }

    /**
     * Validates required field
     */
    fun validateRequired(value: String?, fieldName: String = "Field"): ValidationResult {
        return ValidationBuilder()
            .validateNotEmpty(value, "$fieldName is required")
            .build()
    }

    /**
     * Combines multiple validation results
     */
    fun combineValidationResults(vararg results: ValidationResult): ValidationResult {
        val allErrors = results.filterIsInstance<ValidationResult.Invalid>()
            .flatMap { it.errors }

        return if (allErrors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(allErrors)
        }
    }

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PASSWORD_REGEX = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$")
    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{3,50}$")
    private val PHONE_REGEX = Regex("^[+]?[1-9]\\d{1,14}$")
}
