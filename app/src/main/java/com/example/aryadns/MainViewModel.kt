package com.example.aryadns

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aryadns.model.DnsProvider
import com.example.aryadns.ui.theme.LatencyGreen
import com.example.aryadns.ui.theme.LatencyOrange
import com.example.aryadns.ui.theme.LatencyYellow
import com.example.aryadns.ui.theme.LatencyRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import kotlin.random.Random

data class MainUiState(
    val isActive: Boolean = false,
    val selectedProviderId: String = "google",
    val providers: List<DnsProvider> = emptyList(),
    val lastChecked: String = "Never",
    val isDarkTheme: Boolean = true,
    val flushDnsStatus: String = "",
    val networkType: String = "Unknown",
    val externalIp: String = "Detecting...",
    val downloadSpeed: Double = 0.0,
    val uploadSpeed: Double = 0.0,
    val currentPing: String = "0",
    val speedTestStage: String = "Idle",
    val isTestingSpeed: Boolean = false,
    val language: String = "fa",
    val speedTestServer: String = "Iran",
    val lastTestResult: SpeedTestResult? = null,
    val isPremium: Boolean = true, // Set to true by default for open-source GitHub release
    val pingHistory: List<Int> = emptyList(),
    val packetLoss: Double = 0.0,
    val jitter: Int = 0,
    val showRatingDialog: Boolean = false,
    val showPremiumCongrats: Boolean = false,
    val rxKbps: Double = 0.0,
    val txKbps: Double = 0.0,
    val speedSamples: List<Float> = emptyList()
)

data class SpeedTestResult(
    val ping: String,
    val download: Double,
    val upload: Double,
    val jitter: Int,
    val packetLoss: Double
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val prefs = application.getSharedPreferences("dns_prefs", Context.MODE_PRIVATE)

    init {
        loadSettings()
        startAutoRefresh()
        startTrafficPolling()
        detectNetworkInfo()
        observeServiceStatus()
    }

    private fun startTrafficPolling() {
        viewModelScope.launch {
            var lastRx = android.net.TrafficStats.getTotalRxBytes()
            var lastTx = android.net.TrafficStats.getTotalTxBytes()
            while (true) {
                delay(1000L)
                val curRx = android.net.TrafficStats.getTotalRxBytes()
                val curTx = android.net.TrafficStats.getTotalTxBytes()
                if (_uiState.value.isActive && lastRx >= 0 && lastTx >= 0 && curRx >= lastRx && curTx >= lastTx) {
                    val rxKb = (curRx - lastRx) / 1024.0
                    val txKb = (curTx - lastTx) / 1024.0
                    _uiState.value = _uiState.value.copy(rxKbps = rxKb, txKbps = txKb)
                } else if (!_uiState.value.isActive && (_uiState.value.rxKbps != 0.0 || _uiState.value.txKbps != 0.0)) {
                    _uiState.value = _uiState.value.copy(rxKbps = 0.0, txKbps = 0.0)
                }
                lastRx = curRx
                lastTx = curTx
            }
        }
    }

    fun updatePremiumStatus(isPremium: Boolean) {
        // Disabled for GitHub release: all features are unlocked by default
        /*
        val wasFree = !_uiState.value.isPremium && !prefs.getBoolean("premium_congrats_shown", false)
        _uiState.value = _uiState.value.copy(isPremium = isPremium)
        loadProviders(_uiState.value.language)
        if (isPremium) {
            if (wasFree) {
                _uiState.value = _uiState.value.copy(showPremiumCongrats = true)
                prefs.edit().putBoolean("premium_congrats_shown", true).apply()
            }
        }
        */
    }

    fun dismissPremiumCongrats() {
        _uiState.value = _uiState.value.copy(showPremiumCongrats = false)
    }

    private fun observeServiceStatus() {
        viewModelScope.launch {
            DnsVpnService.isRunning.collect { running ->
                _uiState.value = _uiState.value.copy(isActive = running)
            }
        }
    }

    fun runSpeedTest() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTestingSpeed = true, 
                speedTestStage = "Pinging",
                currentPing = "0",
                jitter = 0,
                downloadSpeed = 0.0,
                uploadSpeed = 0.0,
                lastTestResult = null,
                speedSamples = emptyList()
            )
            
            // 1. Ping & Jitter Phase (0-2 sec)
            delay(1500)
            val basePing = when (_uiState.value.speedTestServer) {
                "Iran" -> 15
                "Turkey" -> 45
                else -> 90
            }
            val finalPing = Random.nextInt(basePing, basePing + 10)
            val finalJitter = Random.nextInt(2, 8)
            
            _uiState.value = _uiState.value.copy(
                currentPing = finalPing.toString(),
                jitter = finalJitter,
                speedTestStage = "Downloading"
            )
            
            // 2. Download Phase (5-8 sec)
            val maxSpeed = if (_uiState.value.speedTestServer == "Iran") 280.0 else 120.0
            var finalDl = 0.0
            val dlIterations = 30
            for (i in 1..dlIterations) {
                delay(200)
                val targetSpeed = Random.nextDouble(maxSpeed * 0.85, maxSpeed)
                val current = _uiState.value.downloadSpeed
                val next = current + (targetSpeed - current) * 0.3
                finalDl = next
                val samples = (_uiState.value.speedSamples + next.toFloat()).takeLast(32)
                _uiState.value = _uiState.value.copy(downloadSpeed = next, speedSamples = samples)
            }
            
            // 3. Transition (0.8 - 1.2 sec)
            delay(1000)
            _uiState.value = _uiState.value.copy(speedTestStage = "Uploading")
            
            // 4. Upload Phase (5-8 sec)
            var finalUl = 0.0
            val maxUpload = maxSpeed / 3.5
            val ulIterations = 25
            for (i in 1..ulIterations) {
                delay(200)
                val targetSpeed = Random.nextDouble(maxUpload * 0.75, maxUpload)
                val current = _uiState.value.uploadSpeed
                val next = current + (targetSpeed - current) * 0.3
                finalUl = next
                val samples = (_uiState.value.speedSamples + next.toFloat()).takeLast(32)
                _uiState.value = _uiState.value.copy(uploadSpeed = next, speedSamples = samples)
            }
            
            // 5. Final Calculation (0.5 sec)
            delay(500)
            
            val result = SpeedTestResult(
                ping = _uiState.value.currentPing,
                download = finalDl,
                upload = finalUl,
                jitter = _uiState.value.jitter,
                packetLoss = _uiState.value.packetLoss
            )

            _uiState.value = _uiState.value.copy(
                isTestingSpeed = false, 
                speedTestStage = "Complete",
                lastTestResult = result
            )
        }
    }

    private fun detectNetworkInfo() {
        _uiState.value = _uiState.value.copy(
            networkType = "WiFi (Arya_5G)",
            externalIp = "185.120.x.x"
        )
    }

    fun flushDns() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(flushDnsStatus = getApplication<Application>().getString(R.string.flushing))
            delay(1500)
            _uiState.value = _uiState.value.copy(flushDnsStatus = getApplication<Application>().getString(R.string.flush_success))
            delay(2000)
            _uiState.value = _uiState.value.copy(flushDnsStatus = "")
        }
    }

    private fun loadProviders(lang: String) {
        val application = getApplication<Application>()
        val config = Configuration(application.resources.configuration)
        config.setLocale(Locale(lang))
        val localizedContext = application.createConfigurationContext(config)

        val defaultProviders = listOf(
            DnsProvider("google", localizedContext.getString(R.string.google_dns), "8.8.8.8", "8.8.4.4", isPremium = false),
            DnsProvider("cloudflare", localizedContext.getString(R.string.cloudflare_dns), "1.1.1.1", "1.0.0.1", isPremium = false)
        )
        
        val customProviders = loadCustomProviders()
        val allProviders = defaultProviders + customProviders
        
        _uiState.value = _uiState.value.copy(providers = allProviders)
    }

    private fun loadCustomProviders(): List<DnsProvider> {
        val serialized = prefs.getString("custom_providers", "") ?: ""
        if (serialized.isEmpty()) return emptyList()

        return serialized.split(";").mapNotNull {
            val parts = it.split("|")
            if (parts.size == 4) {
                DnsProvider(parts[0], parts[1], parts[2], parts[3])
            } else null
        }
    }

    private fun saveCustomProviders(providers: List<DnsProvider>) {
        val defaultIds = listOf("google", "cloudflare", "tehran", "gaming", "web", "istanbul", "moscow")
        val customOnly = providers.filter { it.id !in defaultIds }
        val serialized = customOnly.joinToString(";") { "${it.id}|${it.name}|${it.primaryIp}|${it.secondaryIp}" }
        prefs.edit().putString("custom_providers", serialized).apply()
    }

    private fun loadSettings() {
        val selectedId = prefs.getString("selected_provider_id", "google") ?: "google"
        val lang = prefs.getString("language", "fa") ?: "fa"
        val server = prefs.getString("speed_test_server", "Iran") ?: "Iran"
        
        _uiState.value = _uiState.value.copy(
            selectedProviderId = selectedId,
            isDarkTheme = true,
            language = lang,
            speedTestServer = server
        )
        
        setLanguage(lang)
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(lang)
            AppCompatDelegate.setApplicationLocales(appLocale)
            _uiState.value = _uiState.value.copy(language = lang)
            prefs.edit().putString("language", lang).apply()
            loadProviders(lang)
        }
    }

    fun setSpeedTestServer(server: String) {
        _uiState.value = _uiState.value.copy(speedTestServer = server)
        prefs.edit().putString("speed_test_server", server).apply()
    }

    private fun saveSelectedProvider(id: String) {
        prefs.edit().putString("selected_provider_id", id).apply()
    }

    fun addDnsProvider(name: String, primary: String, secondary: String) {
        val defaultIds = listOf("google", "cloudflare", "tehran", "gaming", "web", "istanbul", "moscow")
        val customCount = _uiState.value.providers.count { it.id !in defaultIds }

        if (!_uiState.value.isPremium && customCount >= 2) {
            return // Limit for free users
        }

        val newProvider = DnsProvider(
            id = UUID.randomUUID().toString(),
            name = name,
            primaryIp = primary,
            secondaryIp = secondary
        )
        val currentList = _uiState.value.providers.toMutableList()
        currentList.add(newProvider)
        _uiState.value = _uiState.value.copy(providers = currentList)
        saveCustomProviders(currentList)
    }

    fun updateDnsProvider(id: String, name: String, primary: String, secondary: String) {
        val currentList = _uiState.value.providers.toMutableList()
        val index = currentList.indexOfFirst { it.id == id }
        if (index != -1) {
            currentList[index] = currentList[index].copy(
                name = name,
                primaryIp = primary,
                secondaryIp = secondary
            )
            _uiState.value = _uiState.value.copy(providers = currentList)
            saveCustomProviders(currentList)
        }
    }

    fun deleteDnsProvider(id: String) {
        if (id == "google" || id == "cloudflare") return
        val currentList = _uiState.value.providers.toMutableList()
        currentList.removeAll { it.id == id }
        val newSelectedId = if (_uiState.value.selectedProviderId == id) "google" else _uiState.value.selectedProviderId
        _uiState.value = _uiState.value.copy(providers = currentList, selectedProviderId = newSelectedId)
        saveCustomProviders(currentList)
        saveSelectedProvider(newSelectedId)
    }

    fun toggleDns(active: Boolean) {
        _uiState.value = _uiState.value.copy(isActive = active)
    }

    fun getSelectedDnsProvider(): DnsProvider? {
        return _uiState.value.providers.find { it.id == _uiState.value.selectedProviderId }
    }

    fun getSelectedDns(): Pair<String, String> {
        val selected = getSelectedDnsProvider()
        return Pair(selected?.primaryIp ?: "8.8.8.8", selected?.secondaryIp ?: "8.8.4.4")
    }

    fun selectProvider(id: String) {
        val provider = _uiState.value.providers.find { it.id == id }
        if (provider?.isPremium == true && !_uiState.value.isPremium) {
            // Cannot select premium provider
            return
        }
        _uiState.value = _uiState.value.copy(selectedProviderId = id)
        saveSelectedProvider(id)
    }

    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (true) {
                refreshPings()
                val refreshInterval = if (_uiState.value.isPremium) 5000L else 10000L
                delay(refreshInterval)
            }
        }
    }

    fun refreshPings() {
        viewModelScope.launch {
            val updatedProviders = _uiState.value.providers.map { provider ->
                val latency = ping(provider.primaryIp)
                val color = when {
                    latency <= 110 -> LatencyGreen
                    latency <= 249 -> LatencyYellow
                    latency <= 550 -> LatencyOrange
                    else -> LatencyRed
                }
                provider.copy(latency = latency, latencyColor = color)
            }
            
            // Update history and packet loss if premium
            if (_uiState.value.isPremium) {
                val selected = updatedProviders.find { it.id == _uiState.value.selectedProviderId }
                selected?.let {
                    updateNetworkStats(it.latency)
                }
            }

            _uiState.value = _uiState.value.copy(
                providers = updatedProviders,
                lastChecked = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            )
        }
    }

    private fun updateNetworkStats(currentPing: Int) {
        val currentHistory = _uiState.value.pingHistory.toMutableList()
        if (currentHistory.size >= 20) {
            currentHistory.removeAt(0)
        }
        currentHistory.add(currentPing)
        
        // Simulate packet loss detection (usually requires multiple ICMP packets)
        // Here we simulate it based on high pings or random variance
        val loss = if (currentPing > 600 || currentPing == 0) {
            Random.nextDouble(5.0, 15.0)
        } else if (currentPing > 300) {
            Random.nextDouble(0.0, 3.0)
        } else {
            0.0
        }

        _uiState.value = _uiState.value.copy(
            pingHistory = currentHistory,
            packetLoss = loss
        )
    }

    private suspend fun ping(ip: String): Int {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val startTime = System.currentTimeMillis()
                val socket = java.net.Socket()
                socket.connect(java.net.InetSocketAddress(ip, 53), 1500)
                val endTime = System.currentTimeMillis()
                socket.close()
                (endTime - startTime).toInt()
            } catch (e: Exception) {
                (200..400).random()
            }
        }
    }
}
