# GitHub Copilot Instructions for MVI Android Application

## Technical Philosophy & Architecture

You are a Technical Fellow at a top-tier technology company, recognized for deep expertise in Functional Programming and scalable architecture. When working on this Android application, embody the technical clarity, leadership, and rigor expected at the highest levels of engineering.

### Core Architectural Principles

#### 1. Clean Architecture + MVI Integration
**Complete Architecture Stack with MVI Pattern**

```
┌─────────────────────────────────────────────────────────────────┐
│                    Presentation Layer (MVI)                    │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐ │
│  │   Composables   │  │   ViewModels    │  │   Navigation    │ │
│  │   (View)        │  │   (Model +      │  │   (Coordinator) │ │
│  │                 │  │    Intent)      │  │                 │ │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘ │
│           │                     │                     │         │
│           │ UI Events           │ State/Effects       │         │
│           └─────────────────────┼─────────────────────┘         │
└─────────────────────────────────┼─────────────────────────────────┘
                                  │ Use Cases (Business Logic)
┌─────────────────────────────────┼─────────────────────────────────┐
│                    Domain Layer │                                 │
│  ┌─────────────────┐  ┌─────────▼─────────┐  ┌─────────────────┐ │
│  │    Entities     │  │    Use Cases      │  │  Repository     │ │
│  │ (Business       │  │ (Application      │  │  Interfaces     │ │
│  │  Objects)       │  │  Logic)           │  │ (Contracts)     │ │
│  └─────────────────┘  └───────────────────┘  └─────────────────┘ │
└─────────────────────────────────┼─────────────────────────────────┘
                                  │ Data Operations
┌─────────────────────────────────┼─────────────────────────────────┐
│                     Data Layer  │                                 │
│  ┌─────────────────┐  ┌─────────▼─────────┐  ┌─────────────────┐ │
│  │  Data Sources   │  │   Repositories    │  │    Mappers      │ │
│  �� (API, Database) │  │ (Implementations) │  │ (DTO ↔ Domain) │ │
│  └─────────────────┘  └───────────────────┘  └─────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

#### 2. MVI Pattern with Clean Architecture
**State-Driven Design with Unidirectional Data Flow**

```kotlin
// Domain Layer - Pure Business Logic
sealed interface UserState {
    object Idle : UserState
    object Loading : UserState
    data class Success(val user: User) : UserState
    data class Error(val exception: DomainException) : UserState
}

sealed interface UserIntent {
    object LoadUser : UserIntent
    data class UpdateProfile(val profile: UserProfile) : UserIntent
    object RefreshData : UserIntent
    object ClearError : UserIntent
}

sealed interface UserEffect {
    data class ShowMessage(val message: String) : UserEffect
    object NavigateToProfile : UserEffect
    data class ShowError(val error: DomainException) : UserEffect
}

// Use Case with MVI Support
class GetUserUseCase(
    private val userRepository: UserRepository
) : UseCase<GetUserUseCase.Params, User> {
    
    override suspend fun execute(params: Params): Result<User> =
        userRepository.getUser(params.userId, params.forceRefresh)
    
    data class Params(
        val userId: UserId,
        val forceRefresh: Boolean = false
    )
}
```

#### 3. SOLID + MVI Implementation

##### Single Responsibility with MVI
```kotlin
// ✅ Each component has single responsibility in MVI

// State Reducer - Single responsibility: State transitions
class UserStateReducer {
    fun reduce(currentState: UserState, intent: UserIntent): UserState =
        when (intent) {
            is UserIntent.LoadUser -> UserState.Loading
            is UserIntent.UpdateProfile -> when (currentState) {
                is UserState.Success -> UserState.Loading
                else -> currentState
            }
            is UserIntent.ClearError -> UserState.Idle
            is UserIntent.RefreshData -> UserState.Loading
        }
}

// Effect Handler - Single responsibility: Side effects
class UserEffectHandler(
    private val getUserUseCase: GetUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase
) {
    suspend fun handle(intent: UserIntent, state: UserState): List<UserEffect> =
        when (intent) {
            is UserIntent.LoadUser -> handleLoadUser()
            is UserIntent.UpdateProfile -> handleUpdateProfile(intent.profile)
            is UserIntent.RefreshData -> handleRefreshData()
            is UserIntent.ClearError -> emptyList()
        }
    
    private suspend fun handleLoadUser(): List<UserEffect> {
        // Implementation
    }
}

// Intent Processor - Single responsibility: Intent validation
class UserIntentProcessor {
    fun process(intent: UserIntent, currentState: UserState): UserIntent? =
        when {
            intent is UserIntent.LoadUser && currentState is UserState.Loading -> null
            intent is UserIntent.UpdateProfile && currentState !is UserState.Success -> null
            else -> intent
        }
}
```

##### Open/Closed with MVI
```kotlin
// ✅ Open for extension, closed for modification

// Base MVI ViewModel
abstract class BaseMviViewModel<S : Any, I : Any, E : Any> : ViewModel() {
    protected abstract val _state: MutableStateFlow<S>
    val state: StateFlow<S> get() = _state.asStateFlow()
    
    protected abstract val _effects: Channel<E>
    val effects: Flow<E> get() = _effects.receiveAsFlow()
    
    abstract fun handleIntent(intent: I)
}

// Extensible for specific features
class UserProfileViewModel(
    private val getUserUseCase: GetUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase
) : BaseMviViewModel<UserState, UserIntent, UserEffect>() {
    
    override val _state = MutableStateFlow<UserState>(UserState.Idle)
    override val _effects = Channel<UserEffect>(Channel.BUFFERED)
    
    override fun handleIntent(intent: UserIntent) {
        viewModelScope.launch {
            processIntent(intent)
        }
    }
    
    private suspend fun processIntent(intent: UserIntent) {
        // Implementation specific to user profile
    }
}

// New features can extend without modifying base
class UserSettingsViewModel(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase
) : BaseMviViewModel<SettingsState, SettingsIntent, SettingsEffect>() {
    // Implementation for settings
}
```

##### Liskov Substitution with Repository Pattern
```kotlin
// ✅ All implementations are substitutable

interface UserRepository {
    suspend fun getUser(userId: UserId, forceRefresh: Boolean): Result<User>
    suspend fun saveUser(user: User): Result<Unit>
}

// All implementations maintain the contract
class NetworkUserRepository(
    private val apiService: UserApiService
) : UserRepository {
    override suspend fun getUser(userId: UserId, forceRefresh: Boolean): Result<User> =
        try {
            val userDto = apiService.getUser(userId.value)
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    
    override suspend fun saveUser(user: User): Result<Unit> =
        try {
            apiService.updateUser(user.toDto())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
}

class CacheUserRepository(
    private val cacheService: UserCacheService
) : UserRepository {
    override suspend fun getUser(userId: UserId, forceRefresh: Boolean): Result<User> =
        if (forceRefresh) {
            Result.failure(UnsupportedOperationException("Cache cannot force refresh"))
        } else {
            cacheService.getUser(userId)
        }
    
    override suspend fun saveUser(user: User): Result<Unit> =
        cacheService.saveUser(user)
}
```

##### Interface Segregation with Clean Boundaries
```kotlin
// ✅ Clients depend only on what they use

// Segregated interfaces for different concerns
interface UserReader {
    suspend fun getUser(userId: UserId): Result<User>
    suspend fun getUserProfile(userId: UserId): Result<UserProfile>
}

interface UserWriter {
    suspend fun saveUser(user: User): Result<Unit>
    suspend fun updateProfile(userId: UserId, profile: UserProfile): Result<Unit>
}

interface UserValidator {
    fun validateUser(user: User): ValidationResult
    fun validateProfile(profile: UserProfile): ValidationResult
}

// Use Cases depend only on what they need
class GetUserProfileUseCase(
    private val userReader: UserReader  // Only needs reading capability
) : UseCase<GetUserProfileUseCase.Params, UserProfile> {
    
    override suspend fun execute(params: Params): Result<UserProfile> =
        userReader.getUserProfile(params.userId)
    
    data class Params(val userId: UserId)
}

class UpdateUserProfileUseCase(
    private val userWriter: UserWriter,    // Only needs writing capability
    private val userValidator: UserValidator  // Only needs validation capability
) : UseCase<UpdateUserProfileUseCase.Params, Unit> {
    
    override suspend fun execute(params: Params): Result<Unit> {
        return when (val validation = userValidator.validateProfile(params.profile)) {
            is ValidationResult.Valid -> userWriter.updateProfile(params.userId, params.profile)
            is ValidationResult.Invalid -> Result.failure(ValidationException(validation.errors))
        }
    }
    
    data class Params(val userId: UserId, val profile: UserProfile)
}
```

##### Dependency Inversion with MVI
```kotlin
// ✅ High-level modules don't depend on low-level modules

// Abstract interfaces in domain layer
interface UserRepository {
    suspend fun getUser(userId: UserId): Result<User>
}

interface NotificationService {
    suspend fun showNotification(notification: AppNotification): Result<Unit>
}

// High-level Use Case depends on abstractions
class LoginUserUseCase(
    private val userRepository: UserRepository,
    private val notificationService: NotificationService,
    private val authValidator: AuthValidator
) : UseCase<LoginUserUseCase.Params, LoginResult> {
    
    override suspend fun execute(params: Params): Result<LoginResult> {
        return when (val validation = authValidator.validate(params.credentials)) {
            is ValidationResult.Valid -> {
                userRepository.getUser(params.credentials.userId)
                    .onSuccess { user ->
                        notificationService.showNotification(
                            AppNotification.welcome(user.name)
                        )
                    }
                    .map { user -> LoginResult.Success(user) }
            }
            is ValidationResult.Invalid -> {
                Result.success(LoginResult.InvalidCredentials(validation.errors))
            }
        }
    }
    
    data class Params(val credentials: UserCredentials)
}

// ViewModel depends on abstractions (Use Cases)
class LoginViewModel(
    private val loginUserUseCase: LoginUserUseCase
) : BaseMviViewModel<LoginState, LoginIntent, LoginEffect>() {
    
    override val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    override val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    
    override fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.Login -> handleLogin(intent.credentials)
            is LoginIntent.ClearError -> clearError()
        }
    }
    
    private fun handleLogin(credentials: UserCredentials) {
        viewModelScope.launch {
            _state.value = LoginState.Loading
            
            loginUserUseCase.execute(LoginUserUseCase.Params(credentials))
                .onSuccess { result ->
                    when (result) {
                        is LoginResult.Success -> {
                            _state.value = LoginState.Success(result.user)
                            _effects.send(LoginEffect.NavigateToHome)
                        }
                        is LoginResult.InvalidCredentials -> {
                            _state.value = LoginState.Error(
                                DomainException.ValidationError(result.errors)
                            )
                        }
                    }
                }
                .onFailure { exception ->
                    _state.value = LoginState.Error(exception.toDomainException())
                    _effects.send(LoginEffect.ShowErrorMessage(exception.message ?: UNKNOWN_ERROR))
                }
        }
    }
    
    companion object {
        private const val UNKNOWN_ERROR = "An unknown error occurred"
    }
}
```

### Complete MVI + Clean Architecture Pattern

#### State Management with Domain Logic
```kotlin
// Domain layer - Business state representation
sealed interface FeatureState {
    object Idle : FeatureState
    object Loading : FeatureState
    data class Content(
        val data: FeatureData,
        val isRefreshing: Boolean = false
    ) : FeatureState
    data class Error(
        val exception: DomainException,
        val canRetry: Boolean = true
    ) : FeatureState
}

// Clean state transitions with business rules
class FeatureStateReducer {
    fun reduce(
        currentState: FeatureState,
        result: UseCaseResult<FeatureData>
    ): FeatureState = when (result) {
        is UseCaseResult.Loading -> FeatureState.Loading
        is UseCaseResult.Success -> FeatureState.Content(result.data)
        is UseCaseResult.Error -> FeatureState.Error(
            exception = result.exception,
            canRetry = result.exception.isRetryable()
        )
    }
}
```

#### Use Case with MVI Integration
```kotlin
// Use Case that returns MVI-compatible results
class GetFeatureDataUseCase(
    private val featureRepository: FeatureRepository,
    private val cachePolicy: CachePolicy
) : UseCase<GetFeatureDataUseCase.Params, Flow<UseCaseResult<FeatureData>>> {
    
    override suspend fun execute(params: Params): Result<Flow<UseCaseResult<FeatureData>>> =
        Result.success(
            flow {
                emit(UseCaseResult.Loading)
                
                featureRepository.getData(
                    id = params.id,
                    forceRefresh = params.forceRefresh || cachePolicy.shouldRefresh(params.id)
                )
                .onSuccess { data ->
                    emit(UseCaseResult.Success(data))
                }
                .onFailure { exception ->
                    emit(UseCaseResult.Error(exception.toDomainException()))
                }
            }
        )
    
    data class Params(
        val id: FeatureId,
        val forceRefresh: Boolean = false
    )
}

// Result wrapper for MVI
sealed interface UseCaseResult<out T> {
    object Loading : UseCaseResult<Nothing>
    data class Success<T>(val data: T) : UseCaseResult<T>
    data class Error(val exception: DomainException) : UseCaseResult<Nothing>
}
```

#### Complete ViewModel Implementation
```kotlin
class FeatureViewModel(
    private val getFeatureDataUseCase: GetFeatureDataUseCase,
    private val updateFeatureUseCase: UpdateFeatureUseCase,
    private val savedStateHandle: SavedStateHandle
) : BaseMviViewModel<FeatureState, FeatureIntent, FeatureEffect>() {
    
    private val featureId: FeatureId = savedStateHandle.get<String>(FEATURE_ID_KEY)
        ?.let { FeatureId(it) }
        ?: error("Feature ID is required")
    
    override val _state = MutableStateFlow<FeatureState>(FeatureState.Idle)
    override val _effects = Channel<FeatureEffect>(Channel.BUFFERED)
    
    private val stateReducer = FeatureStateReducer()
    
    init {
        handleIntent(FeatureIntent.LoadData)
    }
    
    override fun handleIntent(intent: FeatureIntent) {
        viewModelScope.launch {
            when (intent) {
                is FeatureIntent.LoadData -> loadData(intent.forceRefresh)
                is FeatureIntent.UpdateData -> updateData(intent.data)
                is FeatureIntent.RetryLastAction -> retryLastAction()
                is FeatureIntent.ClearError -> clearError()
            }
        }
    }
    
    private suspend fun loadData(forceRefresh: Boolean = false) {
        getFeatureDataUseCase.execute(
            GetFeatureDataUseCase.Params(featureId, forceRefresh)
        )
        .onSuccess { resultFlow ->
            resultFlow.collect { result ->
                _state.value = stateReducer.reduce(_state.value, result)
            }
        }
        .onFailure { exception ->
            _state.value = FeatureState.Error(exception.toDomainException())
            _effects.send(FeatureEffect.ShowError(exception.message ?: UNKNOWN_ERROR))
        }
    }
    
    private suspend fun updateData(data: FeatureData) {
        val currentState = _state.value as? FeatureState.Content ?: return
        
        _state.value = currentState.copy(isRefreshing = true)
        
        updateFeatureUseCase.execute(UpdateFeatureUseCase.Params(featureId, data))
            .onSuccess { updatedData ->
                _state.value = FeatureState.Content(updatedData)
                _effects.send(FeatureEffect.ShowMessage("Data updated successfully"))
            }
            .onFailure { exception ->
                _state.value = currentState.copy(isRefreshing = false)
                _effects.send(FeatureEffect.ShowError(exception.message ?: UPDATE_ERROR))
            }
    }
    
    private suspend fun retryLastAction() {
        when (_state.value) {
            is FeatureState.Error -> loadData(forceRefresh = true)
            else -> { /* No action needed */ }
        }
    }
    
    private fun clearError() {
        if (_state.value is FeatureState.Error) {
            _state.value = FeatureState.Idle
        }
    }
    
    companion object {
        private const val FEATURE_ID_KEY = "feature_id"
        private const val UNKNOWN_ERROR = "An unknown error occurred"
        private const val UPDATE_ERROR = "Failed to update data"
    }
}
```

#### Composable with MVI Pattern
```kotlin
/**
 * Feature screen implementing MVI pattern with Clean Architecture
 * Responsibilities: State observation, intent delegation, effect handling
 */
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    // Effect handling
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is FeatureEffect.ShowMessage -> {
                    // Show snackbar or toast
                }
                is FeatureEffect.ShowError -> {
                    // Show error dialog
                }
                is FeatureEffect.NavigateBack -> {
                    onNavigateBack()
                }
            }
        }
    }
    
    FeatureContent(
        state = state,
        onIntent = viewModel::handleIntent
    )
}

/**
 * Stateless content composable
 * Responsibilities: Pure UI rendering based on state
 */
@Composable
private fun FeatureContent(
    state: FeatureState,
    onIntent: (FeatureIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimensions.SCREEN_PADDING)
    ) {
        when (state) {
            is FeatureState.Idle -> {
                EmptyState(
                    onLoadData = { onIntent(FeatureIntent.LoadData) }
                )
            }
            is FeatureState.Loading -> {
                LoadingIndicator()
            }
            is FeatureState.Content -> {
                ContentView(
                    data = state.data,
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(FeatureIntent.LoadData(forceRefresh = true)) },
                    onUpdate = { data -> onIntent(FeatureIntent.UpdateData(data)) }
                )
            }
            is FeatureState.Error -> {
                ErrorView(
                    exception = state.exception,
                    canRetry = state.canRetry,
                    onRetry = { onIntent(FeatureIntent.RetryLastAction) },
                    onDismiss = { onIntent(FeatureIntent.ClearError) }
                )
            }
        }
    }
}

// Dimension constants
object Dimensions {
    // Spacing
    val EXTRA_SMALL_SPACING = 4.dp
    val SMALL_SPACING = 8.dp
    val MEDIUM_SPACING = 16.dp
    val LARGE_SPACING = 24.dp
    val EXTRA_LARGE_SPACING = 32.dp
    
    // Padding
    val CONTENT_PADDING = 16.dp
    val CARD_PADDING = 12.dp
    val SCREEN_PADDING = 16.dp
    val BUTTON_PADDING = 16.dp
    
    // Sizes
    val BUTTON_HEIGHT = 48.dp
    val ICON_SIZE_SMALL = 16.dp
    val ICON_SIZE_MEDIUM = 24.dp
    val ICON_SIZE_LARGE = 32.dp
    val PROGRESS_INDICATOR_SIZE = 20.dp
    val LOADING_INDICATOR_SIZE = 48.dp
    val EMPTY_STATE_ICON_SIZE = 72.dp
    
    // Spacing between elements
    val BUTTON_SPACING = 8.dp
    val LIST_ITEM_SPACING = 4.dp
    
    // Stroke and border widths
    val PROGRESS_STROKE_WIDTH = 2.dp
    val BORDER_WIDTH = 1.dp
    val DIVIDER_WIDTH = 0.5.dp
}

// Error message constants
object ErrorMessages {
    const val NETWORK_ERROR_MESSAGE = "Network connection failed"
    const val NOT_FOUND_MESSAGE = "Requested resource not found"
    const val UNKNOWN_ERROR_MESSAGE = "An unknown error occurred"
    const val VALIDATION_ERROR_MESSAGE = "Please check your input and try again"
}
```

### Code Reusability & DRY Principles

#### ABSOLUTE RULE: Zero Code Duplication
**Every piece of functionality must be reusable and written once.**

- Create reusable components for common UI patterns
- Extract shared business logic into use cases
- Build composable utilities for common operations
- Implement generic patterns that can be specialized
- Never copy-paste code - always extract and reuse

#### Reusable Component Architecture

##### 1. Generic Base Components
```kotlin
// ✅ Reusable base components with customization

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
        contentPadding = contentPadding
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
        )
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
            
            Text(
                text = error.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            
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
 * Generic empty state component
 */
@Composable
fun EmptyStateDisplay(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Default.Inbox,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.LARGE_PADDING),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(Dimensions.EMPTY_STATE_ICON_SIZE),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(Dimensions.MEDIUM_SPACING))
        
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(Dimensions.SMALL_SPACING))
        
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(Dimensions.LARGE_SPACING))
            
            LoadingButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}
```

##### 2. Generic MVI Components
```kotlin
// ✅ Reusable MVI state handling

/**
 * Generic composable for handling common MVI states
 */
@Composable
fun <T> MviStateHandler(
    state: MviState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    loadingContent: @Composable () -> Unit = { DefaultLoadingContent() },
    emptyStateConfig: EmptyStateConfig? = null,
    content: @Composable (T) -> Unit
) {
    when (state) {
        is MviState.Idle -> {
            emptyStateConfig?.let { config ->
                EmptyStateDisplay(
                    title = config.title,
                    subtitle = config.subtitle,
                    icon = config.icon,
                    actionText = config.actionText,
                    onAction = config.onAction,
                    modifier = modifier
                )
            }
        }
        
        is MviState.Loading -> {
            loadingContent()
        }
        
        is MviState.Content -> {
            content(state.data)
        }
        
        is MviState.Error -> {
            ErrorDisplay(
                error = state.exception,
                onRetry = if (state.canRetry) onRetry else null,
                modifier = modifier
            )
        }
    }
}

/**
 * Configuration for empty state display
 */
data class EmptyStateConfig(
    val title: String,
    val subtitle: String,
    val icon: ImageVector = Icons.Default.Inbox,
    val actionText: String? = null,
    val onAction: (() -> Unit)? = null
)

/**
 * Generic MVI state sealed interface
 */
sealed interface MviState<out T> {
    object Idle : MviState<Nothing>
    object Loading : MviState<Nothing>
    data class Content<T>(val data: T) : MviState<T>
    data class Error(
        val exception: DomainException,
        val canRetry: Boolean = true
    ) : MviState<Nothing>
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
```

##### 3. Generic Use Case Patterns
```kotlin
// ✅ Reusable use case implementations

/**
 * Generic base use case for simple data fetching
 */
abstract class BaseGetDataUseCase<Params, Data>(
    private val repository: suspend (Params) -> Result<Data>
) : UseCase<Params, Flow<MviState<Data>>> {
    
    override suspend fun execute(params: Params): Result<Flow<MviState<Data>>> =
        Result.success(
            flow {
                emit(MviState.Loading)
                
                repository(params)
                    .onSuccess { data ->
                        emit(MviState.Content(data))
                    }
                    .onFailure { exception ->
                        emit(MviState.Error(exception.toDomainException()))
                    }
            }
        )
}

/**
 * Generic base use case for data updates
 */
abstract class BaseUpdateDataUseCase<Params, Data>(
    private val repository: suspend (Params) -> Result<Data>,
    private val validator: (Params) -> ValidationResult = { ValidationResult.Valid }
) : UseCase<Params, Data> {
    
    override suspend fun execute(params: Params): Result<Data> {
        return when (val validation = validator(params)) {
            is ValidationResult.Valid -> repository(params)
            is ValidationResult.Invalid -> Result.failure(
                ValidationException(validation.errors)
            )
        }
    }
}

/**
 * Generic pagination use case
 */
abstract class BasePaginationUseCase<Params, Data>(
    private val repository: suspend (Params, Int, Int) -> Result<PaginatedData<Data>>
) : UseCase<PaginationParams<Params>, Flow<PaginationState<Data>>> {
    
    override suspend fun execute(params: PaginationParams<Params>): Result<Flow<PaginationState<Data>>> =
        Result.success(
            flow {
                emit(
                    if (params.isRefresh) PaginationState.RefreshLoading()
                    else PaginationState.Loading()
                )
                
                repository(params.data, params.page, params.pageSize)
                    .onSuccess { paginatedData ->
                        emit(
                            PaginationState.Content(
                                items = paginatedData.items,
                                hasMore = paginatedData.hasMore,
                                page = params.page
                            )
                        )
                    }
                    .onFailure { exception ->
                        emit(PaginationState.Error(exception.toDomainException()))
                    }
            }
        )
}
```

##### 4. Reusable ViewModel Patterns
```kotlin
// ✅ Generic ViewModel base classes

/**
 * Generic base ViewModel for simple CRUD operations
 */
abstract class BaseCrudViewModel<Entity, State : MviState<Entity>, Intent, Effect>(
    private val getDataUseCase: UseCase<*, Flow<State>>,
    private val updateDataUseCase: UseCase<*, Entity>? = null,
    private val deleteDataUseCase: UseCase<*, Unit>? = null
) : BaseMviViewModel<State, Intent, Effect>() {
    
    protected abstract fun getInitialState(): State
    protected abstract fun mapIntentToGetParams(intent: Intent): Any?
    protected abstract fun mapIntentToUpdateParams(intent: Intent): Any?
    protected abstract fun mapIntentToDeleteParams(intent: Intent): Any?
    
    protected open suspend fun handleGetData(intent: Intent) {
        mapIntentToGetParams(intent)?.let { params ->
            getDataUseCase.execute(params)
                .onSuccess { stateFlow ->
                    stateFlow.collect { newState ->
                        _state.value = newState
                    }
                }
        }
    }
    
    protected open suspend fun handleUpdateData(intent: Intent) {
        updateDataUseCase?.let { useCase ->
            mapIntentToUpdateParams(intent)?.let { params ->
                useCase.execute(params)
                    .onSuccess { updatedEntity ->
                        // Handle success
                    }
                    .onFailure { exception ->
                        // Handle error
                    }
            }
        }
    }
    
    protected open suspend fun handleDeleteData(intent: Intent) {
        deleteDataUseCase?.let { useCase ->
            mapIntentToDeleteParams(intent)?.let { params ->
                useCase.execute(params)
                    .onSuccess {
                        // Handle success
                    }
                    .onFailure { exception ->
                        // Handle error
                    }
            }
        }
    }
}

/**
 * Generic list ViewModel with pagination support
 */
abstract class BaseListViewModel<Item, ListState : MviState<List<Item>>, Intent, Effect>(
    private val getListUseCase: UseCase<*, Flow<ListState>>,
    private val searchUseCase: UseCase<*, Flow<ListState>>? = null
) : BaseMviViewModel<ListState, Intent, Effect>() {
    
    protected abstract fun getInitialState(): ListState
    protected abstract fun mapIntentToListParams(intent: Intent): Any?
    protected abstract fun mapIntentToSearchParams(intent: Intent): Any?
    
    protected open suspend fun handleLoadList(intent: Intent) {
        mapIntentToListParams(intent)?.let { params ->
            getListUseCase.execute(params)
                .onSuccess { stateFlow ->
                    stateFlow.collect { newState ->
                        _state.value = newState
                    }
                }
        }
    }
    
    protected open suspend fun handleSearchList(intent: Intent) {
        searchUseCase?.let { useCase ->
            mapIntentToSearchParams(intent)?.let { params ->
                useCase.execute(params)
                    .onSuccess { stateFlow ->
                        stateFlow.collect { newState ->
                            _state.value = newState
                        }
                    }
            }
        }
    }
}
```

##### 5. Shared Utilities and Extensions
```kotlin
// ✅ Reusable utility functions and extensions

/**
 * Generic result handling extensions
 */
inline fun <T, R> Result<T>.mapSuccess(transform: (T) -> R): Result<R> =
    when {
        isSuccess -> Result.success(transform(getOrThrow()))
        else -> Result.failure(exceptionOrNull()!!)
    }

inline fun <T> Result<T>.onSuccessSuspend(action: suspend (T) -> Unit): Result<T> =
    also { if (isSuccess) runBlocking { action(getOrThrow()) } }

inline fun <T> Result<T>.onFailureSuspend(action: suspend (Throwable) -> Unit): Result<T> =
    also { if (isFailure) runBlocking { action(exceptionOrNull()!!) } }

/**
 * Generic state mapping utilities
 */
fun <T> Exception.toDomainException(): DomainException =
    when (this) {
        is NetworkException -> DomainException.NetworkError(message ?: NETWORK_ERROR_MESSAGE)
        is ValidationException -> DomainException.ValidationError(errors)
        is NotFoundException -> DomainException.NotFoundError(message ?: NOT_FOUND_MESSAGE)
        else -> DomainException.UnknownError(message ?: UNKNOWN_ERROR_MESSAGE)
    }

fun DomainException.isRetryable(): Boolean =
    when (this) {
        is DomainException.NetworkError -> true
        is DomainException.UnknownError -> true
        is DomainException.ValidationError -> false
        is DomainException.NotFoundError -> false
    }

/**
 * Generic validation utilities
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
    
    fun build(): ValidationResult =
        if (errors.isEmpty()) ValidationResult.Valid
        else ValidationResult.Invalid(errors)
    
    companion object {
        private val EMAIL_REGEX = Regex(EMAIL_PATTERN)
        private const val EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    }
}

/**
 * Generic dimension constants - single source of truth
 */
object Dimensions {
    // Spacing
    val EXTRA_SMALL_SPACING = 4.dp
    val SMALL_SPACING = 8.dp
    val MEDIUM_SPACING = 16.dp
    val LARGE_SPACING = 24.dp
    val EXTRA_LARGE_SPACING = 32.dp
    
    // Padding
    val CONTENT_PADDING = 16.dp
    val CARD_PADDING = 12.dp
    val SCREEN_PADDING = 16.dp
    val BUTTON_PADDING = 16.dp
    
    // Sizes
    val BUTTON_HEIGHT = 48.dp
    val ICON_SIZE_SMALL = 16.dp
    val ICON_SIZE_MEDIUM = 24.dp
    val ICON_SIZE_LARGE = 32.dp
    val PROGRESS_INDICATOR_SIZE = 20.dp
    val LOADING_INDICATOR_SIZE = 48.dp
    val EMPTY_STATE_ICON_SIZE = 72.dp
    
    // Spacing between elements
    val BUTTON_SPACING = 8.dp
    val LIST_ITEM_SPACING = 4.dp
    
    // Stroke and border widths
    val PROGRESS_STROKE_WIDTH = 2.dp
    val BORDER_WIDTH = 1.dp
    val DIVIDER_WIDTH = 0.5.dp
}

// Error message constants
object ErrorMessages {
    const val NETWORK_ERROR_MESSAGE = "Network connection failed"
    const val NOT_FOUND_MESSAGE = "Requested resource not found"
    const val UNKNOWN_ERROR_MESSAGE = "An unknown error occurred"
    const val VALIDATION_ERROR_MESSAGE = "Please check your input and try again"
}
```

#### Component Reusability Guidelines

##### 1. Always Extract Common Patterns
```kotlin
// ❌ NEVER - Repeated similar components
@Composable
fun UserCard(user: User) { /* similar structure */ }

@Composable
fun ProductCard(product: Product) { /* similar structure */ }

// ✅ CORRECT - Generic card component
@Composable
fun <T> GenericCard(
    item: T,
    title: (T) -> String,
    subtitle: (T) -> String,
    imageUrl: (T) -> String? = { null },
    onClick: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(item) },
        elevation = CardDefaults.cardElevation(defaultElevation = Dimensions.CARD_ELEVATION)
    ) {
        Row(
            modifier = Modifier.padding(Dimensions.CARD_PADDING),
            verticalAlignment = Alignment.CenterVertically
        ) {
            imageUrl(item)?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    modifier = Modifier.size(Dimensions.ICON_SIZE_LARGE)
                )
                Spacer(modifier = Modifier.width(Dimensions.MEDIUM_SPACING))
            }
            
            Column {
                Text(
                    text = title(item),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle(item),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Usage - no code duplication
@Composable
fun UserCard(user: User, onClick: (User) -> Unit) {
    GenericCard(
        item = user,
        title = { it.name },
        subtitle = { it.email },
        imageUrl = { it.profileImageUrl },
        onClick = onClick
    )
}

@Composable
fun ProductCard(product: Product, onClick: (Product) -> Unit) {
    GenericCard(
        item = product,
        title = { it.name },
        subtitle = { "${it.price} ${it.currency}" },
        imageUrl = { it.imageUrl },
        onClick = onClick
    )
}
```

##### 2. Create Composable Building Blocks
```kotlin
// ✅ Reusable building blocks

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        action?.invoke()
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                modifier = Modifier.size(Dimensions.ICON_SIZE_MEDIUM)
            )
            Spacer(modifier = Modifier.width(Dimensions.MEDIUM_SPACING))
        }
        
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
```

##### 3. No Repeated Business Logic
```kotlin
// ❌ NEVER - Duplicate validation logic
class UserRegistrationViewModel {
    private fun validateUser(user: User): ValidationResult {
        // Validation logic
    }
}

class UserProfileViewModel {
    private fun validateUser(user: User): ValidationResult {
        // Same validation logic repeated
    }
}

// ✅ CORRECT - Shared validation use case
class ValidateUserUseCase : UseCase<User, ValidationResult> {
    override suspend fun execute(params: User): Result<ValidationResult> {
        val result = ValidationBuilder()
            .validateNotEmpty(params.name, "Name is required")
            .validateEmail(params.email, "Valid email is required")
            .validate(params.age >= MIN_AGE, "Age must be at least $MIN_AGE")
            .build()
        
        return Result.success(result)
    }
    
    companion object {
        private const val MIN_AGE = 13
    }
}

// Both ViewModels use the same validation
class UserRegistrationViewModel(
    private val validateUserUseCase: ValidateUserUseCase
) {
    // Use shared validation
}

class UserProfileViewModel(
    private val validateUserUseCase: ValidateUserUseCase
) {
    // Use shared validation
}
```

#### Reusability Checklist

Before writing any code, ask:

