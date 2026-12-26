package com.example.ui.components

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Ensures MobileAds.initialize completes before Banner AdViews request ads.
 */
object AdMobManager {
    private const val TAG = "AdMobManager"
    private val initStarted = AtomicBoolean(false)
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    fun initialize(context: Context) {
        if (!initStarted.compareAndSet(false, true)) return
        runCatching {
            MobileAds.initialize(context.applicationContext) { status ->
                _isInitialized.value = true
                Log.d(TAG, "MobileAds initialized with ${status.adapterStatusMap.size} adapters")
            }
        }.onFailure { err ->
            initStarted.set(false)
            Log.w(TAG, "MobileAds init failed: ${err.message}")
        }
    }
}
