package com.cap.mvi_demo.core.navigation

/**
 * Navigation contract interface following Clean Architecture principles
 * Defines the navigation capabilities for the application
 */
interface AppNavigationContract {
    fun navigateToHome()
    fun navigateToLogin()
    fun navigateToRegister()
    fun navigateToProfile()
    fun navigateToSettings()
    fun navigateToForgotPassword()
    fun navigateBack()
    fun navigateToItemDetail(itemId: String)
}

/**
 * Navigation actions interface for specific feature navigation
 */
interface NavigationActions {
    fun navigateToItemDetail(itemId: String)
    fun navigateBack()
}
