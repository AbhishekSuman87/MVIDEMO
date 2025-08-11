/**
 * Login Screen implementation following MVI pattern with Clean Architecture
 * Uses reusable components to eliminate code duplication
 */
package com.cap.mvi_demo.features.auth.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.cap.mvi_demo.R
import com.cap.mvi_demo.core.common.Dimensions
import com.cap.mvi_demo.core.presentation.components.LoadingButton
import com.cap.mvi_demo.core.presentation.components.ValidatedTextField
import com.cap.mvi_demo.core.presentation.components.ErrorDisplay
import com.cap.mvi_demo.core.presentation.components.SectionHeader
import com.cap.mvi_demo.core.domain.exceptions.isRetryable
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.ui.theme.MVI_demoTheme

/**
 * Login screen root composable implementing MVI pattern
 * Responsibilities: State observation, intent delegation, effect handling
 */
@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    // Effect handling for one-time events
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateToHome -> onNavigateToHome()
                is LoginEffect.NavigateToForgotPassword -> onNavigateToForgotPassword()
                is LoginEffect.ShowMessage -> {
                    // Handle success messages (could use SnackbarHost)
                }
                is LoginEffect.ShowError -> {
                    // Error is already shown in UI state
                }
            }
        }
    }

    LoginContent(
        state = state,
        formState = formState,
        onIntent = viewModel::handleIntent,
        modifier = modifier
    )
}

/**
 * Stateless login content composable
 * Responsibilities: Pure UI rendering based on provided state
 */
@Composable
private fun LoginContent(
    state: LoginState,
    formState: LoginFormState,
    onIntent: (LoginIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.SCREEN_PADDING)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(Dimensions.LARGE_SPACING))

        // App Logo/Branding
        AppLogo()

        Spacer(modifier = Modifier.height(Dimensions.EXTRA_LARGE_SPACING))

        // Login Header
        SectionHeader(
            title = "Welcome Back",
            subtitle = "Sign in to your account",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(Dimensions.EXTRA_LARGE_SPACING))

        // Login Form
        LoginForm(
            formState = formState,
            onEmailChange = { email -> onIntent(LoginIntent.UpdateEmail(email)) },
            onPasswordChange = { password -> onIntent(LoginIntent.UpdatePassword(password)) },
            onTogglePasswordVisibility = { onIntent(LoginIntent.TogglePasswordVisibility) },
            onLogin = { onIntent(LoginIntent.Login) },
            onForgotPassword = { onIntent(LoginIntent.ForgotPassword) },
            onEmailNext = { focusManager.moveFocus(FocusDirection.Down) },
            onPasswordDone = {
                focusManager.clearFocus()
                if (formState.canSubmit()) {
                    onIntent(LoginIntent.Login)
                }
            }
        )

        Spacer(modifier = Modifier.height(Dimensions.LARGE_SPACING))

        // Error Display (only show for certain error types)
        when (state) {
            is LoginState.Error -> {
                ErrorDisplay(
                    error = state.exception,
                    onRetry = if (state.canRetry) {
                        { onIntent(LoginIntent.RetryLogin) }
                    } else null,
                    onDismiss = { onIntent(LoginIntent.ClearError) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> { /* No error to display */ }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

/**
 * Reusable app logo component
 */
@Composable
private fun AppLogo() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.SMALL_SPACING)
    ) {
        // Placeholder for app logo - replace with actual logo
        Card(
            modifier = Modifier.size(Dimensions.LOGO_SIZE),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "LOGO",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "MVI Demo App",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Reusable login form component
 */
@Composable
private fun LoginForm(
    formState: LoginFormState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLogin: () -> Unit,
    onForgotPassword: () -> Unit,
    onEmailNext: () -> Unit,
    onPasswordDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimensions.FORM_FIELD_SPACING)
    ) {
        // Email TextField using reusable component
        ValidatedTextField(
            value = formState.email,
            onValueChange = onEmailChange,
            label = "Email Address",
            errorMessage = formState.emailError,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            onImeAction = onEmailNext,
            leadingIcon = Icons.Default.Email,
            enabled = !formState.isLoading
        )

        // Password TextField using reusable component
        ValidatedTextField(
            value = formState.password,
            onValueChange = onPasswordChange,
            label = "Password",
            errorMessage = formState.passwordError,
            isPassword = true,
            isPasswordVisible = formState.isPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onImeAction = onPasswordDone,
            leadingIcon = Icons.Default.Lock,
            enabled = !formState.isLoading
        )

        Spacer(modifier = Modifier.height(Dimensions.SMALL_SPACING))

        // Forgot Password Link
        Text(
            text = "Forgot Password?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.End)
                .clickable { onForgotPassword() },
            textAlign = TextAlign.End
        )

        Spacer(modifier = Modifier.height(Dimensions.LARGE_SPACING))

        // Login Button using reusable component
        LoadingButton(
            text = "Sign In",
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth(),
            isLoading = formState.isLoading,
            isEnabled = formState.canSubmit(),
            loadingText = "Signing In..."
        )
    }
}

// ===== PREVIEW FUNCTIONS =====

@Preview(showBackground = true, name = "Login Screen - Idle")
@Composable
private fun LoginScreenIdlePreview() {
    MVI_demoTheme {
        LoginContent(
            state = LoginState.Idle,
            formState = LoginFormState(
                email = "",
                password = "",
                isPasswordVisible = false
            ),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Login Screen - With Data")
@Composable
private fun LoginScreenWithDataPreview() {
    MVI_demoTheme {
        LoginContent(
            state = LoginState.Idle,
            formState = LoginFormState(
                email = "john.doe@example.com",
                password = "password123",
                isPasswordVisible = false
            ),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Login Screen - Loading")
@Composable
private fun LoginScreenLoadingPreview() {
    MVI_demoTheme {
        LoginContent(
            state = LoginState.Loading,
            formState = LoginFormState(
                email = "john.doe@example.com",
                password = "password123",
                isLoading = true
            ),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Login Screen - Validation Error")
@Composable
private fun LoginScreenValidationErrorPreview() {
    MVI_demoTheme {
        LoginContent(
            state = LoginState.Error(
                exception = DomainException.ValidationError(
                    listOf("Email is required", "Password must be at least 6 characters")
                ),
                canRetry = false
            ),
            formState = LoginFormState(
                email = "",
                password = "123",
                emailError = "Email is required",
                passwordError = "Password must be at least 6 characters"
            ),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Login Screen - Network Error")
@Composable
private fun LoginScreenNetworkErrorPreview() {
    MVI_demoTheme {
        LoginContent(
            state = LoginState.Error(
                exception = DomainException.NetworkError("Network connection failed"),
                canRetry = true
            ),
            formState = LoginFormState(
                email = "john.doe@example.com",
                password = "password123"
            ),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "App Logo")
@Composable
private fun AppLogoPreview() {
    MVI_demoTheme {
        AppLogo()
    }
}

@Preview(showBackground = true, name = "Login Form")
@Composable
private fun LoginFormPreview() {
    MVI_demoTheme {
        LoginForm(
            formState = LoginFormState(
                email = "john.doe@example.com",
                password = "password123",
                isPasswordVisible = false
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onLogin = {},
            onForgotPassword = {},
            onEmailNext = {},
            onPasswordDone = {}
        )
    }
}
