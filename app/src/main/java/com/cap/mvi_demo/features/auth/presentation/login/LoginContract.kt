/**
 * MVI state, intent, and effect definitions for login feature
 * Following Clean Architecture presentation layer patterns
 */
package com.cap.mvi_demo.features.auth.presentation.login

import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.features.auth.domain.entities.User

/**
 * Login screen state following MVI pattern
 * Represents all possible UI states
 */
sealed interface LoginState {
    object Idle : LoginState
    object Loading : LoginState
    data class Success(val user: User) : LoginState
    data class Error(
        val exception: DomainException,
        val canRetry: Boolean = true
    ) : LoginState
}

/**
 * Login user intents representing all possible user actions
 * Following Single Responsibility Principle
 */
sealed interface LoginIntent {
    data class UpdateEmail(val email: String) : LoginIntent
    data class UpdatePassword(val password: String) : LoginIntent
    object TogglePasswordVisibility : LoginIntent
    object Login : LoginIntent
    object ForgotPassword : LoginIntent
    object RetryLogin : LoginIntent
    object ClearError : LoginIntent
}

/**
 * Login side effects for one-time events
 * Navigation and UI feedback that don't affect state
 */
sealed interface LoginEffect {
    object NavigateToHome : LoginEffect
    object NavigateToForgotPassword : LoginEffect
    data class ShowMessage(val message: String) : LoginEffect
    data class ShowError(val message: String?) : LoginEffect
}

/**
 * UI state for form inputs
 * Separate from business state for better separation of concerns
 */
data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
) {
    /**
     * Business rule: Form is valid when both fields have content
     */
    fun isValid(): Boolean = email.isNotBlank() && password.isNotBlank()

    /**
     * Business rule: Enable login button when form is valid and not loading
     */
    fun canSubmit(): Boolean = isValid() && !isLoading
}
