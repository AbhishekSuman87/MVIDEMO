package com.cap.mvi_demo.features.auth.presentation.login

import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.features.auth.domain.entities.User

/**
 * Login state following MVI pattern
 * Represents all possible states of the login screen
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
 * Login intents following MVI pattern
 * Represents all user actions on the login screen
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
 * Login effects following MVI pattern
 * Represents one-time events that should trigger side effects
 */
sealed interface LoginEffect {
    object NavigateToHome : LoginEffect
    object NavigateToForgotPassword : LoginEffect
    data class ShowMessage(val message: String) : LoginEffect
    data class ShowError(val message: String) : LoginEffect
}

/**
 * Login form state
 * Represents the current state of form fields and validation
 */
data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false
) {
    fun canSubmit(): Boolean = email.isNotBlank() &&
                              password.isNotBlank() &&
                              emailError == null &&
                              passwordError == null &&
                              !isLoading
}
