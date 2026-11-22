package com.example.ui.components

import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ads.UnityAdsManager
import com.example.ads.findActivity
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

@Composable
fun UnityBannerAd(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isSdkInitialized by UnityAdsManager.isInitialized.collectAsState()
    var isBannerLoaded by remember { mutableStateOf(false) }

    if (activity == null || !isSdkInitialized) return

    val bannerView = remember(activity) {
        BannerView(
            activity,
            UnityAdsManager.BANNER_PLACEMENT_ID,
            UnityBannerSize(320, 50)
        ).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            listener = object : BannerView.IListener {
                override fun onBannerLoaded(bannerAdView: BannerView?) {
                    isBannerLoaded = true
                }

                override fun onBannerShown(bannerAdView: BannerView?) = Unit

                override fun onBannerClick(bannerAdView: BannerView?) = Unit

                override fun onBannerFailedToLoad(
                    bannerAdView: BannerView?,
                    errorInfo: BannerErrorInfo?
                ) {
                    isBannerLoaded = false
                    Log.w("UnityBannerAd", "Banner failed: ${errorInfo?.errorMessage}")
                }

                override fun onBannerLeftApplication(bannerAdView: BannerView?) = Unit
            }
            load()
        }
    }

    DisposableEffect(bannerView) {
        onDispose {
            try {
                bannerView.destroy()
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isBannerLoaded) 54.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { bannerView },
            modifier = Modifier.wrapContentWidth()
        )
    }
}
