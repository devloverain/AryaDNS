package com.example.aryadns.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.aryadns.ui.theme.*
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Full-screen Obsidian background with slowly drifting emerald aurora glows
 * and a subtle dot-matrix texture in the upper viewport.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aurora")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top drifting emerald aurora
            val ax = w * 0.5f + sin(phase) * (w * 0.10f)
            val ay = h * 0.26f + cos(phase) * (h * 0.03f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AryaEmerald.copy(alpha = 0.14f),
                        DeepEmerald.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(ax, ay),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(ax, ay)
            )

            // Bottom-right secondary teal-emerald aurora
            val bx = w * 0.80f + cos(phase) * (w * 0.08f)
            val by = h * 0.74f + sin(phase) * (h * 0.04f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AryaTeal.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(bx, by),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(bx, by)
            )

            // Subtle dot-matrix grid around the hero area
            val step = 24.dp.toPx()
            val centerPt = Offset(w * 0.5f, h * 0.27f)
            val maxDist = w * 0.48f
            var gx = step
            while (gx < w - step * 0.5f) {
                var gy = 48.dp.toPx()
                while (gy < h * 0.44f) {
                    val dist = hypot(gx - centerPt.x, gy - centerPt.y)
                    if (dist < maxDist) {
                        val alpha = 0.12f * (1f - dist / maxDist)
                        drawCircle(
                            color = AryaMint.copy(alpha = alpha),
                            radius = 1.1.dp.toPx(),
                            center = Offset(gx, gy)
                        )
                    }
                    gy += step
                }
                gx += step
            }
        }
        content()
    }
}

/**
 * Frosted Dark Emerald Glass card with subtle top specular highlight and
 * animated active border.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    isActive: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActive) AryaEmerald else EmeraldBorder,
        animationSpec = tween(300),
        label = "glass_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isActive) EmeraldSurfaceActive.copy(alpha = 0.92f) else EmeraldSurface.copy(alpha = 0.86f),
        animationSpec = tween(300),
        label = "glass_bg"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .drawBehind {
                // Top specular highlight line
                val inset = cornerRadius.toPx()
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(inset, 1f),
                    end = Offset(size.width - inset, 1f),
                    strokeWidth = 1.dp.toPx()
                )
            },
        shape = shape,
        color = bgColor,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(content = content)
    }
}

/**
 * Minimalist floating Dark Emerald bottom navigation bar with glowing active dot.
 */
@Composable
fun AryaFloatingBottomNav(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items: List<Triple<String, ImageVector, String>> = listOf(
        Triple("home", Icons.Default.Home, "Home"),
        Triple("speed", Icons.Default.Speed, "Speed"),
        Triple("tools", Icons.Default.Build, "Tools"),
        Triple("settings", Icons.Default.Settings, "Settings")
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xE608120C),
            border = BorderStroke(1.dp, EmeraldBorder.copy(alpha = 0.85f)),
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (id, icon, desc) ->
                    val selected = selectedTab == id
                    val tint by animateColorAsState(
                        targetValue = if (selected) AryaEmerald else TextMuted,
                        animationSpec = tween(250),
                        label = "nav_tint"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(id) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = desc,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(
                                    color = if (selected) AryaEmerald else Color.Transparent,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}
