package com.qappali.germanclassics

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.qappali.germanclassics.utils.PrefManager

class MyApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Apply saved theme automatically
        val pref = PrefManager(this)
        AppCompatDelegate.setDefaultNightMode(pref.getTheme())
    }

}