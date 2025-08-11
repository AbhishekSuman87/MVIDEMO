package com.cap.mvi_demo.navigation

import androidx.navigation.NavHostController
import com.cap.mvi_demo.core.navigation.NavigationActions
import com.cap.mvi_demo.core.navigation.NavigationRoutes

/**
 * Implementation of NavigationActions following Clean Architecture principles
 * Handles actual navigation logic using NavHostController
 */
class NavigationActionsImpl(
    private val navController: NavHostController
) : NavigationActions {

    override fun navigateToItemDetail(itemId: String) {
        navController.navigate(NavigationRoutes.itemDetail(itemId))
    }

    override fun navigateBack() {
        navController.popBackStack()
    }
}
