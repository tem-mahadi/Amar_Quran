package com.temmahadi.amarquran.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.temmahadi.amarquran.MainActivity
import com.temmahadi.amarquran.databinding.ActivitySplashBinding

/**
 * Splash Screen Activity
 * Shows elegant Islamic branding before navigating to MainActivity
 */
class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Handle the splash screen transition (for Android 12+)
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Navigate to MainActivity after short delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToMain()
        }, SPLASH_DURATION)
    }
    
    /**
     * Navigate to MainActivity with transition animation
     */
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        
        // Fade transition
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        
        // Close splash activity so user can't go back to it
        finish()
    }
    
    companion object {
        private const val SPLASH_DURATION = 2000L // 1.2 seconds
    }
}
