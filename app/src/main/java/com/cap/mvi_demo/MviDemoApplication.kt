/**
 * Application class with Hilt dependency injection
 * Initializes modern app architecture with proper lifecycle management
 */
package com.cap.mvi_demo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MviDemoApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize any app-wide configurations here
        // All dependency injection is handled automatically by Hilt
    }
}
