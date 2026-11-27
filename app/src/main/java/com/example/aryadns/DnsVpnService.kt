package com.example.aryadns

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DnsVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }

        val primaryDns = intent?.getStringExtra(EXTRA_PRIMARY_DNS) ?: "8.8.8.8"
        val secondaryDns = intent?.getStringExtra(EXTRA_SECONDARY_DNS) ?: "8.8.4.4"
        val providerName = intent?.getStringExtra(EXTRA_PROVIDER_NAME) ?: "Custom DNS"

        // If VPN is already running, we close the existing interface to update DNS settings
        if (vpnInterface != null) {
            try {
                vpnInterface?.close()
            } catch (e: Exception) {
                Log.e("DnsVpnService", "Error closing existing vpnInterface for update", e)
            }
            vpnInterface = null
        }

        startVpn(primaryDns, secondaryDns, providerName)
        return START_STICKY
    }

    private fun startVpn(primary: String, secondary: String, providerName: String) {
        try {
            val builder = Builder()
                .setSession("AryaDNS")
                .addAddress("10.0.0.1", 24)
                .addDnsServer(primary)
            
            if (secondary.isNotBlank()) {
                builder.addDnsServer(secondary)
            }

            vpnInterface = builder.establish()
            if (vpnInterface != null) {
                _isRunning.value = true
                showNotification(providerName)
                Log.d("DnsVpnService", "VPN established with DNS: $primary, $secondary")
            } else {
                Log.e("DnsVpnService", "Failed to establish VPN: establish() returned null")
                stopVpn()
            }
        } catch (e: Exception) {
            Log.e("DnsVpnService", "Failed to establish VPN", e)
            stopVpn()
        }
    }

    private fun showNotification(providerName: String) {
        val stopIntent = Intent(this, DnsVpnService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val mainIntent = Intent(this, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            this, 0, mainIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val greenColor = Color.rgb(92, 203, 97)
        val redColor = Color.rgb(229, 57, 53)

        // Fetching translated strings from resources
        val activeStr = getString(R.string.active)
        val connectedToFormat = getString(R.string.connected_to)
        val disconnectStr = getString(R.string.disconnect)
        val titleFormat = getString(R.string.notification_title)
        
        val titleStr = String.format(titleFormat, activeStr)
        
        // Use RLM (U+200F) to suggest Right-to-Left alignment for the text views
        val isFarsi = titleStr.any { it in '\u0600'..'\u06FF' }
        val rlm = "\u200F"
        val finalTitleStr = if (isFarsi) "$rlm$titleStr" else titleStr

        val title = SpannableString(finalTitleStr)
        val activeIdx = finalTitleStr.indexOf(activeStr)
        if (activeIdx != -1) {
            title.setSpan(
                ForegroundColorSpan(greenColor),
                activeIdx,
                activeIdx + activeStr.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        val contentText = String.format(connectedToFormat, providerName)
        val finalContentText = if (isFarsi) "$rlm$contentText" else contentText
        val content = SpannableString(finalContentText)
        val providerIdx = finalContentText.indexOf(providerName)
        if (providerIdx != -1) {
            content.setSpan(
                ForegroundColorSpan(greenColor),
                providerIdx,
                providerIdx + providerName.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        val actionTitleStr = if (isFarsi) "$rlm$disconnectStr" else disconnectStr
        val actionTitle = SpannableString(actionTitleStr)
        actionTitle.setSpan(
            ForegroundColorSpan(redColor),
            0,
            actionTitle.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        val largeIcon = BitmapFactory.decodeResource(resources, R.drawable.icon)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) 
            .setLargeIcon(largeIcon) 
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setContentIntent(mainPendingIntent)
            .addAction(0, actionTitle, stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setColor(Color.rgb(18, 18, 18)) 
            .setColorized(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "DNS Service Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows DNS VPN service status and controls"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun stopVpn() {
        try {
            vpnInterface?.close()
        } catch (e: Exception) {
            Log.e("DnsVpnService", "Error closing vpnInterface", e)
        }
        vpnInterface = null
        _isRunning.value = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.example.aryadns.STOP"
        const val EXTRA_PRIMARY_DNS = "primary_dns"
        const val EXTRA_SECONDARY_DNS = "secondary_dns"
        const val EXTRA_PROVIDER_NAME = "provider_name"
        private const val CHANNEL_ID = "dns_service_channel"
        private const val NOTIFICATION_ID = 1

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning
    }
}
