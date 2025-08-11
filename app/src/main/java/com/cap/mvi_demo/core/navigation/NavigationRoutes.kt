package com.cap.mvi_demo.core.navigation

/**
 * Navigation routes following Clean Architecture principles
 * Single source of truth for all navigation destinations
 */
object NavigationRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val FORGOT_PASSWORD = "forgot_password"
    const val ITEM_DETAIL = "item_detail/{itemId}"

    object Args {
        const val ITEM_ID = "itemId"
    }

    fun itemDetail(itemId: String): String = "item_detail/$itemId"
}
