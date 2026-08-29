package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import com.qappali.germanclassics.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.btnStart) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Content Animation ---
        binding.imageContainer.alpha = 0f
        binding.imageContainer.translationY = -50f
        binding.titleTv.alpha = 0f
        binding.titleTv.translationY = 30f
        binding.descTv.alpha = 0f
        binding.descTv.translationY = 30f
        
        binding.imageContainer.animate().alpha(1f).translationY(0f).setDuration(1000).setInterpolator(android.view.animation.OvershootInterpolator(0.5f)).start()
        binding.titleTv.animate().alpha(1f).translationY(0f).setStartDelay(500).setDuration(800).start()
        binding.descTv.animate().alpha(0.7f).translationY(0f).setStartDelay(700).setDuration(800).start()

        binding.btnStart.setOnClickListener {
            binding.btnStart.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                binding.btnStart.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction {
                    startActivity(Intent(this, MainActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                }.start()
            }.start()
        }
    }
}
