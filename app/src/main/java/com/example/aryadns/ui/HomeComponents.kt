package com.example.aryadns.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.aryadns.R
import com.example.aryadns.model.DnsProvider
import com.example.aryadns.ui.theme.*
import java.util.Locale

@Composable
fun AryaTopBar(
    isActive: Boolean,
    isPremium: Boolean,
    onUpgradeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Custom stylized AryaDNS emblem
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0C301C))
                    .border(1.dp, AryaEmerald, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.5f, 0f)
                        lineTo(size.width, size.height)
                        lineTo(size.width * 0.5f, size.height * 0.75f)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path = path, color = AryaEmerald)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "AryaDNS",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.private_encrypted_dns),
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        // Status Pill
        val pillColor by animateColorAsState(
            targetValue = if (isActive) AryaEmerald else TextMuted,
            animationSpec = tween(300),
            label = "pill_color"
        )
        Surface(
            modifier = Modifier.clickable { if (!isPremium) onUpgradeClick() },
            shape = RoundedCornerShape(12.dp),
            color = if (isActive) Color(0xFF0C2216) else EmeraldSurface,
            border = BorderStroke(1.dp, if (isActive) AryaEmerald else EmeraldBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(pillColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isActive) stringResource(R.string.protected_status) else stringResource(R.string.standby_status),
                    color = pillColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

/**
 * Hero Power Core Orb with rotating 12-segment telemetry ring,
 * concentric sonar pulse wave when connected, and radial emerald bloom.
 */
@Composable
fun PowerCoreOrb(
    isActive: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "power_core")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 8000 else 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rot"
    )
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_pulse"
    )

    val orbScale by animateFloatAsState(
        targetValue = if (isActive) 1.03f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 200f),
        label = "orb_scale"
    )
    val orbFill by animateColorAsState(
        targetValue = if (isActive) Color(0xFF0A3620) else Color(0xFF0C1A12),
        animationSpec = tween(400),
        label = "orb_fill"
    )
    val accentColor by animateColorAsState(
        targetValue = if (isActive) AryaEmerald else TextMuted,
        animationSpec = tween(400),
        label = "orb_accent"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onToggle(!isActive) },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val coreR = 62.dp.toPx()

                // Ambient bloom
                if (isActive) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AryaEmerald.copy(alpha = 0.28f),
                                AryaEmerald.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = 100.dp.toPx()
                        ),
                        radius = 100.dp.toPx(),
                        center = Offset(cx, cy)
                    )

                    // Expanding sonar pulse ring
                    val pulseR = coreR + 18.dp.toPx() + pulsePhase * 24.dp.toPx()
                    drawCircle(
                        color = AryaEmerald.copy(alpha = (1f - pulsePhase) * 0.55f),
                        radius = pulseR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // 12-segment rotating outer telemetry ring
                val segR = coreR + 16.dp.toPx()
                val segColor = if (isActive) AryaEmerald else Color(0xFF1A3826)
                for (seg in 0 until 12) {
                    val startAng = seg * 30f + rotation
                    drawArc(
                        color = segColor,
                        startAngle = startAng,
                        sweepAngle = 18f,
                        useCenter = false,
                        topLeft = Offset(cx - segR, cy - segR),
                        size = Size(segR * 2f, segR * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Central Orb Disc
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .scale(orbScale)
                    .clip(CircleShape)
                    .background(orbFill)
                    .border(2.5.dp, if (isActive) AryaEmerald else EmeraldBorder, CircleShape)
                    .padding(7.dp)
                    .border(
                        width = 1.dp,
                        color = if (isActive) AryaMint.copy(alpha = 0.45f) else Color(0xFF162E20),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Toggle DNS",
                    tint = accentColor,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isActive) stringResource(R.string.dns_tunnel_active) else stringResource(R.string.tap_to_connect),
            color = if (isActive) TextPrimary else TextMuted,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * 3-column live telemetry card (DOWN / PING / UP) beneath the Power Core.
 */
@Composable
fun LiveTrafficStrip(
    isActive: Boolean,
    rxKbps: Double,
    txKbps: Double,
    pingMs: Int
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        cornerRadius = 16.dp,
        isActive = isActive
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val downStr = if (isActive) String.format(Locale.US, "%.1f KB/s", rxKbps) else "0.0 KB/s"
            val pingStr = if (isActive && pingMs > 0) "$pingMs ms" else "-- ms"
            val upStr = if (isActive) String.format(Locale.US, "%.1f KB/s", txKbps) else "0.0 KB/s"

            TelemetryCell(
                label = stringResource(R.string.down_label),
                value = downStr,
                color = if (isActive) AryaEmerald else TextMuted,
                modifier = Modifier.weight(1f)
            )
            TelemetryCell(
                label = stringResource(R.string.ping),
                value = pingStr,
                color = if (isActive) AryaMint else TextMuted,
                modifier = Modifier.weight(1f)
            )
            TelemetryCell(
                label = stringResource(R.string.up_label),
                value = upStr,
                color = if (isActive) AryaTeal else TextMuted,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * 2x2 Quick Servers Grid matching the v2 Dark Emerald layout, with "+ Custom"
 * and "All Servers" actions.
 */
@Composable
fun QuickServersGrid(
    providers: List<DnsProvider>,
    selectedProviderId: String,
    isPremiumUser: Boolean,
    onSelect: (DnsProvider) -> Unit,
    onUpgradeClick: () -> Unit,
    onManageClick: () -> Unit
) {
    // Show up to 4 providers in the 2x2 grid, ensuring the selected provider is always visible
    val gridProviders = remember(providers, selectedProviderId) {
        val topFour = providers.take(4).toMutableList()
        val selected = providers.find { it.id == selectedProviderId }
        if (selected != null && topFour.none { it.id == selected.id } && topFour.isNotEmpty()) {
            topFour[topFour.lastIndex] = selected
        }
        topFour.toList()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.quick_servers),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Surface(
                modifier = Modifier.clickable { onManageClick() },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0C2216),
                border = BorderStroke(1.dp, AryaEmerald.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = AryaEmerald,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.manage),
                        color = AryaEmerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val rows = gridProviders.chunked(2)
        rows.forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { provider ->
                    val isSelected = provider.id == selectedProviderId
                    val isLocked = provider.isPremium && !isPremiumUser
                    QuickServerTile(
                        provider = provider,
                        isSelected = isSelected,
                        isLocked = isLocked,
                        onClick = { if (isLocked) onUpgradeClick() else onSelect(provider) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            if (rowIdx < rows.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun QuickServerTile(
    provider: DnsProvider,
    isSelected: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pingColor = when {
        provider.latency <= 0 -> TextMuted
        provider.latency <= 110 -> AryaEmerald
        provider.latency <= 249 -> LatencyAmber
        else -> LatencyRed
    }

    GlassCard(
        modifier = modifier.height(94.dp),
        cornerRadius = 18.dp,
        isActive = isSelected,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (isSelected) AryaEmerald else TextMuted, CircleShape)
                    )
                }
                Text(
                    text = if (provider.latency > 0) "${provider.latency} ms" else "-- ms",
                    color = pingColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = provider.name,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (provider.isPremium) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = LatencyAmber,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = provider.primaryIp,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ManageDnsDialog(
    providers: List<DnsProvider>,
    selectedProviderId: String,
    isPremiumUser: Boolean,
    onSelect: (DnsProvider) -> Unit,
    onAdd: (String, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onUpgradeClick: () -> Unit,
    onDismiss: () -> Unit
) {
    var showAddForm by remember { mutableStateOf(false) }
    var nameState by remember { mutableStateOf("") }
    var primaryState by remember { mutableStateOf("") }
    var secondaryState by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
            cornerRadius = 24.dp,
            isActive = true
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.manage),
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        modifier = Modifier.clickable { showAddForm = !showAddForm },
                        shape = RoundedCornerShape(10.dp),
                        color = if (showAddForm) EmeraldSurfaceActive else AryaEmerald,
                        border = if (showAddForm) BorderStroke(1.dp, AryaEmerald) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (showAddForm) AryaEmerald else ObsidianBg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.add_provider),
                                color = if (showAddForm) AryaEmerald else ObsidianBg,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (showAddForm) {
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            OutlinedTextField(
                                value = nameState,
                                onValueChange = { nameState = it },
                                label = { Text(stringResource(R.string.provider_name), color = AryaMint, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AryaEmerald,
                                    unfocusedBorderColor = EmeraldBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = primaryState,
                                onValueChange = { primaryState = it },
                                label = { Text(stringResource(R.string.primary_dns), color = AryaMint, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AryaEmerald,
                                    unfocusedBorderColor = EmeraldBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = secondaryState,
                                onValueChange = { secondaryState = it },
                                label = { Text(stringResource(R.string.secondary_dns), color = AryaMint, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AryaEmerald,
                                    unfocusedBorderColor = EmeraldBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (nameState.isNotBlank() && primaryState.isNotBlank()) {
                                        onAdd(nameState.trim(), primaryState.trim(), secondaryState.trim())
                                        nameState = ""
                                        primaryState = ""
                                        secondaryState = ""
                                        showAddForm = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AryaEmerald),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(stringResource(R.string.save_dns), color = ObsidianBg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(providers, key = { it.id }) { provider ->
                        val isSelected = provider.id == selectedProviderId
                        val isLocked = provider.isPremium && !isPremiumUser
                        val isProtectedCore = provider.id == "google" || provider.id == "cloudflare"

                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            isActive = isSelected,
                            onClick = {
                                if (isLocked) onUpgradeClick() else onSelect(provider)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = provider.name,
                                        color = if (isSelected) AryaEmerald else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (provider.secondaryIp.isNotBlank()) "${provider.primaryIp}, ${provider.secondaryIp}" else provider.primaryIp,
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (provider.latency > 0) "${provider.latency} ms" else "--",
                                        color = if (provider.latency <= 110) AryaEmerald else LatencyAmber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!isProtectedCore) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        IconButton(
                                            onClick = { onDelete(provider.id) },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = stringResource(R.string.delete),
                                                tint = LatencyRed,
                                                modifier = Modifier.size(18.dp)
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
    }
}
