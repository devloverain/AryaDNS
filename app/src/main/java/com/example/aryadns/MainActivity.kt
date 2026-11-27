package com.example.aryadns

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aryadns.ui.*
import com.example.aryadns.ui.theme.AryaDNSTheme

class MainActivity : AppCompatActivity() {

    private lateinit var billingManager: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkNotificationPermission()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            LaunchedEffect(Unit) {
                // Billing system disabled for GitHub release
                // billingManager = BillingManager(this@MainActivity, viewModel)
                // billingManager.connect()
            }

            var showPremiumUpsell by remember { mutableStateOf(false) }

            AryaDNSTheme {
                if (uiState.showPremiumCongrats) {
                    PremiumCongratsDialog(
                        onDismiss = { viewModel.dismissPremiumCongrats() }
                    )
                }

                if (showPremiumUpsell) {
                    PremiumUpsellDialog(
                        onDismiss = { showPremiumUpsell = false },
                        onPurchase = {
                            showPremiumUpsell = false
                            // billingManager.purchasePremium(this@MainActivity) // Billing disabled for GitHub
                        }
                    )
                }

                MainScreen(viewModel, onUpgradeClick = {
                    showPremiumUpsell = true
                })
            }
        }
    }

    override fun onDestroy() {
        // Billing system disabled for GitHub release
        // if (::billingManager.isInitialized) {
        //     billingManager.disconnect()
        // }
        super.onDestroy()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel, onUpgradeClick: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("home") }
    var showManageDialog by remember { mutableStateOf(false) }

    val vpnLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startDnsService(context as Activity, viewModel)
        } else {
            viewModel.toggleDns(false)
        }
    }

    val toggleVpn: (Boolean) -> Unit = { active ->
        if (active) {
            val intent = VpnService.prepare(context)
            if (intent != null) {
                vpnLauncher.launch(intent)
            } else {
                startDnsService(context as Activity, viewModel)
            }
        } else {
            stopDnsService(context)
            viewModel.toggleDns(false)
        }
    }

    if (showManageDialog) {
        ManageDnsDialog(
            providers = uiState.providers,
            selectedProviderId = uiState.selectedProviderId,
            isPremiumUser = uiState.isPremium,
            onSelect = { provider ->
                viewModel.selectProvider(provider.id)
                if (uiState.isActive) {
                    startDnsService(context as Activity, viewModel)
                }
            },
            onAdd = { name, p, s -> viewModel.addDnsProvider(name, p, s) },
            onDelete = { viewModel.deleteDnsProvider(it) },
            onUpgradeClick = onUpgradeClick,
            onDismiss = { showManageDialog = false }
        )
    }

    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides
            if (uiState.language == "fa") androidx.compose.ui.unit.LayoutDirection.Rtl
            else androidx.compose.ui.unit.LayoutDirection.Ltr
    ) {
        AuroraBackground {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                when (selectedTab) {
                    "home" -> {
                        val selectedProvider = uiState.providers.find { it.id == uiState.selectedProviderId }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 96.dp)
                        ) {
                            item {
                                AryaTopBar(
                                    isActive = uiState.isActive,
                                    isPremium = uiState.isPremium,
                                    onUpgradeClick = onUpgradeClick
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                PowerCoreOrb(
                                    isActive = uiState.isActive,
                                    onToggle = toggleVpn
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                LiveTrafficStrip(
                                    isActive = uiState.isActive,
                                    rxKbps = uiState.rxKbps,
                                    txKbps = uiState.txKbps,
                                    pingMs = selectedProvider?.latency ?: 0
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(18.dp))
                                QuickServersGrid(
                                    providers = uiState.providers,
                                    selectedProviderId = uiState.selectedProviderId,
                                    isPremiumUser = uiState.isPremium,
                                    onSelect = { provider ->
                                        viewModel.selectProvider(provider.id)
                                        if (uiState.isActive) {
                                            startDnsService(context as Activity, viewModel)
                                        }
                                    },
                                    onUpgradeClick = onUpgradeClick,
                                    onManageClick = { showManageDialog = true }
                                )
                            }
                        }
                    }
                    "speed" -> {
                        SpeedScreen(
                            ping = uiState.currentPing,
                            downloadSpeed = uiState.downloadSpeed,
                            uploadSpeed = uiState.uploadSpeed,
                            stage = uiState.speedTestStage,
                            isTesting = uiState.isTestingSpeed,
                            onStartTest = { viewModel.runSpeedTest() },
                            selectedServer = uiState.speedTestServer,
                            onServerSelected = { viewModel.setSpeedTestServer(it) },
                            lastResult = uiState.lastTestResult,
                            jitter = uiState.jitter,
                            packetLoss = uiState.packetLoss,
                            speedSamples = uiState.speedSamples
                        )
                    }
                    "tools" -> {
                        ToolsScreen(
                            isPremium = uiState.isPremium,
                            onUpgradeClick = onUpgradeClick,
                            networkType = uiState.networkType,
                            externalIp = uiState.externalIp,
                            flushStatus = uiState.flushDnsStatus,
                            onFlushDns = { viewModel.flushDns() },
                            providers = uiState.providers,
                            onDeleteProvider = { viewModel.deleteDnsProvider(it) },
                            onUpdateProvider = { id, n, p, s ->
                                viewModel.updateDnsProvider(id, n, p, s)
                                if (uiState.isActive && uiState.selectedProviderId == id) {
                                    startDnsService(context as Activity, viewModel)
                                }
                            },
                            pingHistory = uiState.pingHistory,
                            packetLoss = uiState.packetLoss
                        )
                    }
                    "settings" -> {
                        SettingsScreen(
                            isPremium = uiState.isPremium,
                            onUpgradeClick = onUpgradeClick,
                            currentLanguage = uiState.language,
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onBatteryOptimizeClick = {
                                requestIgnoreBatteryOptimizations(context)
                            }
                        )
                    }
                }

                AryaFloatingBottomNav(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                )
            }
        }
    }
}

private fun requestIgnoreBatteryOptimizations(context: android.content.Context) {
    try {
        val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = android.net.Uri.parse("package:${context.packageName}")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        val intent = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        context.startActivity(intent)
    }
}

private fun startDnsService(activity: Activity, viewModel: MainViewModel) {
    val provider = viewModel.getSelectedDnsProvider()
    val (primary, secondary) = viewModel.getSelectedDns()
    val intent = Intent(activity, DnsVpnService::class.java).apply {
        putExtra(DnsVpnService.EXTRA_PRIMARY_DNS, primary)
        putExtra(DnsVpnService.EXTRA_SECONDARY_DNS, secondary)
        putExtra(DnsVpnService.EXTRA_PROVIDER_NAME, provider?.name ?: "Custom")
    }
    activity.startService(intent)
    viewModel.toggleDns(true)
}

private fun stopDnsService(activity: android.content.Context) {
    val intent = Intent(activity, DnsVpnService::class.java).apply {
        action = DnsVpnService.ACTION_STOP
    }
    activity.startService(intent)
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun MainScreenPreview() {
    AryaDNSTheme {
        // Preview
    }
}
