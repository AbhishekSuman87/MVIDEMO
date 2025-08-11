/**
 * MVI state, intent, and effect definitions for forgot password feature
 * Following Clean Architecture presentation layer patterns
 */
package com.cap.mvi_demo.features.auth.presentation.forgotpassword

import com.cap.mvi_demo.core.domain.exceptions.DomainException

/**
 * Forgot Password screen state following MVI pattern
 * Represents all possible UI states
 */
sealed interface ForgotPasswordState {
    object Idle : ForgotPasswordState
    object Loading : ForgotPasswordState
    object Success : ForgotPasswordState
    data class Error(
        val exception: DomainException,
        val canRetry: Boolean = true
    ) : ForgotPasswordState
}

/**
 * Forgot Password user intents representing all possible user actions
 * Following Single Responsibility Principle
 */
sealed interface ForgotPasswordIntent {
    data class UpdateEmail(val email: String) : ForgotPasswordIntent
    object SendResetEmail : ForgotPasswordIntent
    object RetrySendEmail : ForgotPasswordIntent
    object ClearError : ForgotPasswordIntent
    object NavigateBack : ForgotPasswordIntent
}

/**
 * Forgot Password effects for one-time events and side effects
 * Navigation, messages, and external interactions
 */
sealed interface ForgotPasswordEffect {
    object NavigateBack : ForgotPasswordEffect
    data class ShowMessage(val message: String) : ForgotPasswordEffect
    data class ShowError(val message: String) : ForgotPasswordEffect
}

/**
 * UI state for form inputs
 * Separate from business state for better separation of concerns
 */
data class ForgotPasswordFormState(
    val email: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false
) {
    /**
     * Business rule: Check if form is valid for submission
     */
    fun isValid(): Boolean = email.isNotBlank() && emailError == null

    /**
     * Business rule: Check if form can be submitted
     */
    fun canSubmit(): Boolean = isValid() && !isLoading
}
