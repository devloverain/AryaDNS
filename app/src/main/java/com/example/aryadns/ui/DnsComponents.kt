package com.example.aryadns.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.aryadns.R
import com.example.aryadns.model.DnsProvider
import com.example.aryadns.ui.theme.*
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import com.example.aryadns.SpeedTestResult

@Composable
fun AryaTopBar(isPremium: Boolean, onUpgradeClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.dns_changer),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = GrayText
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onUpgradeClick) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Premium",
                    tint = if (isPremium) GreenAccent else Color(0xFFFFD700),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Menu",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun StatusCard(isActive: Boolean, onToggle: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.dp, if (isActive) GreenAccent else GrayText, CircleShape)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (isActive) GreenAccent else GrayText
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (isActive) stringResource(R.string.dns_active) else stringResource(R.string.dns_inactive),
                        color = if (isActive) GreenAccent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = if (isActive) stringResource(R.string.using_selected_dns) else stringResource(R.string.tap_to_activate),
                        color = GrayText,
                        fontSize = 14.sp
                    )
                }
            }
            Switch(
                checked = isActive,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = White,
                    checkedTrackColor = GreenAccent,
                    uncheckedThumbColor = GrayText,
                    uncheckedTrackColor = DarkSurface
                )
            )
        }
    }
}

@Composable
fun DnsProviderItem(
    provider: DnsProvider, 
    isSelected: Boolean, 
    isPremiumUser: Boolean,
    onSelect: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    val isLocked = provider.isPremium && !isPremiumUser

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (isLocked) onUpgradeClick() else onSelect()
            }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLocked) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked",
                tint = GrayText,
                modifier = Modifier.padding(12.dp).size(20.dp)
            )
        } else {
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = GreenAccent,
                    unselectedColor = GrayText
                )
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = provider.name,
                    color = if (isSelected) GreenAccent else if (isLocked) GrayText else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (provider.isPremium) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Premium",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Text(
                text = "${provider.primaryIp}, ${provider.secondaryIp}",
                color = GrayText.copy(alpha = if (isLocked) 0.5f else 1f),
                fontSize = 12.sp
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .background(CardBackground, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${provider.latency} ms",
                    color = provider.latencyColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.SignalCellularAlt,
                contentDescription = null,
                tint = provider.latencyColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun CustomDnsSection(isPremium: Boolean, onSave: (String, String, String) -> Unit, onUpgradeClick: () -> Unit) {
    var nameState by remember { mutableStateOf("") }
    var primaryState by remember { mutableStateOf("") }
    var secondaryState by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.add_provider),
                    color = GreenAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (!isPremium) {
                    Text(
                        text = stringResource(R.string.custom_limit, 2),
                        color = GrayText,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = nameState,
                onValueChange = { nameState = it },
                label = { Text(stringResource(R.string.provider_name), color = GreenAccent) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenAccent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = primaryState,
                onValueChange = { primaryState = it },
                label = { Text(stringResource(R.string.primary_dns), color = GreenAccent) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenAccent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = secondaryState,
                onValueChange = { secondaryState = it },
                label = { Text(stringResource(R.string.secondary_dns), color = GreenAccent) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenAccent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (nameState.isNotBlank() && primaryState.isNotBlank()) {
                        onSave(nameState, primaryState, secondaryState)
                        nameState = ""
                        primaryState = ""
                        secondaryState = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.save_dns), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PingResultsSection(providers: List<DnsProvider>, lastChecked: String, onRefresh: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = GreenAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.ping_results), color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onRefresh() }
            ) {
                Text(stringResource(R.string.last_checked, lastChecked), color = GrayText, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Refresh, contentDescription = null, tint = GrayText, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(providers.size) { index ->
                val provider = providers[index]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(provider.name, color = GrayText, fontSize = 10.sp)
                    Text(provider.primaryIp, color = GrayText, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${provider.latency} ms", color = provider.latencyColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SpeedScreen(
    ping: String,
    downloadSpeed: Double,
    uploadSpeed: Double,
    stage: String,
    isTesting: Boolean,
    onStartTest: () -> Unit,
    selectedServer: String,
    onServerSelected: (String) -> Unit,
    lastResult: SpeedTestResult? = null,
    jitter: Int = 0,
    packetLoss: Double = 0.0,
    speedSamples: List<Float> = emptyList()
) {
    val isIdle = stage == "Idle"
    val isComplete = stage == "Complete"
    var showServerDialog by remember { mutableStateOf(false) }

    val serverLabel = when (selectedServer) {
        "Iran" -> stringResource(R.string.iran) + " • Arya Edge"
        "Turkey" -> stringResource(R.string.turkey) + " • Istanbul"
        else -> stringResource(R.string.google) + " • Global"
    }

    if (showServerDialog) {
        SpeedServerPickerDialog(
            selectedServer = selectedServer,
            onSelect = {
                onServerSelected(it)
                showServerDialog = false
            },
            onDismiss = { showServerDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 92.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.speed_test),
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = serverLabel,
                    color = AryaMint,
                    fontSize = 12.sp,
                    modifier = if (!isTesting) Modifier.clickable { showServerDialog = true } else Modifier
                )
            }
            if (!isTesting) {
                Surface(
                    modifier = Modifier.clickable { showServerDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = AryaEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.speed_test_server),
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (isIdle) {
                EmeraldGoOrb(onClick = onStartTest)
            }

            if (isTesting) {
                val currentValue = when (stage) {
                    "Pinging" -> (ping.toFloatOrNull() ?: 16f)
                    "Uploading" -> uploadSpeed.toFloat()
                    else -> downloadSpeed.toFloat()
                }
                val maxScale = when (stage) {
                    "Pinging" -> 100f
                    "Uploading" -> 120f
                    else -> 300f
                }
                val gaugeColor = when (stage) {
                    "Pinging" -> AryaMint
                    "Uploading" -> AryaTeal
                    else -> AryaEmerald
                }
                val stageTitle = when (stage) {
                    "Pinging" -> stringResource(R.string.latency_label)
                    "Downloading" -> stringResource(R.string.download)
                    "Uploading" -> stringResource(R.string.upload)
                    else -> stringResource(R.string.speed_test)
                }
                val unitLabel = if (stage == "Pinging") stringResource(R.string.ms_unit) else stringResource(R.string.mbps)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    RadialTickSpeedGauge(
                        value = currentValue,
                        maxValue = maxScale,
                        gaugeColor = gaugeColor,
                        label = stageTitle,
                        unit = unitLabel,
                        isInteger = stage == "Pinging"
                    )

                    ThroughputWaveformCard(
                        samples = speedSamples,
                        waveColor = gaugeColor,
                        ping = ping,
                        packetLoss = packetLoss
                    )
                }
            }

            if (isComplete) {
                lastResult?.let {
                    BenchmarkResultCard(result = it, onTestAgain = onStartTest)
                }
            }
        }

        // Visible Server Locations Selector Bar
        if (!isTesting) {
            val servers = listOf(
                "Iran" to stringResource(R.string.iran),
                "Turkey" to stringResource(R.string.turkey),
                "Google" to stringResource(R.string.google)
            )
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.select_server),
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        servers.forEach { (id, name) ->
                            val isSelected = selectedServer == id
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 12.dp,
                                isActive = isSelected,
                                onClick = { onServerSelected(id) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(if (isSelected) AryaEmerald else TextMuted, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = name,
                                        color = if (isSelected) AryaEmerald else TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmeraldGoOrb(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "go_orb")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "go_pulse"
    )

    Box(
        modifier = Modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AryaEmerald.copy(alpha = 0.24f), Color.Transparent),
                    radius = size.minDimension / 2f
                )
            )
            drawCircle(
                color = Color(0xFF18482E),
                radius = 96.dp.toPx(),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        Box(
            modifier = Modifier
                .size(164.dp)
                .scale(pulse)
                .clip(CircleShape)
                .background(Color(0xFF0A2E1C))
                .border(2.5.dp, AryaEmerald, CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.go),
                    color = AryaEmerald,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.start_benchmark),
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
fun RadialTickSpeedGauge(
    value: Float,
    maxValue: Float,
    gaugeColor: Color,
    label: String,
    unit: String,
    isInteger: Boolean = false
) {
    val animatedVal by animateFloatAsState(
        targetValue = value,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 70f),
        label = "gauge_val"
    )
    val frac = (animatedVal / maxValue).coerceIn(0f, 1f)

    Box(
        modifier = Modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension / 2f - 18.dp.toPx()

            // 25 radial tick marks around 270 deg
            val ticks = 24
            for (t in 0..ticks) {
                val tickFrac = t / ticks.toFloat()
                val angleRad = Math.toRadians((135f + tickFrac * 270f).toDouble())
                val innerOffset = if (t % 4 == 0) 18.dp.toPx() else 12.dp.toPx()
                val outerOffset = 6.dp.toPx()
                val r1 = radius - innerOffset
                val r2 = radius - outerOffset
                val tickColor = if (tickFrac <= frac) gaugeColor else Color(0xFF20402D)
                drawLine(
                    color = tickColor,
                    start = Offset(cx + r1 * cos(angleRad).toFloat(), cy + r1 * sin(angleRad).toFloat()),
                    end = Offset(cx + r2 * cos(angleRad).toFloat(), cy + r2 * sin(angleRad).toFloat()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Track arc
            drawArc(
                color = Color(0xFF12261A),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(cx - radius, cy - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )

            // Active arc
            val sweep = 270f * frac
            if (sweep > 0.5f) {
                drawArc(
                    color = gaugeColor,
                    startAngle = 135f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )

                // Glowing tip dot
                val tipRad = Math.toRadians((135f + sweep).toDouble())
                val tx = cx + radius * cos(tipRad).toFloat()
                val ty = cy + radius * sin(tipRad).toFloat()
                drawCircle(color = gaugeColor, radius = 9.dp.toPx(), center = Offset(tx, ty))
                drawCircle(color = TextPrimary, radius = 5.5.dp.toPx(), center = Offset(tx, ty))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = gaugeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = if (isInteger) animatedVal.toInt().toString() else String.format(Locale.US, "%.1f", animatedVal),
                color = TextPrimary,
                fontSize = 48.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = unit,
                color = TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun ThroughputWaveformCard(
    samples: List<Float>,
    waveColor: Color,
    ping: String,
    packetLoss: Double
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.realtime_throughput),
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "${if (ping == "0") "--" else ping} ms • ${String.format(Locale.US, "%.1f", packetLoss)}% loss",
                    color = AryaMint,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                val w = size.width
                val h = size.height
                if (samples.size >= 2) {
                    val maxVal = (samples.maxOrNull() ?: 100f).coerceAtLeast(30f)
                    val stepX = w / (samples.size - 1).coerceAtLeast(1)
                    val linePath = Path()
                    samples.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = h - ((v / maxVal).coerceIn(0.05f, 1f) * (h * 0.85f))
                        if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo((samples.size - 1) * stepX, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(waveColor.copy(alpha = 0.30f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = waveColor,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                } else {
                    drawLine(
                        color = waveColor.copy(alpha = 0.35f),
                        start = Offset(0f, h * 0.7f),
                        end = Offset(w, h * 0.7f),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
fun BenchmarkResultCard(result: SpeedTestResult, onTestAgain: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        isActive = true
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.benchmark_complete),
                color = AryaEmerald,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.download), color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(String.format(Locale.US, "%.1f", result.download), color = AryaEmerald, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    Text(stringResource(R.string.mbps), color = TextMuted, fontSize = 11.sp)
                }
                Box(modifier = Modifier.width(1.dp).height(52.dp).background(EmeraldBorder))
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.upload), color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(String.format(Locale.US, "%.1f", result.upload), color = AryaTeal, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    Text(stringResource(R.string.mbps), color = TextMuted, fontSize = 11.sp)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 18.dp), color = EmeraldBorder)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                SmallStat(stringResource(R.string.ping), result.ping, stringResource(R.string.ms_unit))
                SmallStat(stringResource(R.string.jitter), result.jitter.toString(), stringResource(R.string.ms_unit))
                SmallStat(stringResource(R.string.loss_text).replace(": %.1f%%", ""), String.format(Locale.US, "%.1f", result.packetLoss), "%")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0E341E),
                border = androidx.compose.foundation.BorderStroke(1.dp, AryaEmerald)
            ) {
                val rating = when {
                    result.download > 100 -> stringResource(R.string.excellent_gaming)
                    result.download > 30 -> stringResource(R.string.good_conn)
                    else -> stringResource(R.string.avg_conn)
                }
                Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    Text(rating, color = AryaMint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onTestAgain,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AryaEmerald)
            ) {
                Text(
                    text = stringResource(R.string.run_again),
                    color = ObsidianBg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun SpeedServerPickerDialog(
    selectedServer: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val servers = listOf(
        "Iran" to stringResource(R.string.iran),
        "Turkey" to stringResource(R.string.turkey),
        "Google" to stringResource(R.string.google)
    )
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, isActive = true) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = stringResource(R.string.select_server),
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                servers.forEach { (id, name) ->
                    val isSelected = selectedServer == id
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        cornerRadius = 14.dp,
                        isActive = isSelected,
                        onClick = { onSelect(id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Dns, null, tint = if (isSelected) AryaEmerald else TextMuted, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, null, tint = AryaEmerald, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmallStat(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(2.dp))
            Text(unit, color = TextMuted, fontSize = 9.sp)
        }
    }
}

@Composable
fun ServerDrawer(selectedServer: String, onServerSelected: (String) -> Unit, isCollapsed: Boolean) {
    val height by animateDpAsState(if (isCollapsed) 130.dp else 280.dp)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = SpeedtestGlass),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(0.08f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.select_server), 
                color = GrayText, 
                fontSize = 11.sp, 
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            val servers = listOf(
                "Iran" to stringResource(R.string.iran),
                "Turkey" to stringResource(R.string.turkey),
                "Google" to stringResource(R.string.google)
            )
            
            if (isCollapsed) {
                // Horizontal list when testing
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(servers) { (id, name) ->
                        ServerChip(name, selectedServer == id) { onServerSelected(id) }
                    }
                }
            } else {
                // Vertical list when idle
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    servers.forEach { (id, name) ->
                        ServerItemRow(name, selectedServer == id) { onServerSelected(id) }
                    }
                }
            }
        }
    }
}

@Composable
fun ServerChip(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = if (isSelected) SpeedtestNeonBlue.copy(0.15f) else Color.White.copy(0.05f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            if (isSelected) SpeedtestNeonBlue.copy(0.5f) else Color.White.copy(0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Dns, 
                null, 
                tint = if (isSelected) SpeedtestNeonBlue else GrayText, 
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name, 
                color = if (isSelected) SpeedtestNeonBlue else White, 
                fontSize = 14.sp, 
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ServerItemRow(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = if (isSelected) SpeedtestNeonBlue.copy(0.1f) else Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) SpeedtestNeonBlue.copy(0.3f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(if (isSelected) SpeedtestNeonBlue.copy(0.2f) else Color.White.copy(0.05f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Dns, 
                        null, 
                        tint = if (isSelected) SpeedtestNeonBlue else GrayText, 
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = name, 
                    color = if (isSelected) White else GrayText, 
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.RadioButtonChecked, 
                    null, 
                    tint = SpeedtestNeonBlue, 
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    Icons.Default.RadioButtonUnchecked, 
                    null, 
                    tint = GrayText.copy(0.3f), 
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun RealTimeStatsSection(pingHistory: List<Int>, packetLoss: Double) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.live_network),
                    color = GreenAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (packetLoss > 2.0) LatencyRed else GreenAccent, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.loss_text, packetLoss),
                        color = if (packetLoss > 2.0) LatencyRed else GrayText,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            PingGraph(pingHistory)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.last_pings), color = GrayText, fontSize = 10.sp)
                val avg = if (pingHistory.isNotEmpty()) pingHistory.average().toInt() else 0
                Text(stringResource(R.string.avg_ping, avg), color = GrayText, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun PingGraph(history: List<Int>) {
    val maxPing = (history.maxOrNull() ?: 200).coerceAtLeast(200).toFloat()
    Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
        val width = size.width
        val height = size.height
        val spacing = width / 19f
        for (i in 0..4) {
            val y = height * (i.toFloat() / 4)
            drawLine(color = BorderColor.copy(0.5f), start = Offset(0f, y), end = Offset(width, y), strokeWidth = 1f)
        }
        if (history.size > 1) {
            val path = Path()
            history.forEachIndexed { index, ping ->
                val x = index * spacing
                val y = height - (ping.toFloat() / maxPing * height)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path = path, color = GreenAccent, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            val fillPath = Path().apply {
                addPath(path)
                lineTo((history.size - 1) * spacing, height)
                lineTo(0f, height)
                close()
            }
            drawPath(path = fillPath, brush = Brush.verticalGradient(listOf(GreenAccent.copy(0.3f), Color.Transparent)))
        }
    }
}

@Composable
fun ToolsScreen(
    isPremium: Boolean,
    onUpgradeClick: () -> Unit,
    networkType: String,
    externalIp: String,
    flushStatus: String,
    onFlushDns: () -> Unit,
    providers: List<DnsProvider>,
    onDeleteProvider: (String) -> Unit,
    onUpdateProvider: (String, String, String, String) -> Unit,
    pingHistory: List<Int> = emptyList(),
    packetLoss: Double = 0.0
) {
    val defaultIds = listOf("google", "cloudflare", "tehran", "gaming", "web", "istanbul", "moscow")
    val customProviders = providers.filter { it.id !in defaultIds }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 96.dp)) {
        Text(stringResource(R.string.network_tools), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        if (!isPremium) {
            PremiumBanner(onUpgradeClick)
            Spacer(modifier = Modifier.height(16.dp))
        }
        if (isPremium) {
            RealTimeStatsSection(pingHistory, packetLoss)
            Spacer(modifier = Modifier.height(16.dp))
        }
        ToolCard(title = stringResource(R.string.dns_leak_test), description = stringResource(R.string.dns_leak_desc), icon = Icons.Default.Security, onClick = {})
        Spacer(modifier = Modifier.height(16.dp))
        ToolCard(title = stringResource(R.string.flush_dns), description = if (flushStatus.isEmpty()) stringResource(R.string.flush_desc) else flushStatus, icon = Icons.Default.DeleteSweep, onClick = onFlushDns)
        Spacer(modifier = Modifier.height(16.dp))
        ToolCard(title = stringResource(R.string.ping_graph_title), description = stringResource(R.string.ping_graph_desc), icon = Icons.Default.Timeline, onClick = { if (!isPremium) onUpgradeClick() }, isLocked = !isPremium)
        Spacer(modifier = Modifier.height(16.dp))
        ToolCard(title = stringResource(R.string.packet_loss_title), description = stringResource(R.string.packet_loss_desc), icon = Icons.Default.WifiTetheringError, onClick = { if (!isPremium) onUpgradeClick() }, isLocked = !isPremium)
        if (customProviders.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(stringResource(R.string.custom_providers), color = GrayText, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            customProviders.forEach { provider ->
                var isEditing by remember { mutableStateOf(false) }
                if (isEditing) {
                    EditDnsCard(provider, onSave = { n, p, s -> onUpdateProvider(provider.id, n, p, s); isEditing = false }, onCancel = { isEditing = false })
                } else {
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CardBackground), border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderColor)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(provider.name, color = White, fontWeight = FontWeight.Bold)
                                Text("${provider.primaryIp}, ${provider.secondaryIp}", color = GrayText, fontSize = 12.sp)
                            }
                            Row {
                                IconButton(onClick = { isEditing = true }) { Icon(Icons.Default.Edit, "Edit", tint = GreenAccent) }
                                IconButton(onClick = { onDeleteProvider(provider.id) }) { Icon(Icons.Default.Delete, "Delete", tint = LatencyRed) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.connection_info), color = GrayText, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBackground)) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow(stringResource(R.string.network_type), networkType)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderColor)
                InfoRow(stringResource(R.string.external_ip), externalIp)
            }
        }
    }
}

@Composable
fun SettingsScreen(isPremium: Boolean, onUpgradeClick: () -> Unit, currentLanguage: String, onLanguageChange: (String) -> Unit, onBatteryOptimizeClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 96.dp)) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        if (!isPremium) {
            PremiumBanner(onUpgradeClick)
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBackground), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700))) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, null, tint = Color(0xFFFFD700))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(stringResource(R.string.premium_active), color = White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        Text(stringResource(R.string.language), color = GrayText, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBackground), border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderColor)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Language, null, tint = GreenAccent)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.language), color = White, fontWeight = FontWeight.Bold); Text(stringResource(R.string.language_desc), color = GrayText, fontSize = 12.sp)
                }
                Row {
                    FilterChip(selected = currentLanguage == "fa", onClick = { onLanguageChange("fa") }, label = { Text("Farsi") })
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(selected = currentLanguage == "en", onClick = { onLanguageChange("en") }, label = { Text("English") })
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Performance & Stability", color = GrayText, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        ToolCard(title = stringResource(R.string.battery_optimization), description = stringResource(R.string.battery_desc), icon = Icons.Default.BatteryChargingFull, onClick = onBatteryOptimizeClick)
        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.about), color = GrayText, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBackground)) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow("Application Name", "AryaDNS"); HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderColor); InfoRow(stringResource(R.string.version), "1.2 (Stable)")
            }
        }
    }
}

@Composable
fun EditDnsCard(provider: DnsProvider, onSave: (String, String, String) -> Unit, onCancel: () -> Unit) {
    var nameState by remember { mutableStateOf(provider.name) }
    var primaryState by remember { mutableStateOf(provider.primaryIp) }
    var secondaryState by remember { mutableStateOf(provider.secondaryIp) }
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardBackground), border = androidx.compose.foundation.BorderStroke(1.dp, GreenAccent)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.update_dns), color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = nameState, onValueChange = { nameState = it }, label = { Text(stringResource(R.string.provider_name), color = GreenAccent) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenAccent, unfocusedBorderColor = BorderColor, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = primaryState, onValueChange = { primaryState = it }, label = { Text(stringResource(R.string.primary_dns), color = GreenAccent) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenAccent, unfocusedBorderColor = BorderColor, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = secondaryState, onValueChange = { secondaryState = it }, label = { Text(stringResource(R.string.secondary_dns), color = GreenAccent) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenAccent, unfocusedBorderColor = BorderColor, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, GrayText)) { Text(stringResource(R.string.cancel), color = White) }
                Button(onClick = { if (nameState.isNotBlank() && primaryState.isNotBlank()) onSave(nameState, primaryState, secondaryState) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = GreenAccent), shape = RoundedCornerShape(12.dp)) { Text(stringResource(R.string.save_dns), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun PremiumBanner(onUpgradeClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onUpgradeClick() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(stringResource(R.string.upgrade_premium), color = White, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.premium_desc), color = GrayText, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ToolCard(title: String, description: String, icon: ImageVector, isLocked: Boolean = false, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        isActive = false,
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isLocked) TextMuted else AryaEmerald, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = if (isLocked) TextMuted else TextPrimary, fontWeight = FontWeight.Bold)
                Text(description, color = if (isLocked) TextMuted.copy(0.6f) else TextMuted, fontSize = 12.sp)
            }
            if (isLocked) Icon(Icons.Default.Lock, "Locked", tint = TextMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = GrayText); Text(value, color = White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RatingDialog(
    onRateNow: () -> Unit,
    onLater: () -> Unit,
    onNoThanks: () -> Unit
) {
    var selectedStars by remember { mutableStateOf(5) }

    AlertDialog(
        onDismissRequest = onLater,
        containerColor = CardBackground,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 8.dp,
        modifier = Modifier
            .padding(16.dp)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.rating_title),
                    color = White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    (1..5).forEach { star ->
                        Icon(
                            imageVector = if (star <= selectedStars) Icons.Default.Star else Icons.Default.StarOutline,
                            contentDescription = null,
                            tint = if (star <= selectedStars) Color(0xFFFFD700) else GrayText.copy(alpha = 0.3f),
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { selectedStars = star }
                                .padding(2.dp)
                        )
                    }
                }
            }
        },
        text = {
            Text(
                text = stringResource(R.string.rating_desc),
                color = GrayText,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onRateNow,
                colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.rate_now), color = Black, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onLater,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.later), color = White, fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = onNoThanks,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.no_thanks), color = GrayText, fontSize = 12.sp)
                }
            }
        }
    )
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun RatingDialogPreview() {
    AryaDNSTheme {
        RatingDialog({}, {}, {})
    }
}

@Composable
fun PremiumUpsellDialog(onDismiss: () -> Unit, onPurchase: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E3A1E))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Crown and Title Section
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFFFFD700).copy(0.2f), Color.Transparent)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.upgrade_premium),
                    color = White,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp
                )

                Text(
                    text = stringResource(R.string.premium_experience),
                    color = GreenAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Feature List
                PremiumFeatureItem(
                    icon = Icons.Default.Dns,
                    title = stringResource(R.string.dedicated_dns_title),
                    desc = stringResource(R.string.dedicated_dns_desc)
                )
                PremiumFeatureItem(
                    icon = Icons.Default.AllInclusive,
                    title = stringResource(R.string.unlimited_custom_title),
                    desc = stringResource(R.string.unlimited_custom_desc)
                )
                PremiumFeatureItem(
                    icon = Icons.Default.Timeline,
                    title = stringResource(R.string.live_graph_title),
                    desc = stringResource(R.string.live_graph_desc)
                )
                PremiumFeatureItem(
                    icon = Icons.Default.Bolt,
                    title = stringResource(R.string.fast_update_title),
                    desc = stringResource(R.string.fast_update_desc)
                )
                PremiumFeatureItem(
                    icon = Icons.Default.SecurityUpdateGood,
                    title = stringResource(R.string.packet_loss_title_premium),
                    desc = stringResource(R.string.packet_loss_desc_premium)
                )
                PremiumFeatureItem(
                    icon = Icons.Default.GraphicEq,
                    title = stringResource(R.string.jitter_premium_title),
                    desc = stringResource(R.string.jitter_premium_desc)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onPurchase,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GreenAccent,
                        contentColor = Black
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.upgrade_premium),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }
                }

                TextButton(onClick = onDismiss, modifier = Modifier.padding(top = 8.dp)) {
                    Text(text = stringResource(R.string.later), color = GrayText)
                }
            }
        }
    }
}

@Composable
fun PremiumFeatureItem(icon: ImageVector, title: String, desc: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground.copy(alpha = 0.5f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(0.05f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF1B3320), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = GreenAccent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(desc, color = GrayText, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PremiumCongratsDialog(onDismiss: () -> Unit) {
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(4000)
        visible = false
        onDismiss()
    }

    if (visible) {
        Dialog(
            onDismissRequest = { /* Don't allow manual dismiss for these 4 seconds */ },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Black),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.premiumcongrats),
                    contentDescription = "Premium Activated",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }
        }
    }
}

@Composable
fun AryaBottomNavigation(selectedTab: String, onTabSelected: (String) -> Unit) {
    NavigationBar(containerColor = DarkSurface, contentColor = White) {
        NavigationBarItem(selected = selectedTab == "home", onClick = { onTabSelected("home") }, icon = { Icon(Icons.Default.Home, "Home") }, label = { Text(stringResource(R.string.home)) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenAccent, selectedTextColor = GreenAccent, unselectedIconColor = GrayText, unselectedTextColor = GrayText, indicatorColor = Color.Transparent))
        NavigationBarItem(selected = selectedTab == "speed", onClick = { onTabSelected("speed") }, icon = { Icon(Icons.Default.Speed, "Speed") }, label = { Text(stringResource(R.string.speed)) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenAccent, selectedTextColor = GreenAccent, unselectedIconColor = GrayText, unselectedTextColor = GrayText, indicatorColor = Color.Transparent))
        NavigationBarItem(selected = selectedTab == "tools", onClick = { onTabSelected("tools") }, icon = { Icon(Icons.Default.Build, "Tools") }, label = { Text(stringResource(R.string.tools)) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenAccent, selectedTextColor = GreenAccent, unselectedIconColor = GrayText, unselectedTextColor = GrayText, indicatorColor = Color.Transparent))
        NavigationBarItem(selected = selectedTab == "settings", onClick = { onTabSelected("settings") }, icon = { Icon(Icons.Default.Settings, "Settings") }, label = { Text(stringResource(R.string.settings)) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenAccent, selectedTextColor = GreenAccent, unselectedIconColor = GrayText, unselectedTextColor = GrayText, indicatorColor = Color.Transparent))
    }
}
