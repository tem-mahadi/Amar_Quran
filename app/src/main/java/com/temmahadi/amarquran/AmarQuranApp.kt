package com.temmahadi.amarquran

import android.app.Application
import com.temmahadi.amarquran.data.local.QuranDatabase

/**
 * Application class for Amar Quran app
 * Handles app-level initialization and dependency setup
 */
class AmarQuranApp : Application() {
    
    // Lazy initialization of database instance
    val database: QuranDatabase by lazy {
        QuranDatabase.getInstance(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Initialize database in background
        initializeDatabase()
    }
    
    /**
     * Initialize database to ensure it's ready when needed
     */
    private fun initializeDatabase() {
        // Database will be lazily initialized on first access
        // This is just to trigger any necessary setup
    }
    
    companion object {
        @Volatile
        private var instance: AmarQuranApp? = null
        
        /**
         * Get application instance
         */
        fun getInstance(): AmarQuranApp {
            return instance ?: throw IllegalStateException("Application not initialized")
        }
    }
}
