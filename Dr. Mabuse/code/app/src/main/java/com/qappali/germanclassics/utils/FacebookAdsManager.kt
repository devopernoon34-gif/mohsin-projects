package com.qappali.germanclassics.utils

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import com.facebook.ads.*
import com.qappali.germanclassics.R

object FacebookAdsManager {

    const val TAG = "FB_ADS"

    // =========================================================================
    // Official Facebook Test Placement IDs (Guaranteed 100% Fill in Debug Mode)
    // =========================================================================
    const val BANNER_PLACEMENT_ID = "IMG_16_9_APP_INSTALL#YOUR_PLACEMENT_ID"
    const val INTERSTITIAL_PLACEMENT_ID = "VID_HD_16_9_46S_APP_INSTALL#YOUR_PLACEMENT_ID"
    const val NATIVE_BANNER_PLACEMENT_ID = "IMG_16_9_APP_INSTALL#YOUR_PLACEMENT_ID"

    // =========================================================================
    // Interstitial Ad Management (3-Click Counter System)
    // =========================================================================
    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false
    private var clickCounter = 0
    private const val CLICKS_INTERVAL = 3 // Har 3 click ke baad interstitial show hogi
    private var onDismissAction: (() -> Unit)? = null

    /**
     * Helper to show Toasts safely on the Main UI thread (Disabled for clean UI)
     */
    fun showToast(context: Context, message: String) {
        // Toasts disabled as requested
    }

    /**
     * SDK Initialize hone ke baad initial Interstitial Ad preload karein
     */
    fun init(context: Context) {
        Log.i(TAG, "════════════════════════════════════════════════════════")
        Log.i(TAG, "🚀 [INIT] Facebook Ads Manager Initialized.")
        Log.i(TAG, "Placement Banner: $BANNER_PLACEMENT_ID")
        Log.i(TAG, "Placement Interstitial: $INTERSTITIAL_PLACEMENT_ID")
        Log.i(TAG, "Placement Native: $NATIVE_BANNER_PLACEMENT_ID")
        Log.i(TAG, "════════════════════════════════════════════════════════")
        showToast(context, "🚀 Facebook Ads Manager: Initializing...")
        loadInterstitial(context)
    }

    /**
     * Interstitial Ad Preload
     */
    fun loadInterstitial(context: Context) {
        if (interstitialAd != null && interstitialAd!!.isAdLoaded && !interstitialAd!!.isAdInvalidated) {
            Log.d(TAG, "📦 [INTERSTITIAL] Already loaded and ready in memory. Skipping reload.")
            return
        }

        if (isInterstitialLoading) {
            Log.d(TAG, "⏳ [INTERSTITIAL] Already loading in background...")
            return
        }
        isInterstitialLoading = true

        Log.i(TAG, "📦 [INTERSTITIAL] Starting to load Interstitial Ad: $INTERSTITIAL_PLACEMENT_ID")
        interstitialAd = InterstitialAd(context.applicationContext, INTERSTITIAL_PLACEMENT_ID)
        val listener = object : InterstitialAdListener {
            override fun onInterstitialDisplayed(ad: Ad?) {
                Log.i(TAG, "🎬 [INTERSTITIAL] Ad successfully DISPLAYED on screen.")
                showToast(context, "🎬 Interstitial Ad Displayed")
            }

            override fun onInterstitialDismissed(ad: Ad?) {
                Log.i(TAG, "ℹ️ [INTERSTITIAL] Ad DISMISSED by user. Preloading next ad...")
                showToast(context, "ℹ️ Interstitial Closed, Preloading next...")
                isInterstitialLoading = false
                interstitialAd = null
                onDismissAction?.invoke()
                onDismissAction = null
                // Next ad preload karein taake agle cycle par instant show ho sake
                loadInterstitial(context)
            }

            override fun onError(ad: Ad?, adError: AdError?) {
                val errorMsg = adError?.errorMessage ?: "Unknown error"
                val errorCode = adError?.errorCode ?: -1
                Log.e(TAG, "❌ [INTERSTITIAL] Load FAILED! Code: $errorCode | Message: $errorMsg")
                showToast(context, "❌ Interstitial Error: $errorMsg")
                isInterstitialLoading = false
                interstitialAd = null
                onDismissAction?.invoke()
                onDismissAction = null
            }

            override fun onAdLoaded(ad: Ad?) {
                Log.i(TAG, "✅ [INTERSTITIAL] Ad LOADED & READY for instant display!")
                showToast(context, "✅ Interstitial Ad Loaded & Ready!")
                isInterstitialLoading = false
            }

            override fun onAdClicked(ad: Ad?) {
                Log.i(TAG, "👆 [INTERSTITIAL] Ad CLICKED by user.")
                showToast(context, "👆 Interstitial Clicked")
            }

            override fun onLoggingImpression(ad: Ad?) {
                Log.d(TAG, "👁️ [INTERSTITIAL] Impression recorded.")
            }
        }

        interstitialAd?.loadAd(
            interstitialAd!!.buildLoadAdConfig()
                .withAdListener(listener)
                .build()
        )
    }

    /**
     * Har 3rd click par Interstitial ad show karein.
     * onActionContinue: Yeh lambda function hamesha run hogi (chahay ad show ho, fail ho ya dismiss ho)
     */
    fun showInterstitialOnCounter(activity: Activity, onActionContinue: () -> Unit) {
        clickCounter++
        Log.i(TAG, "👉 [CLICK_COUNTER] Current Click: $clickCounter / $CLICKS_INTERVAL")

        if (clickCounter >= CLICKS_INTERVAL) {
            clickCounter = 0 // Reset counter
            Log.i(TAG, "⚡ [CLICK_COUNTER] 3 Clicks Reached! Showing Interstitial Ad...")
            showToast(activity, "⚡ 3 Clicks Complete: Triggering Interstitial Ad...")

            if (interstitialAd != null && interstitialAd!!.isAdLoaded && !interstitialAd!!.isAdInvalidated) {
                Log.i(TAG, "🎬 [INTERSTITIAL] Calling interstitialAd.show()...")
                onDismissAction = onActionContinue
                interstitialAd?.show()
            } else {
                Log.w(TAG, "⚠️ [INTERSTITIAL] Ad was not ready yet when 3rd click occurred. Preloading for next time...")
                showToast(activity, "⚠️ Interstitial not ready yet, proceeding and reloading...")
                loadInterstitial(activity)
                onActionContinue()
            }
        } else {
            showToast(activity, "👉 Click Count: $clickCounter / $CLICKS_INTERVAL")
            onActionContinue()
        }
    }

    // =========================================================================
    // Banner Ad Management
    // =========================================================================
    fun loadBanner(activity: Activity, container: ViewGroup): AdView {
        Log.i(TAG, "📦 [BANNER] Loading Banner Ad: $BANNER_PLACEMENT_ID")
        val adView = AdView(activity, BANNER_PLACEMENT_ID, AdSize.BANNER_HEIGHT_50)
        container.removeAllViews()
        container.addView(adView)
        container.visibility = View.VISIBLE

        val adListener = object : AdListener {
            override fun onError(ad: Ad?, adError: AdError?) {
                val errorMsg = adError?.errorMessage ?: "Unknown error"
                val errorCode = adError?.errorCode ?: -1
                Log.e(TAG, "❌ [BANNER] Load FAILED! Code: $errorCode | Message: $errorMsg")
                showToast(activity, "❌ Banner Error: $errorMsg")
                container.visibility = View.GONE
            }

            override fun onAdLoaded(ad: Ad?) {
                Log.i(TAG, "✅ [BANNER] Ad LOADED & VISIBLE!")
                showToast(activity, "✅ Facebook Banner Ad Loaded!")
                container.visibility = View.VISIBLE
            }

            override fun onAdClicked(ad: Ad?) {
                Log.i(TAG, "👆 [BANNER] Banner Ad Clicked.")
                showToast(activity, "👆 Banner Ad Clicked")
            }

            override fun onLoggingImpression(ad: Ad?) {
                Log.d(TAG, "👁️ [BANNER] Impression recorded.")
            }
        }

        adView.loadAd(adView.buildLoadAdConfig().withAdListener(adListener).build())
        return adView
    }

    // =========================================================================
    // Native / Native Banner Ad Management (Smart Dual Support)
    // =========================================================================
    fun loadNativeBanner(
        context: Context,
        nativeAdLayout: NativeAdLayout,
        onLoaded: (() -> Unit)? = null
    ): NativeAdBase {
        Log.i(TAG, "📦 [NATIVE] Loading Native Ad: $NATIVE_BANNER_PLACEMENT_ID")
        
        // 1. First attempt with NativeBannerAd
        val nativeBannerAd = NativeBannerAd(context, NATIVE_BANNER_PLACEMENT_ID)
        val bannerListener = object : NativeAdListener {
            override fun onMediaDownloaded(ad: Ad?) {}

            override fun onError(ad: Ad?, adError: AdError?) {
                val errorCode = adError?.errorCode ?: -1
                val errorMsg = adError?.errorMessage ?: "Unknown error"
                
                // If format mismatch (1203), try as regular NativeAd
                if (errorCode == 1203) {
                    Log.w(TAG, "⚠️ [NATIVE] NativeBannerAd returned 1203 format mismatch. Falling back to NativeAd...")
                    loadRegularNativeAd(context, nativeAdLayout, onLoaded)
                } else {
                    Log.e(TAG, "❌ [NATIVE_BANNER] Load FAILED! Code: $errorCode | Message: $errorMsg")
                    showToast(context, "❌ Native Ad Error: $errorMsg")
                    nativeAdLayout.visibility = View.GONE
                }
            }

            override fun onAdLoaded(ad: Ad?) {
                if (nativeBannerAd != ad) return
                Log.i(TAG, "✅ [NATIVE_BANNER] Ad LOADED & INFLATED!")
                showToast(context, "✅ Facebook Native Banner Loaded!")
                nativeAdLayout.visibility = View.VISIBLE
                inflateNativeAdView(context, nativeBannerAd, nativeAdLayout)
                onLoaded?.invoke()
            }

            override fun onAdClicked(ad: Ad?) {
                Log.i(TAG, "👆 [NATIVE_BANNER] Native Banner Clicked.")
                showToast(context, "👆 Native Banner Clicked")
            }

            override fun onLoggingImpression(ad: Ad?) {
                Log.d(TAG, "👁️ [NATIVE_BANNER] Impression recorded.")
            }
        }

        nativeBannerAd.loadAd(
            nativeBannerAd.buildLoadAdConfig()
                .withAdListener(bannerListener)
                .build()
        )
        return nativeBannerAd
    }

    private fun loadRegularNativeAd(
        context: Context,
        nativeAdLayout: NativeAdLayout,
        onLoaded: (() -> Unit)? = null
    ) {
        val nativeAd = NativeAd(context, NATIVE_BANNER_PLACEMENT_ID)
        val nativeListener = object : NativeAdListener {
            override fun onMediaDownloaded(ad: Ad?) {}

            override fun onError(ad: Ad?, adError: AdError?) {
                val errorMsg = adError?.errorMessage ?: "Unknown error"
                val errorCode = adError?.errorCode ?: -1
                Log.e(TAG, "❌ [NATIVE_AD] Load FAILED! Code: $errorCode | Message: $errorMsg")
                showToast(context, "❌ Native Ad Error: $errorMsg")
                nativeAdLayout.visibility = View.GONE
            }

            override fun onAdLoaded(ad: Ad?) {
                if (nativeAd != ad) return
                Log.i(TAG, "✅ [NATIVE_AD] Full Native Ad LOADED & INFLATED!")
                showToast(context, "✅ Facebook Native Ad Loaded!")
                nativeAdLayout.visibility = View.VISIBLE
                inflateNativeAdView(context, nativeAd, nativeAdLayout)
                onLoaded?.invoke()
            }

            override fun onAdClicked(ad: Ad?) {
                Log.i(TAG, "👆 [NATIVE_AD] Native Ad Clicked.")
                showToast(context, "👆 Native Ad Clicked")
            }

            override fun onLoggingImpression(ad: Ad?) {
                Log.d(TAG, "👁️ [NATIVE_AD] Impression recorded.")
            }
        }

        nativeAd.loadAd(
            nativeAd.buildLoadAdConfig()
                .withAdListener(nativeListener)
                .build()
        )
    }

    private fun inflateNativeAdView(
        context: Context,
        adBase: NativeAdBase,
        nativeAdLayout: NativeAdLayout
    ) {
        adBase.unregisterView()
        nativeAdLayout.removeAllViews()

        val inflater = LayoutInflater.from(context)
        val adView = inflater.inflate(R.layout.layout_fb_native_banner, nativeAdLayout, false)
        nativeAdLayout.addView(adView)

        // AdChoices icon container
        val adChoicesContainer: RelativeLayout = adView.findViewById(R.id.ad_choices_container)
        val adOptionsView = AdOptionsView(context, adBase, nativeAdLayout)
        adChoicesContainer.removeAllViews()
        adChoicesContainer.addView(adOptionsView, 0)

        // Ad Views
        val tvTitle: TextView = adView.findViewById(R.id.native_ad_title)
        val tvSocial: TextView = adView.findViewById(R.id.native_ad_social_context)
        val tvSponsored: TextView = adView.findViewById(R.id.native_ad_sponsored_label)
        val iconView: MediaView = adView.findViewById(R.id.native_icon_view)
        val btnCta: Button = adView.findViewById(R.id.native_ad_call_to_action)

        tvTitle.text = adBase.advertiserName
        tvSocial.text = adBase.adSocialContext
        tvSponsored.text = adBase.sponsoredTranslation
        btnCta.text = adBase.adCallToAction
        btnCta.visibility = if (adBase.hasCallToAction()) View.VISIBLE else View.INVISIBLE

        val clickableViews = listOf<View>(tvTitle, btnCta, iconView)
        when (adBase) {
            is NativeBannerAd -> adBase.registerViewForInteraction(adView, iconView, clickableViews)
            is NativeAd -> adBase.registerViewForInteraction(adView, iconView, clickableViews)
        }
    }
}
