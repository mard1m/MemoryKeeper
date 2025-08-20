package com.memorykeeper.journal

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import androidx.test.runner.AndroidJUnitRunner

/**
 * Custom test runner for UI tests.
 * This runner can be used to set up test databases and mock data
 * for comprehensive UI testing.
 */
class CustomTestRunner : AndroidJUnitRunner() {
    
    override fun newApplication(cl: ClassLoader?, className: String?, context: Context?): Application {
        return super.newApplication(cl, TestApplication::class.java.name, context)
    }
}

/**
 * Test application class for UI tests.
 * Can be extended to provide test-specific configurations.
 */
class TestApplication : Application() {
    // Test-specific application configuration
}
