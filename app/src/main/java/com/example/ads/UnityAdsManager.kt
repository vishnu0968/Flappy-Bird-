package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.utils.SoundHelper
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object UnityAdsManager {
    private const val TAG = "UnityAdsManager"

    const val GAME_ID = "800448111"
    const val REWARDED_PLACEMENT_ID = "BP_Rewarded_Android"
    const val INTERSTITIAL_PLACEMENT_ID = "BP_Interstitial_Android"
    const val BANNER_PLACEMENT_ID = "BP_Banner_Android"

    private const val TEST_MODE = true

    private const val INTERSTITIAL_FREQUENCY = 3
    private const val INTERSTITIAL_COOLDOWN_MS = 25_000L

    private val mainHandler = Handler(Looper.getMainLooper())

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    @Volatile
    private var initStarted = false

    @Volatile
    private var isLoadingInterstitial = false

    @Volatile
    private var isLoadingRewarded = false

    private var gameOverCount = 0
    private var lastInterstitialShownAtMs = 0L

    fun initialize(context: Context) {
        if (initStarted) return
        synchronized(this) {
            if (initStarted) return
            initStarted = true
        }

        val appCtx = context.applicationContext
        if (UnityAds.isInitialized) {
            _isInitialized.value = true
            preloadInterstitial()
            preloadRewarded()
            return
        }

        UnityAds.initialize(
            appCtx,
            GAME_ID,
            TEST_MODE,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    Log.d(TAG, "Unity Ads initialized (testMode=$TEST_MODE)")
                    _isInitialized.value = true
                    preloadInterstitial()
                    preloadRewarded()
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError?,
                    message: String?
                ) {
                    Log.w(TAG, "Unity Ads init failed: $error - $message")
                    initStarted = false
                    _isInitialized.value = false
                }
            }
        )
    }

    fun preloadInterstitial() {
        if (!_isInitialized.value || isLoadingInterstitial || _isInterstitialReady.value) return
        isLoadingInterstitial = true
        UnityAds.load(
            INTERSTITIAL_PLACEMENT_ID,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String?) {
                    isLoadingInterstitial = false
                    _isInterstitialReady.value = true
                    Log.d(TAG, "Interstitial loaded: $placementId")
                }

                override fun onUnityAdsFailedToLoad(
                    placementId: String?,
                    error: UnityAds.UnityAdsLoadError?,
                    message: String?
                ) {
                    isLoadingInterstitial = false
                    _isInterstitialReady.value = false
                    Log.w(TAG, "Interstitial failed to load ($error): $message")
                }
            }
        )
    }

    fun preloadRewarded() {
        if (!_isInitialized.value || isLoadingRewarded || _isRewardedReady.value) return
        isLoadingRewarded = true
        UnityAds.load(
            REWARDED_PLACEMENT_ID,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String?) {
                    isLoadingRewarded = false
                    _isRewardedReady.value = true
                    Log.d(TAG, "Rewarded loaded: $placementId")
                }

                override fun onUnityAdsFailedToLoad(
                    placementId: String?,
                    error: UnityAds.UnityAdsLoadError?,
                    message: String?
                ) {
                    isLoadingRewarded = false
                    _isRewardedReady.value = false
                    Log.w(TAG, "Rewarded failed to load ($error): $message")
                }
            }
        )
    }

    fun recordGameOver() {
        gameOverCount += 1
        if (!_isInterstitialReady.value) preloadInterstitial()
        if (!_isRewardedReady.value) preloadRewarded()
    }

    /**
     * Shows an interstitial ad every [INTERSTITIAL_FREQUENCY] runs (respecting cooldown)
     * before continuing, or calls [onFinished] immediately if not due / not ready.
     */
    fun showInterstitialIfDue(activity: Activity?, onFinished: () -> Unit) {
        val now = System.currentTimeMillis()
        val dueByCount = gameOverCount > 0 && (gameOverCount % INTERSTITIAL_FREQUENCY == 0)
        val cooldownCleared = (now - lastInterstitialShownAtMs) >= INTERSTITIAL_COOLDOWN_MS

        if (activity == null || !dueByCount || !cooldownCleared || !_isInterstitialReady.value) {
            if (!_isInterstitialReady.value) preloadInterstitial()
            onFinished()
            return
        }

        _isInterstitialReady.value = false
        var completed = false
        fun finishOnce() {
            if (!completed) {
                completed = true
                mainHandler.post { onFinished() }
            }
        }

        UnityAds.show(
            activity,
            INTERSTITIAL_PLACEMENT_ID,
            UnityAdsShowOptions(),
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowStart(placementId: String?) {
                    SoundHelper.stopCrash()
                    SoundHelper.stopJump()
                    lastInterstitialShownAtMs = System.currentTimeMillis()
                }

                override fun onUnityAdsShowClick(placementId: String?) = Unit

                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    preloadInterstitial()
                    finishOnce()
                }

                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    Log.w(TAG, "Interstitial show failed ($error): $message")
                    preloadInterstitial()
                    finishOnce()
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onClosed: () -> Unit = {}
    ) {
        if (activity == null || !_isRewardedReady.value) {
            preloadRewarded()
            onClosed()
            return
        }

        _isRewardedReady.value = false
        UnityAds.show(
            activity,
            REWARDED_PLACEMENT_ID,
            UnityAdsShowOptions(),
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowStart(placementId: String?) {
                    SoundHelper.stopCrash()
                    SoundHelper.stopJump()
                }

                override fun onUnityAdsShowClick(placementId: String?) = Unit

                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    preloadRewarded()
                    mainHandler.post {
                        if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                            onRewardEarned()
                        }
                        onClosed()
                    }
                }

                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    Log.w(TAG, "Rewarded show failed ($error): $message")
                    preloadRewarded()
                    mainHandler.post { onClosed() }
                }
            }
        )
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
