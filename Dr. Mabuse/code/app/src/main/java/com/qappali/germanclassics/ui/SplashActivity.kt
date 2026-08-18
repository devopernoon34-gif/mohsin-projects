package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qappali.germanclassics.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Animated Entrance ---
        binding.logoCard.alpha = 0f
        binding.logoCard.scaleX = 0.8f
        binding.logoCard.scaleY = 0.8f
        binding.appName.alpha = 0f
        binding.tagline.alpha = 0f
        
        binding.logoCard.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1000).start()
        binding.appName.animate().alpha(1f).setStartDelay(500).setDuration(1000).start()
        binding.tagline.animate().alpha(0.6f).setStartDelay(800).setDuration(1000).start()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, OnboardingActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 3000)
    }
}