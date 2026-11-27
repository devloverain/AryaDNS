package com.example.aryadns

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * RatingManager handles Cafe Bazaar app reviews/ratings.
 * Currently disabled for GitHub release.
 */
class RatingManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("rating_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_APP_OPEN_COUNT = "app_open_count"
        private const val KEY_FIRST_OPEN_DATE = "first_launch_date"
        private const val KEY_DAYS_USED_COUNT = "days_used_count"
        private const val KEY_LAST_USAGE_DATE = "last_usage_date"
        private const val KEY_DNS_SUCCESS_COUNT = "dns_success_count"
        private const val KEY_SPEED_TEST_COUNT = "speed_test_count"
        private const val KEY_RATING_COMPLETED = "rating_completed"
        private const val KEY_RATING_DECLINED_DATE = "rating_declined_date"
        private const val KEY_LAST_PROMPT_DATE = "last_prompt_date"
        private const val KEY_PROMPT_COUNT_SINCE_DELAY = "prompt_count_since_delay"
    }

    fun incrementAppOpen() {
        // Disabled for GitHub release
        /*
        val count = prefs.getInt(KEY_APP_OPEN_COUNT, 0) + 1
        val sinceDelay = prefs.getInt(KEY_PROMPT_COUNT_SINCE_DELAY, 0) + 1
        prefs.edit().putInt(KEY_APP_OPEN_COUNT, count).putInt(KEY_PROMPT_COUNT_SINCE_DELAY, sinceDelay).apply()
        trackDayUsage()
        */
    }

    private fun trackDayUsage() {
        val lastDate = prefs.getLong(KEY_LAST_USAGE_DATE, 0)
        val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        val lastDay = lastDate / (1000 * 60 * 60 * 24)

        if (today > lastDay) {
            val daysCount = prefs.getInt(KEY_DAYS_USED_COUNT, 0) + 1
            prefs.edit().putInt(KEY_DAYS_USED_COUNT, daysCount).putLong(KEY_LAST_USAGE_DATE, today * 1000 * 60 * 60 * 24).apply()
        }
    }

    fun incrementDnsSuccess() {
        // Disabled for GitHub release
    }

    fun incrementSpeedTest() {
        // Disabled for GitHub release
    }

    fun shouldShowRating(): Boolean {
        // Rating system disabled for GitHub release
        return false
    }

    fun onRatingClicked() {
        prefs.edit().putBoolean(KEY_RATING_COMPLETED, true).apply()
        // openBazaar()
    }

    fun onLaterClicked() {
        prefs.edit()
            .putLong(KEY_LAST_PROMPT_DATE, System.currentTimeMillis())
            .putInt(KEY_PROMPT_COUNT_SINCE_DELAY, 0)
            .apply()
    }

    fun onDeclinedClicked() {
        prefs.edit()
            .putLong(KEY_RATING_DECLINED_DATE, System.currentTimeMillis())
            .apply()
    }

    private fun openBazaar() {
        // Bazaar redirection disabled for GitHub release
        /*
        val packageName = context.packageName
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("bazaar://details?id=$packageName&show_review=true")
                setPackage("com.farsitel.bazaar")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("bazaar://details?id=$packageName&show_review=true")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e2: Exception) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://cafebazaar.ir/app/$packageName")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
        */
    }
}
