package com.temmahadi.amarquran.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.temmahadi.amarquran.MainActivity
import com.temmahadi.amarquran.BdApps_Backend.MobileNumberActivity
import com.temmahadi.amarquran.BdApps_Backend.SubscriptionManager
import com.temmahadi.amarquran.databinding.ActivitySplashBinding

/**
 * Splash Screen Activity
 * Shows elegant Islamic branding before navigating to MainActivity or MobileNumberActivity
 */
class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Handle the splash screen transition (for Android 12+)
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Navigate after short delay with subscription check
        Handler(Looper.getMainLooper()).postDelayed({
            checkSubscriptionAndNavigate()
        }, SPLASH_DURATION)
    }
    
    /**
     * Check subscription status and navigate accordingly
     */
    private fun checkSubscriptionAndNavigate() {
//        try {
//            if (SubscriptionManager.isSubscribed(this)) {
//                // User is already subscribed, go directly to main activity
//                navigateToMain()
//            } else {
//                // User is not subscribed, go to mobile number activity for login
//                navigateToLogin()
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//            // Fallback: go to MainActivity if there's any error
            navigateToMain()
        }
//    }
    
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
    
    /**
     * Navigate to MobileNumberActivity for BdApps subscription
     */
    private fun navigateToLogin() {
        val intent = Intent(this, MobileNumberActivity::class.java)
        startActivity(intent)
        
        // Fade transition
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        
        // Close splash activity so user can't go back to it
        finish()
    }
    
    companion object {
        private const val SPLASH_DURATION = 1200L // 1.2 seconds
    }
}
