# Core Module Architecture Documentation

## 🏗️ Modular Architecture Overview

Your MVI Android application now follows a Clean Architecture pattern with a dedicated core module that provides shared functionality across all feature modules.

### Module Structure

```
MVI_demo/
├── app/                    # Main application module
│   ├── features/          # Feature-specific implementations
│   └── MainActivity       # App entry point
├── core/                  # Shared core module (NEW)
│   ├── common/           # Constants and utilities
│   ├── data/             # Data layer abstractions
│   ├── domain/           # Business logic and entities
│   ├── navigation/       # Navigation components
│   └── presentation/     # UI components and MVI patterns
└── [future modules]      # Additional feature modules
```

## 📱 Core Module Components

### 1. Domain Layer (`core/domain/`)
- **Exceptions**: `DomainException` - Business logic errors
- **Use Cases**: `UseCase` interface and base implementations
- **Validation**: Comprehensive validation utilities

### 2. Data Layer (`core/data/`)
- **Repository Patterns**: Generic repository interfaces
- **Database**: Room database configuration
- **Data Sources**: Network and local data source abstractions

### 3. Presentation Layer (`core/presentation/`)
- **MVI Components**: State, Intent, Effect patterns
- **UI Components**: Reusable Compose components
- **ViewModels**: Base MVI ViewModel implementations

### 4. Dependency Injection (`core/di/`)
- **Network Module**: Retrofit, OkHttp configuration
- **Database Module**: Room database setup
- **Core Module**: Shared utilities and dependencies

### 5. Common Utilities (`core/common/`)
- **Constants**: Application-wide constants
- **Dimensions**: UI spacing and sizing constants
- **Error Messages**: Centralized error messaging

## 🔄 MVI + Clean Architecture Flow

```
UI (Composables) → Intent → ViewModel → Use Case → Repository → Data Source
     ↓                                     ↓
   State ←          Effect          ←   Domain Entity
```

## 🎯 Key Benefits

### 1. **Separation of Concerns**
- Core module contains shared business logic
- App module focuses on feature-specific implementations
- Clear boundaries between layers

### 2. **Reusability**
- Common UI components in core module
- Shared validation logic
- Generic repository patterns
- Base MVI implementations

### 3. **Testability**
- Isolated business logic in domain layer
- Mockable repository interfaces
- Pure functions for validation and state management

### 4. **Scalability**
- Easy to add new feature modules
- Consistent patterns across features
- Shared core provides foundation

## 🚀 Usage Examples

### Using Core Components in Features

```kotlin
// In your feature ViewModel
class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : BaseMviViewModel<LoginState, LoginIntent, LoginEffect>(
    initialState = LoginState.Idle
) {
    // Implementation uses core MVI patterns
}

// In your feature Composables
@Composable
fun LoginScreen() {
    // Use core UI components
    LoadingButton(
        text = "Login",
        isLoading = state.isLoading,
        onClick = { /* handle click */ }
    )
    
    ValidatedTextField(
        value = email,
        onValueChange = { /* update email */ },
        validator = EmailValidator::isValid,
        errorMessage = "Please enter a valid email"
    )
}
```

### Implementing Use Cases

```kotlin
// Feature-specific use case extending core patterns
class LoginUserUseCase(
    private val authRepository: AuthRepository,
    private val userValidator: UserValidator
) : UseCase<LoginCredentials, User> {
    
    override suspend fun execute(params: LoginCredentials): Result<User> {
        return when (val validation = userValidator.validate(params)) {
            is ValidationResult.Valid -> authRepository.login(params)
            is ValidationResult.Invalid -> Result.failure(
                ValidationException(validation.errors)
            )
        }
    }
}
```

## 📋 Migration Checklist

- ✅ Core module created with proper structure
- ✅ Build configuration updated
- ✅ Dependencies properly configured
- ✅ MVI patterns implemented
- ✅ Reusable UI components created
- ✅ Validation utilities added
- ✅ Repository patterns established
- ✅ Navigation components setup

## 🔧 Next Steps

1. **Move existing core functionality** from app module to core module
2. **Update imports** in feature modules to use core components
3. **Refactor ViewModels** to extend core base classes
4. **Update UI components** to use core reusable components
5. **Implement feature modules** using core patterns

## 📖 Developer Guidelines

### When to Use Core Module
- Shared business logic across features
- Common UI patterns and components
- Validation that applies to multiple features
- Network and database configurations
- Navigation components

### When to Keep in Feature Modules
- Feature-specific business logic
- Feature-specific UI components
- Feature-specific data models
- Feature-specific navigation flows

This modular architecture provides a solid foundation for scaling your MVI Android application while maintaining clean separation of concerns and code reusability.
