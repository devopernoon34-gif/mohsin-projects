package com.qappali.germanclassics

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.facebook.ads.AdSettings
import com.facebook.ads.AudienceNetworkAds
import com.qappali.germanclassics.utils.FacebookAdsManager
import com.qappali.germanclassics.utils.PrefManager

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Apply saved theme automatically
        val pref = PrefManager(this)
        AppCompatDelegate.setDefaultNightMode(pref.getTheme())

        // Enable test mode for development/testing so test ads always deliver
        AdSettings.setTestMode(true)
        AdSettings.turnOnSDKDebugger(this)

        // Initialize Meta / Facebook Audience Network SDK
        AudienceNetworkAds.buildInitSettings(this)
            .withInitListener { result ->
                Log.i(FacebookAdsManager.TAG, "🚀 [SDK_INIT] Status: ${if (result.isSuccess) "SUCCESS" else "FAILED"} | Message: ${result.message}")
                FacebookAdsManager.init(this)
            }
            .initialize()
    }
}