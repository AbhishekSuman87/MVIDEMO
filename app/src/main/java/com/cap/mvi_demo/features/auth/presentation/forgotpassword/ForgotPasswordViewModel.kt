/**
 * Forgot Password ViewModel following MVI pattern with Clean Architecture
 * Manages forgot password state and user interactions
 */
package com.cap.mvi_demo.features.auth.presentation.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.features.auth.domain.usecases.SendPasswordResetEmailUseCase
import com.cap.mvi_demo.features.auth.domain.usecases.ValidateEmailUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

/**
 * Forgot Password ViewModel implementing MVI pattern
 */
@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val sendPasswordResetEmailUseCase: SendPasswordResetEmailUseCase,
    private val validateEmailUseCase: ValidateEmailUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val state: StateFlow<ForgotPasswordState> = _state.asStateFlow()

    private val _effects = Channel<ForgotPasswordEffect>(Channel.BUFFERED)
    val effects: Flow<ForgotPasswordEffect> = _effects.receiveAsFlow()

    private val _formState = MutableStateFlow(ForgotPasswordFormState())
    val formState: StateFlow<ForgotPasswordFormState> = _formState.asStateFlow()

    fun handleIntent(intent: ForgotPasswordIntent) {
        viewModelScope.launch {
            when (intent) {
                is ForgotPasswordIntent.UpdateEmail -> updateEmail(intent.email)
                is ForgotPasswordIntent.SendResetEmail -> sendResetEmail()
                is ForgotPasswordIntent.RetrySendEmail -> sendResetEmail()
                is ForgotPasswordIntent.ClearError -> clearError()
                is ForgotPasswordIntent.NavigateBack -> navigateBack()
            }
        }
    }

    private fun updateEmail(email: String) {
        _formState.value = _formState.value.copy(
            email = email,
            emailError = null
        )

        // Clear any previous errors when user starts typing
        if (_state.value is ForgotPasswordState.Error) {
            _state.value = ForgotPasswordState.Idle
        }
    }

    private suspend fun sendResetEmail() {
        val currentForm = _formState.value

        if (!currentForm.canSubmit()) return

        // Set loading state
        _state.value = ForgotPasswordState.Loading
        _formState.value = currentForm.copy(isLoading = true)

        // Validate email first
        validateEmailUseCase.execute(currentForm.email)
            .onSuccess { validationResult ->
                if (validationResult.isValid) {
                    sendPasswordResetEmailUseCase.execute(currentForm.email)
                        .onSuccess {
                            _state.value = ForgotPasswordState.Success
                            _formState.value = currentForm.copy(isLoading = false)
                            _effects.send(ForgotPasswordEffect.ShowMessage("Password reset email sent successfully"))
                        }
                        .onFailure { exception ->
                            handleError(exception, currentForm)
                        }
                } else {
                    // Handle validation errors
                    _formState.value = currentForm.copy(
                        isLoading = false,
                        emailError = validationResult.errors.firstOrNull()
                    )
                    _state.value = ForgotPasswordState.Idle
                }
            }
            .onFailure { exception ->
                handleError(exception, currentForm)
            }
    }

    private suspend fun handleError(exception: Throwable, currentForm: ForgotPasswordFormState) {
        val domainException = when (exception) {
            is DomainException -> exception
            else -> DomainException.UnknownError(
                exception.message ?: "Failed to send password reset email"
            )
        }

        _state.value = ForgotPasswordState.Error(
            exception = domainException,
            canRetry = when (domainException) {
                is DomainException.NetworkError -> true
                is DomainException.UnknownError -> true
                else -> false
            }
        )
        _formState.value = currentForm.copy(isLoading = false)
        _effects.send(ForgotPasswordEffect.ShowError(domainException.message ?: "An error occurred"))
    }

    private fun clearError() {
        if (_state.value is ForgotPasswordState.Error) {
            _state.value = ForgotPasswordState.Idle
        }
    }

    private suspend fun navigateBack() {
        _effects.send(ForgotPasswordEffect.NavigateBack)
    }
}
