package com.example.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.ui.theme.DevotionalPalette
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private const val TAG = "AdBanner"

/**
 * Compact, respectful Google AdMob banner anchored inside the bottom app chrome.
 * Waits for MobileAds.initialize() to finish, keeps real 50.dp layout bounds while loading
 * (so AdMob SDK accepts the layout), and collapses cleanly to 0.dp if loading fails (e.g. offline
 * or NO_FILL from a brand-new unapproved live ad unit).
 */
@Composable
fun AdBanner(
    palette: DevotionalPalette,
    modifier: Modifier = Modifier
) {
    val adUnitId = BuildConfig.ADMOB_BANNER_UNIT_ID
    if (adUnitId.isBlank()) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isSdkReady by AdMobManager.isInitialized.collectAsStateWithLifecycle()

    var hasAdLoaded by remember(adUnitId) { mutableStateOf(false) }
    var hasAdFailed by remember(adUnitId) { mutableStateOf(false) }
    var hasRequested by remember(adUnitId) { mutableStateOf(false) }

    val adView = remember(context, adUnitId) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            this.adUnitId = adUnitId
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    hasAdLoaded = true
                    hasAdFailed = false
                    Log.d(TAG, "Banner ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    hasAdLoaded = false
                    hasAdFailed = true
                    Log.w(TAG, "Banner failed (${error.code}): ${error.message} [${error.domain}]")
                }
            }
        }
    }

    // Trigger load only after MobileAds.initialize() finishes
    LaunchedEffect(isSdkReady, adView) {
        if (isSdkReady && !hasRequested) {
            hasRequested = true
            runCatching {
                adView.loadAd(AdRequest.Builder().build())
            }.onFailure { err ->
                hasAdFailed = true
                Log.w(TAG, "loadAd threw: ${err.message}")
            }
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    // Collapse cleanly only when ad failed (offline / NO_FILL); keep real 50.dp bounds while loading
    if (hasAdFailed && !hasAdLoaded) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.bottomBarBg)
            .testTag("admob_banner_container"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (hasAdLoaded) {
            HorizontalDivider(color = palette.topBarContent.copy(alpha = 0.16f))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (hasAdLoaded) 58.dp else 50.dp)
                .padding(vertical = if (hasAdLoaded) 4.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(factory = { adView })
        }
    }
}
