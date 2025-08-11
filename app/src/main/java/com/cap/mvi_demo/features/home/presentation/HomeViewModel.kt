/**
 * Home ViewModel following MVI pattern with Clean Architecture
 * Manages home screen state and user interactions
 */
package com.cap.mvi_demo.features.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cap.mvi_demo.core.domain.exceptions.DomainException
import com.cap.mvi_demo.features.auth.domain.usecases.LogoutUserUseCase
import com.cap.mvi_demo.features.auth.domain.usecases.GetCurrentUserUseCase
import com.cap.mvi_demo.features.auth.domain.entities.User
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

/**
 * Home screen state following MVI pattern
 */
sealed interface HomeState {
    object Loading : HomeState
    data class Content(val user: User) : HomeState
    data class Error(val exception: DomainException) : HomeState
}

/**
 * Home user intents representing all possible user actions
 */
sealed interface HomeIntent {
    object LoadUserData : HomeIntent
    object Logout : HomeIntent
    object RefreshData : HomeIntent
    object ClearError : HomeIntent
}

/**
 * Home effects for side effects like navigation
 */
sealed interface HomeEffect {
    object NavigateToLogin : HomeEffect
    data class ShowMessage(val message: String) : HomeEffect
    data class ShowError(val message: String) : HomeEffect
}

/**
 * Home ViewModel implementing MVI pattern
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUserUseCase: LogoutUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = _effects.receiveAsFlow()

    init {
        handleIntent(HomeIntent.LoadUserData)
    }

    fun handleIntent(intent: HomeIntent) {
        viewModelScope.launch {
            when (intent) {
                is HomeIntent.LoadUserData -> loadUserData()
                is HomeIntent.Logout -> performLogout()
                is HomeIntent.RefreshData -> refreshData()
                is HomeIntent.ClearError -> clearError()
            }
        }
    }

    private suspend fun loadUserData() {
        _state.value = HomeState.Loading

        getCurrentUserUseCase.execute()
            .onSuccess { user ->
                if (user != null) {
                    _state.value = HomeState.Content(user)
                } else {
                    _state.value = HomeState.Error(
                        DomainException.AuthenticationError("User not found")
                    )
                    _effects.send(HomeEffect.NavigateToLogin)
                }
            }
            .onFailure { exception ->
                val domainException = when (exception) {
                    is DomainException -> exception
                    else -> DomainException.UnknownError(
                        exception.message ?: "Failed to load user data"
                    )
                }
                _state.value = HomeState.Error(domainException)
                _effects.send(HomeEffect.ShowError(domainException.message ?: "An error occurred"))
            }
    }

    private suspend fun performLogout() {
        logoutUserUseCase.execute()
            .onSuccess {
                _effects.send(HomeEffect.ShowMessage("Logged out successfully"))
                _effects.send(HomeEffect.NavigateToLogin)
            }
            .onFailure { exception ->
                _effects.send(HomeEffect.ShowError(
                    exception.message ?: "Failed to logout"
                ))
            }
    }

    private suspend fun refreshData() {
        loadUserData()
    }

    private fun clearError() {
        if (_state.value is HomeState.Error) {
            _state.value = HomeState.Loading
            viewModelScope.launch {
                loadUserData()
            }
        }
    }
}
