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

        // Test mode is enabled ONLY in DEBUG to protect your account from policy violations.
        // For Release APK / AAB (Play Store), Real Live Ads will serve automatically.
        if (BuildConfig.DEBUG) {
            AdSettings.setTestMode(true)
            AdSettings.turnOnSDKDebugger(this)
        } else {
            AdSettings.setTestMode(false)
        }

        // Initialize Meta / Facebook Audience Network SDK
        AudienceNetworkAds.buildInitSettings(this)
            .withInitListener { result ->
                Log.i(FacebookAdsManager.TAG, "🚀 [SDK_INIT] Status: ${if (result.isSuccess) "SUCCESS" else "FAILED"} | Message: ${result.message}")
                FacebookAdsManager.init(this)
            }
            .initialize()
    }
}