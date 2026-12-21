package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.StatusMissing
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun CyberGridBackdrop(
    modifier: Modifier = Modifier,
    showMatrixArt: Boolean = true,
    showScanlines: Boolean = true,
    glowIntensity: Float = 0.85f,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        if (showMatrixArt) {
            Image(
                painter = painterResource(id = R.drawable.img_matrix_backdrop_1797864489970),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.28f * glowIntensity.coerceIn(0.3f, 1f)),
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle radial neon core glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonGreen.copy(alpha = 0.08f * glowIntensity),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.22f),
                    radius = size.maxDimension * 0.6f,
                )
            )

            // Crisp grid lattice
            val step = 42.dp.toPx()
            val gridColor = NeonGreen.copy(alpha = 0.045f * glowIntensity)
            var x = 0f
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }

            if (showScanlines) {
                val scanStep = 6.dp.toPx()
                val scanColor = Color.Black.copy(alpha = 0.22f)
                var sy = 0f
                while (sy < size.height) {
                    drawLine(scanColor, Offset(0f, sy), Offset(size.width, sy), strokeWidth = 1.2f)
                    sy += scanStep
                }
            }
        }

        content()
    }
}

@Composable
fun NeonGlowCard(
    modifier: Modifier = Modifier,
    borderColor: Color = TerminalBorder,
    glowAccent: Color = NeonGreen,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val effectiveBorder = if (highlighted) glowAccent.copy(alpha = 0.85f) else borderColor

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .drawBehind {
                val corner = 12.dp.toPx()
                val stroke = 2.dp.toPx()
                val tick = if (highlighted) glowAccent else glowAccent.copy(alpha = 0.45f)
                // Subtle HUD corner brackets
                drawLine(tick, Offset(0f, corner), Offset(0f, 0f), stroke)
                drawLine(tick, Offset(0f, 0f), Offset(corner, 0f), stroke)
                drawLine(tick, Offset(size.width - corner, size.height), Offset(size.width, size.height), stroke)
                drawLine(tick, Offset(size.width, size.height - corner), Offset(size.width, size.height), stroke)
            },
        shape = shape,
        color = PanelSurface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    effectiveBorder,
                    effectiveBorder.copy(alpha = 0.3f),
                    effectiveBorder.copy(alpha = 0.8f),
                )
            )
        ),
        tonalElevation = if (highlighted) 4.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun VglBrandEmblem(
    size: Dp = 92.dp,
    pulseEnabled: Boolean = true,
    glowIntensity: Float = 0.85f,
) {
    val infinite = rememberInfiniteTransition(label = "emblem_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    val effectivePulse = if (pulseEnabled) pulse else 0.85f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size + 18.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonGreen.copy(alpha = 0.28f * effectivePulse * glowIntensity),
                        Color.Transparent,
                    )
                )
            )
            drawCircle(
                color = NeonGreen.copy(alpha = 0.45f * effectivePulse),
                radius = this.size.minDimension / 2f - 2.dp.toPx(),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
        Image(
            painter = painterResource(id = R.drawable.vgl_icon_fg_1797864490134),
            contentDescription = "VGL PHYCHO PANNEL emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, NeonGreen.copy(alpha = 0.6f), CircleShape),
        )
    }
}

@Composable
fun TerminalSectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = NeonGreen,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "// $title",
            style = MaterialTheme.typography.titleMedium,
            color = accentColor,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TerminalTextMuted,
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun HackerToggleButton(
    isOn: Boolean,
    allRequiredGranted: Boolean,
    pulseSpeedMs: Int,
    glowIntensity: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "toggle_scale",
    )

    val infinite = rememberInfiniteTransition(label = "radar_ring")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseSpeedMs * 3, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radar_angle",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseSpeedMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )

    val primaryAccent by animateColorAsState(
        targetValue = when {
            isOn -> NeonGreenBright
            allRequiredGranted -> NeonGreen
            else -> StatusWarning
        },
        label = "toggle_accent",
    )

    val coreColor by animateColorAsState(
        targetValue = when {
            isOn -> DarkGreenAccent
            allRequiredGranted -> DeepEmerald
            else -> ObsidianSurface
        },
        label = "toggle_core",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(216.dp)
                .scale(scale)
                .testTag("main_power_toggle")
                .semantics {
                    contentDescription = if (isOn) "Main toggle ON, tap to reset OFF" else "Main toggle OFF, tap to activate"
                }
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onClick = onClick,
                ),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                // Outer radial halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryAccent.copy(alpha = 0.30f * glowPulse * glowIntensity),
                            primaryAccent.copy(alpha = 0.08f * glowPulse),
                            Color.Transparent,
                        ),
                        radius = radius,
                    )
                )

                // Segmented rotating radar arc
                val arcInset = 10.dp.toPx()
                val arcSize = Size(size.width - arcInset * 2, size.height - arcInset * 2)
                val arcTopLeft = Offset(arcInset, arcInset)
                val arcStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = primaryAccent.copy(alpha = 0.85f),
                    startAngle = angle,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = arcStroke,
                )
                drawArc(
                    color = primaryAccent.copy(alpha = 0.45f),
                    startAngle = angle + 140f,
                    sweepAngle = 54f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = arcStroke,
                )
                drawArc(
                    color = primaryAccent.copy(alpha = 0.65f),
                    startAngle = angle + 245f,
                    sweepAngle = 62f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = arcStroke,
                )

                // Inner precision ring
                val innerInset = 22.dp.toPx()
                drawCircle(
                    color = primaryAccent.copy(alpha = 0.25f),
                    radius = radius - innerInset,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            // Inner glowing tactile disc
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(154.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                coreColor.copy(alpha = 0.98f),
                                VoidBlack,
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = primaryAccent.copy(alpha = 0.92f),
                        shape = CircleShape,
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (allRequiredGranted) Icons.Rounded.PowerSettingsNew else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = primaryAccent,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isOn) "ON" else "OFF",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        letterSpacing = 3.sp,
                        color = primaryAccent,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            isOn -> "CONTACT ACTIVE"
                            allRequiredGranted -> "TAP TO LAUNCH"
                            else -> "PERMS REQUIRED"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp,
                        color = TerminalTextSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = if (allRequiredGranted) NeonGreen else StatusMissing,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (allRequiredGranted) {
                    "ALL REQUIRED PERMISSIONS GRANTED"
                } else {
                    "MISSING REQUIRED PERMISSIONS — LOCKED OFF"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (allRequiredGranted) NeonGreen else StatusMissing,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun KeyValueTerminalRow(
    keyLabel: String,
    value: String,
    valueColor: Color = TerminalTextPrimary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = keyLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TerminalTextMuted,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            textAlign = TextAlign.End,
        )
    }
}
