/**
 * Authentication navigation ViewModel handling app-wide auth state
 * Uses modern reactive patterns for seamless navigation flow
 */
package com.cap.mvi_demo.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cap.mvi_demo.features.auth.domain.usecases.IsUserAuthenticatedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Authentication state for navigation
 */
sealed interface AuthState {
    object Loading : AuthState
    object Authenticated : AuthState
    object Unauthenticated : AuthState
}

/**
 * ViewModel managing authentication state for navigation
 */
@HiltViewModel
class AuthNavigationViewModel @Inject constructor(
    private val isUserAuthenticatedUseCase: IsUserAuthenticatedUseCase
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthenticationStatus()
    }

    private fun checkAuthenticationStatus() {
        viewModelScope.launch {
            isUserAuthenticatedUseCase.execute()
                .onSuccess { isAuthenticated ->
                    _authState.value = if (isAuthenticated) {
                        AuthState.Authenticated
                    } else {
                        AuthState.Unauthenticated
                    }
                }
                .onFailure {
                    _authState.value = AuthState.Unauthenticated
                }
        }
    }

    /**
     * Force refresh authentication status
     */
    fun refreshAuthState() {
        checkAuthenticationStatus()
    }
}
