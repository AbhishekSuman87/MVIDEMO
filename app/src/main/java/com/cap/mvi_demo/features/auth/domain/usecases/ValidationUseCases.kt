/**
 * Validation use cases for authentication inputs
 * Following Single Responsibility Principle - each validator has one purpose
 */
package com.cap.mvi_demo.features.auth.domain.usecases

import com.cap.mvi_demo.core.constants.AppConstants
import com.cap.mvi_demo.core.constants.ErrorMessages
import com.cap.mvi_demo.core.domain.validation.ValidationResult
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.core.domain.usecases.UseCase
import com.cap.mvi_demo.features.auth.domain.entities.LoginCredentials
import com.cap.mvi_demo.features.auth.domain.entities.Email
import com.cap.mvi_demo.features.auth.domain.entities.Password
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject



/**
 * Reusable validation builder following Builder Pattern
 * Provides fluent API for complex validation scenarios
 */
class ValidationBuilder {
    private val errors = mutableListOf<String>()

    fun validate(condition: Boolean, message: String): ValidationBuilder {
        if (!condition) errors.add(message)
        return this
    }

    fun validateNotEmpty(value: String?, message: String): ValidationBuilder {
        return validate(!value.isNullOrEmpty(), message)
    }

    fun validateEmail(email: String?, message: String): ValidationBuilder {
        return validate(
            !email.isNullOrEmpty() && email.matches(EMAIL_REGEX),
            message
        )
    }

    fun validatePasswordLength(password: String?, message: String): ValidationBuilder {
        return validate(
            !password.isNullOrEmpty() && password.length >= AppConstants.MIN_PASSWORD_LENGTH,
            message
        )
    }

    fun validateMaxLength(value: String?, maxLength: Int, fieldName: String): ValidationBuilder {
        return validate(
            (value?.length ?: 0) <= maxLength,
            "$fieldName cannot exceed $maxLength characters"
        )
    }

    fun build(): ValidationResult =
        if (errors.isEmpty()) ValidationResult.Valid
        else ValidationResult.Invalid(errors.toList())

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

/**
 * Use case for validating login credentials
 * Centralizes all login validation logic for reusability
 */
class ValidateLoginCredentialsUseCase @Inject constructor() : UseCase<ValidateLoginCredentialsUseCase.Params, ValidationResult> {

    override suspend fun execute(input: Params): Result<ValidationResult> {
        val result = ValidationBuilder()
            .validateNotEmpty(input.email, ErrorMessages.EMAIL_REQUIRED_MESSAGE)
            .validateEmail(input.email, ErrorMessages.INVALID_EMAIL_FORMAT_MESSAGE)
            .validateMaxLength(input.email, AppConstants.EMAIL_MAX_LENGTH, "Email")
            .validateNotEmpty(input.password, ErrorMessages.PASSWORD_REQUIRED_MESSAGE)
            .validatePasswordLength(input.password, ErrorMessages.PASSWORD_TOO_SHORT_MESSAGE)
            .validateMaxLength(input.password, AppConstants.MAX_PASSWORD_LENGTH, "Password")
            .build()

        return Result.success(result)
    }

    data class Params(
        val email: String,
        val password: String
    )
}

/**
 * Use case for creating validated login credentials
 * Follows domain-driven design by returning domain objects
 */
class CreateLoginCredentialsUseCase @Inject constructor() : UseCase<CreateLoginCredentialsUseCase.Params, LoginCredentials> {

    override suspend fun execute(input: Params): Result<LoginCredentials> {
        return try {
            val email = Email(input.email.trim())
            val password = Password(input.password)
            val credentials = LoginCredentials(email, password)
            Result.success(credentials)
        } catch (exception: IllegalArgumentException) {
            Result.failure(exception)
        }
    }

    data class Params(
        val email: String,
        val password: String
    )
}

/**
 * Enhanced email validation use case
 * Implements comprehensive email validation with business rules
 */
class ValidateEmailUseCase @Inject constructor() : UseCase<String, EmailValidationResult> {

    override suspend fun execute(input: String): Result<EmailValidationResult> {
        val errors = mutableListOf<String>()

        when {
            input.isBlank() -> errors.add("Email is required")
            !isValidEmailFormat(input) -> errors.add("Please enter a valid email address")
            input.length > MAX_EMAIL_LENGTH -> errors.add("Email is too long")
        }

        val result = if (errors.isEmpty()) {
            EmailValidationResult.Valid
        } else {
            EmailValidationResult.Invalid(errors)
        }

        return Result.success(result)
    }

    private fun isValidEmailFormat(email: String): Boolean {
        return EMAIL_PATTERN.matches(email)
    }

    companion object {
        private const val MAX_EMAIL_LENGTH = 254
        private val EMAIL_PATTERN = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

/**
 * Email validation result
 */
sealed interface EmailValidationResult {
    val isValid: Boolean
    val errors: List<String>

    object Valid : EmailValidationResult {
        override val isValid = true
        override val errors = emptyList<String>()
    }

    data class Invalid(override val errors: List<String>) : EmailValidationResult {
        override val isValid = false
    }
}

/**
 * Send password reset email use case
 * Handles sending password reset emails with proper error handling
 */
class SendPasswordResetEmailUseCase @Inject constructor() : UseCase<String, Unit> {

    override suspend fun execute(input: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Simulate network call for password reset
            delay(1000)
            Result.success(Unit)
        } catch (exception: Exception) {
            val domainException = when (exception) {
                else -> DomainException.UnknownError("Failed to send password reset email")
            }
            Result.failure(domainException)
        }
    }
}
