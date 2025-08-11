/**
 * Reusable UI components following DRY principles and Material Design
 * These components eliminate code duplication across the application
 */
package com.cap.mvi_demo.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cap.mvi_demo.core.common.Dimensions
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.ui.theme.MVI_demoTheme

/**
 * Generic loading button that can be reused across the app
 * Handles loading state, disabled state, and custom styling
 */
@Composable
fun LoadingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    isEnabled: Boolean = true,
    loadingText: String = "Loading...",
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(Dimensions.BUTTON_HEIGHT),
        enabled = isEnabled && !isLoading,
        colors = colors,
        contentPadding = contentPadding,
        shape = RoundedCornerShape(Dimensions.BUTTON_CORNER_RADIUS)
    ) {
        if (isLoading) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimensions.SMALL_SPACING),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Dimensions.PROGRESS_INDICATOR_SIZE),
                    strokeWidth = Dimensions.PROGRESS_STROKE_WIDTH,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(text = loadingText)
            }
        } else {
            Text(text = text)
        }
    }
}

/**
 * Generic error display component with retry functionality
 */
@Composable
fun ErrorDisplay(
    error: DomainException,
    onRetry: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimensions.CARD_PADDING),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(Dimensions.CARD_CORNER_RADIUS)
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.CONTENT_PADDING),
            verticalArrangement = Arrangement.spacedBy(Dimensions.MEDIUM_SPACING)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensions.SMALL_SPACING)
            ) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = "Error",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            error.message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimensions.BUTTON_SPACING)
            ) {
                onRetry?.let { retry ->
                    OutlinedButton(
                        onClick = retry,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        border = BorderStroke(
                            width = Dimensions.BORDER_WIDTH,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Text("Retry")
                    }
                }

                onDismiss?.let { dismiss ->
                    TextButton(
                        onClick = dismiss,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Text("Dismiss")
                    }
                }
            }
        }
    }
}

/**
 * Generic text field with validation support
 * Reusable across all forms in the application
 */
@Composable
fun ValidatedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimensions.EXTRA_SMALL_SPACING)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimensions.TEXT_FIELD_HEIGHT),
            isError = errorMessage != null,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onAny = { onImeAction?.invoke() }
            ),
            visualTransformation = when {
                isPassword && !isPasswordVisible -> PasswordVisualTransformation()
                else -> VisualTransformation.None
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(Dimensions.ICON_SIZE_MEDIUM)
                    )
                }
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(
                        onClick = { onTogglePasswordVisibility?.invoke() }
                    ) {
                        Icon(
                            imageVector = if (isPasswordVisible)
                                Icons.Default.VisibilityOff
                            else
                                Icons.Default.Visibility,
                            contentDescription = if (isPasswordVisible)
                                "Hide password"
                            else
                                "Show password"
                        )
                    }
                }
            } else null,
            shape = RoundedCornerShape(Dimensions.TEXT_FIELD_CORNER_RADIUS),
            singleLine = true
        )

        // Error message display
        errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = Dimensions.MEDIUM_SPACING)
            )
        }
    }
}

/**
 * Default loading content component
 */
@Composable
fun DefaultLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(Dimensions.LOADING_INDICATOR_SIZE),
            strokeWidth = Dimensions.PROGRESS_STROKE_WIDTH
        )
    }
}

/**
 * Generic section header component
 */
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimensions.EXTRA_SMALL_SPACING)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        subtitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ===== PREVIEW FUNCTIONS =====

@Preview(showBackground = true, name = "Loading Button - Normal")
@Composable
private fun LoadingButtonNormalPreview() {
    MVI_demoTheme {
        LoadingButton(
            text = "Sign In",
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "Loading Button - Loading")
@Composable
private fun LoadingButtonLoadingPreview() {
    MVI_demoTheme {
        LoadingButton(
            text = "Sign In",
            onClick = {},
            isLoading = true,
            loadingText = "Signing In...",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "Loading Button - Disabled")
@Composable
private fun LoadingButtonDisabledPreview() {
    MVI_demoTheme {
        LoadingButton(
            text = "Sign In",
            onClick = {},
            isEnabled = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, name = "Error Display")
@Composable
private fun ErrorDisplayPreview() {
    MVI_demoTheme {
        ErrorDisplay(
            error = DomainException.NetworkError("Network connection failed. Please check your internet connection."),
            onRetry = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Error Display - No Retry")
@Composable
private fun ErrorDisplayNoRetryPreview() {
    MVI_demoTheme {
        ErrorDisplay(
            error = DomainException.ValidationError(listOf("Email is required", "Password is too short")),
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, name = "Validated TextField - Email")
@Composable
private fun ValidatedTextFieldEmailPreview() {
    MVI_demoTheme {
        ValidatedTextField(
            value = "john.doe@example.com",
            onValueChange = {},
            label = "Email Address",
            keyboardType = KeyboardType.Email,
            leadingIcon = Icons.Default.Email
        )
    }
}

@Preview(showBackground = true, name = "Validated TextField - Password")
@Composable
private fun ValidatedTextFieldPasswordPreview() {
    MVI_demoTheme {
        ValidatedTextField(
            value = "password123",
            onValueChange = {},
            label = "Password",
            isPassword = true,
            isPasswordVisible = false,
            onTogglePasswordVisibility = {},
            leadingIcon = Icons.Default.Lock
        )
    }
}

@Preview(showBackground = true, name = "Validated TextField - Error")
@Composable
private fun ValidatedTextFieldErrorPreview() {
    MVI_demoTheme {
        ValidatedTextField(
            value = "",
            onValueChange = {},
            label = "Email Address",
            errorMessage = "Email is required",
            keyboardType = KeyboardType.Email,
            leadingIcon = Icons.Default.Email
        )
    }
}

@Preview(showBackground = true, name = "Section Header")
@Composable
private fun SectionHeaderPreview() {
    MVI_demoTheme {
        SectionHeader(
            title = "Welcome Back",
            subtitle = "Sign in to your account"
        )
    }
}

@Preview(showBackground = true, name = "Section Header - Title Only")
@Composable
private fun SectionHeaderTitleOnlyPreview() {
    MVI_demoTheme {
        SectionHeader(
            title = "Settings"
        )
    }
}

@Preview(showBackground = true, name = "Default Loading Content")
@Composable
private fun DefaultLoadingContentPreview() {
    MVI_demoTheme {
        DefaultLoadingContent()
    }
}
