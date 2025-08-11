/**
 * Updated Login ViewModel with modern Flow-based architecture
 * Uses latest DataStore, enhanced error handling, and reactive streams
 */
package com.cap.mvi_demo.features.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.core.domain.validation.ValidationResult
import com.cap.mvi_demo.core.domain.exceptions.isRetryable
import com.cap.mvi_demo.features.auth.domain.usecases.LoginUserUseCase
import com.cap.mvi_demo.features.auth.domain.usecases.LoginResult
import com.cap.mvi_demo.features.auth.domain.usecases.ValidateLoginCredentialsUseCase
import com.cap.mvi_demo.features.auth.domain.usecases.CreateLoginCredentialsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

/**
 * Base MVI ViewModel following Open/Closed Principle
 * Enhanced with latest coroutines and flow patterns
 */
abstract class BaseMviViewModel<S : Any, I : Any, E : Any> : ViewModel() {
    protected abstract val _state: MutableStateFlow<S>
    val state: StateFlow<S> get() = _state.asStateFlow()

    protected abstract val _effects: Channel<E>
    val effects: Flow<E> get() = _effects.receiveAsFlow()

    abstract fun handleIntent(intent: I)
}

/**
 * Enhanced Login ViewModel with modern reactive architecture
 * Uses Flow-based use cases and improved error handling
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase,
    private val validateCredentialsUseCase: ValidateLoginCredentialsUseCase,
    private val createCredentialsUseCase: CreateLoginCredentialsUseCase
) : BaseMviViewModel<LoginState, LoginIntent, LoginEffect>() {

    override val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    override val _effects = Channel<LoginEffect>(Channel.BUFFERED)

    // Enhanced form state with better validation
    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()

    override fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UpdateEmail -> updateEmail(intent.email)
            is LoginIntent.UpdatePassword -> updatePassword(intent.password)
            is LoginIntent.TogglePasswordVisibility -> togglePasswordVisibility()
            is LoginIntent.Login -> performLogin()
            is LoginIntent.ForgotPassword -> handleForgotPassword()
            is LoginIntent.RetryLogin -> performLogin()
            is LoginIntent.ClearError -> clearError()
        }
    }

    private fun updateEmail(email: String) {
        _formState.value = _formState.value.copy(
            email = email,
            emailError = null
        )
    }

    private fun updatePassword(password: String) {
        _formState.value = _formState.value.copy(
            password = password,
            passwordError = null
        )
    }

    private fun togglePasswordVisibility() {
        _formState.value = _formState.value.copy(
            isPasswordVisible = !_formState.value.isPasswordVisible
        )
    }

    /**
     * Enhanced login flow with reactive streams
     * Uses Flow-based use case for better control and cancellation
     */
    private fun performLogin() {
        viewModelScope.launch {
            val currentForm = _formState.value

            // Update UI to loading state
            _state.value = LoginState.Loading
            _formState.value = currentForm.copy(isLoading = true)

            // Validate credentials first
            validateCredentialsUseCase.execute(
                ValidateLoginCredentialsUseCase.Params(
                    email = currentForm.email,
                    password = currentForm.password
                )
            ).onSuccess { validationResult ->
                when (validationResult) {
                    is ValidationResult.Valid -> {
                        // Create domain credentials
                        createCredentialsUseCase.execute(
                            CreateLoginCredentialsUseCase.Params(
                                email = currentForm.email,
                                password = currentForm.password
                            )
                        ).onSuccess { credentials ->
                            // Execute login with Flow-based result handling
                            loginUserUseCase.execute(LoginUserUseCase.Params(credentials))
                                .onSuccess { loginFlow ->
                                    loginFlow.collect { result ->
                                        handleLoginResult(result)
                                    }
                                }
                                .onFailure { exception ->
                                    handleLoginError(exception)
                                }
                        }.onFailure { exception ->
                            handleLoginError(exception)
                        }
                    }
                    is ValidationResult.Invalid -> {
                        handleValidationError(validationResult.errors)
                    }
                }
            }.onFailure { exception ->
                handleLoginError(exception)
            }
        }
    }

    /**
     * Enhanced result handling with better UX
     */
    private suspend fun handleLoginResult(result: LoginResult) {
        when (result) {
            is LoginResult.Loading -> {
                _state.value = LoginState.Loading
                _formState.value = _formState.value.copy(isLoading = true)
            }
            is LoginResult.Success -> {
                _state.value = LoginState.Success(result.user)
                _formState.value = _formState.value.copy(isLoading = false)
                _effects.send(LoginEffect.NavigateToHome)
                _effects.send(LoginEffect.ShowMessage("Welcome back, ${result.user.getDisplayName()}!"))
            }
            is LoginResult.Error -> {
                handleLoginError(result.exception)
            }
        }
    }

    private suspend fun handleLoginError(exception: Throwable) {
        val domainException = when (exception) {
            is DomainException -> exception
            else -> DomainException.UnknownError(exception.message ?: "An unknown error occurred")
        }

        _state.value = LoginState.Error(domainException)
        _formState.value = _formState.value.copy(isLoading = false)

        if (domainException.isRetryable()) {
            _effects.send(LoginEffect.ShowError("${domainException.message ?: "Unknown error"} - Tap to retry"))
        } else {
            _effects.send(LoginEffect.ShowError(domainException.message ?: "Unknown error"))
        }
    }

    private fun handleValidationError(errors: List<String>) {
        _state.value = LoginState.Error(
            DomainException.ValidationError(errors),
            canRetry = false
        )
        _formState.value = _formState.value.copy(isLoading = false)

        // Set specific field errors
        errors.forEach { error ->
            when {
                error.contains("email", ignoreCase = true) -> {
                    _formState.value = _formState.value.copy(emailError = error)
                }
                error.contains("password", ignoreCase = true) -> {
                    _formState.value = _formState.value.copy(passwordError = error)
                }
            }
        }
    }

    private fun handleForgotPassword() {
        viewModelScope.launch {
            _effects.send(LoginEffect.NavigateToForgotPassword)
        }
    }

    private fun clearError() {
        _state.value = LoginState.Idle
        _formState.value = _formState.value.copy(
            emailError = null,
            passwordError = null
        )
    }
}
