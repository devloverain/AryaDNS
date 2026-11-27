package com.example.aryadns

import android.app.Activity

/**
 * AdManager has been disabled.
 */
class AdManager(private val activity: Activity) {
    fun showAd(onAdClosed: () -> Unit) {
        onAdClosed()
    }
}
