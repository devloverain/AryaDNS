package com.example.aryadns.model

import androidx.compose.ui.graphics.Color
import com.example.aryadns.ui.theme.GreenAccent

data class DnsProvider(
    val id: String,
    val name: String,
    val primaryIp: String,
    val secondaryIp: String,
    val latency: Int = 0,
    val latencyColor: Color = GreenAccent,
    val isPremium: Boolean = false
)
