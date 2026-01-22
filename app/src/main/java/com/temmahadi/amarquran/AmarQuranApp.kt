package com.temmahadi.amarquran

import android.app.Application
import com.temmahadi.amarquran.data.local.QuranDatabase
import com.temmahadi.amarquran.notification.DailyAyahNotificationWorker

/** Application class for Amar Quran app Handles app-level initialization and dependency setup */
class AmarQuranApp : Application() {

    // Lazy initialization of database instance
    val database: QuranDatabase by lazy { QuranDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize database in background
        initializeDatabase()

        // Initialize daily ayah notifications
        initializeDailyNotifications()
    }

    /** Initialize database to ensure it's ready when needed */
    private fun initializeDatabase() {
        // Database will be lazily initialized on first access
        // This is just to trigger any necessary setup
    }

    /** Initialize daily ayah notification scheduling */
    private fun initializeDailyNotifications() {
        // Schedule daily notifications if enabled (default: enabled at 6 AM)
        if (DailyAyahNotificationWorker.isNotificationEnabled(this)) {
            val hour = DailyAyahNotificationWorker.getNotificationHour(this)
            DailyAyahNotificationWorker.scheduleDailyNotification(this, hour)
        }
    }

    companion object {
        @Volatile private var instance: AmarQuranApp? = null

        /** Get application instance */
        fun getInstance(): AmarQuranApp {
            return instance ?: throw IllegalStateException("Application not initialized")
        }
    }
}
