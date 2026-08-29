package com.qappali.germanclassics.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qappali.germanclassics.R
import com.qappali.germanclassics.databinding.ActivitySettingsBinding
import com.qappali.germanclassics.databinding.DialogThemeSelectionBinding
import com.qappali.germanclassics.utils.PrefManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var pref: PrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.headerBar) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        pref = PrefManager(this)

        binding.backBtn.setOnClickListener { finish() }

        binding.btnTheme.setOnClickListener {
            showThemeDialog()
        }

        binding.btnRate.setOnClickListener {
            val uri = Uri.parse("market://details?id=$packageName")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        binding.btnShareApp.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Read timeless classics with The Archive app! https://play.google.com/store/apps/details?id=$packageName")
            }
            startActivity(Intent.createChooser(intent, "Share Archive"))
        }

        binding.btnPrivacy.setOnClickListener {
            val url = "https://qappali.blogspot.com/p/privacy-policy-dr-mabuse-german-classics.html"
            try {
                CustomTabsIntent.Builder().build().launchUrl(this, url.toUri())
            } catch (e: Exception) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    private fun showThemeDialog() {
        val dialogBinding = DialogThemeSelectionBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this, R.style.Theme_MyApplication_Dialog)
            .setView(dialogBinding.root)
            .create()

        val currentTheme = pref.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        
        // Synchronize RadioButtons and Card highlights
        when (currentTheme) {
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> dialogBinding.rbSystem.isChecked = true
            AppCompatDelegate.MODE_NIGHT_NO -> dialogBinding.rbLight.isChecked = true
            AppCompatDelegate.MODE_NIGHT_YES -> dialogBinding.rbDark.isChecked = true
        }

        dialogBinding.choiceSystem.setOnClickListener { dialogBinding.rbSystem.isChecked = true }
        dialogBinding.choiceLight.setOnClickListener { dialogBinding.rbLight.isChecked = true }
        dialogBinding.choiceDark.setOnClickListener { dialogBinding.rbDark.isChecked = true }

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnOk.setOnClickListener {
            val mode = when {
                dialogBinding.rbSystem.isChecked -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                dialogBinding.rbLight.isChecked -> AppCompatDelegate.MODE_NIGHT_NO
                dialogBinding.rbDark.isChecked -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            
            pref.saveInt("theme_mode", mode)
            AppCompatDelegate.setDefaultNightMode(mode)
            dialog.dismiss()
            recreate()
        }

        dialog.show()
    }
}