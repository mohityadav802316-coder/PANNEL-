package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoFeatureOption
import com.example.data.GameOption
import kotlin.math.cos
import kotlin.math.sin

/**
 * Displays the permanently bundled local game logo drawable for Free Fire India
 * and Free Fire MAX (zero runtime internet dependency).
 */
@Composable
fun GameAppIconBadge(
    game: GameOption?,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val cornerRadius = size * 0.22f
    val shape = RoundedCornerShape(cornerRadius)

    val rimColor = when (game) {
        GameOption.FREE_FIRE_INDIA -> Color(0xFF00E5FF)
        GameOption.FREE_FIRE_MAX -> Color(0xFFFFD54F)
        null -> Color(0xFF28583B)
    }

    val logoRes = when (game) {
        GameOption.FREE_FIRE_INDIA -> R.drawable.logo_ff_india
        GameOption.FREE_FIRE_MAX -> R.drawable.logo_ff_max
        null -> null
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color.Black)
            .border(width = if (size >= 48.dp) 1.5.dp else 1.dp, color = rimColor, shape = shape),
    ) {
        if (logoRes != null) {
            Image(
                painter = painterResource(id = logoRes),
                contentDescription = game?.displayName ?: "Game logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                drawCircle(
                    color = Color(0xFF00FF66).copy(alpha = 0.55f),
                    radius = w * 0.26f,
                    style = Stroke(width = w * 0.05f),
                )
                drawCircle(
                    color = Color(0xFF00FF66),
                    radius = w * 0.08f,
                )
            }
        }
    }
}

/**
 * Distinct colorful accent color associated with each Feature Selection icon badge.
 */
fun featureBadgeAccent(feature: DemoFeatureOption): Color = when (feature) {
    DemoFeatureOption.AUTO_AIM -> Color(0xFF00FF66)
    DemoFeatureOption.HEADSHOT_EFFECT -> Color(0xFFFF4D4D)
    DemoFeatureOption.ESP_VISUAL -> Color(0xFF00E5FF)
    DemoFeatureOption.FLOATING_PANEL -> Color(0xFFB388FF)
    DemoFeatureOption.PERFORMANCE_MODE -> Color(0xFFFFC107)
}

/**
 * Glossy mini app-icon style badge for each Feature module.
 */
@Composable
fun FeatureMiniIconBadge(
    feature: DemoFeatureOption,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val accent = featureBadgeAccent(feature)
    val shape = RoundedCornerShape(size * 0.26f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), Color(0xFF090C0A)),
                )
            )
            .border(1.2.dp, accent.copy(alpha = 0.85f), shape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.16f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = this.size.minDimension / 2f

            when (feature) {
                DemoFeatureOption.AUTO_AIM -> {
                    drawCircle(accent, r * 0.72f, style = Stroke(w * 0.11f))
                    drawLine(accent, Offset(0f, cy), Offset(w * 0.28f, cy), w * 0.11f, StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.72f, cy), Offset(w, cy), w * 0.11f, StrokeCap.Round)
                    drawLine(accent, Offset(cx, 0f), Offset(cx, h * 0.28f), w * 0.11f, StrokeCap.Round)
                    drawLine(accent, Offset(cx, h * 0.72f), Offset(cx, h), w * 0.11f, StrokeCap.Round)
                    drawCircle(Color(0xFFFF3B30), r * 0.20f)
                }

                DemoFeatureOption.HEADSHOT_EFFECT -> {
                    drawCircle(accent, r * 0.82f, style = Stroke(w * 0.10f))
                    for (i in 0 until 8) {
                        val a = Math.toRadians(i * 45.0)
                        drawLine(
                            color = Color(0xFFFFD54F),
                            start = Offset(cx + (r * 0.42f * cos(a)).toFloat(), cy + (r * 0.42f * sin(a)).toFloat()),
                            end = Offset(cx + (r * 0.94f * cos(a)).toFloat(), cy + (r * 0.94f * sin(a)).toFloat()),
                            strokeWidth = w * 0.085f,
                            cap = StrokeCap.Round,
                        )
                    }
                    // Target head silhouette dot
                    drawCircle(accent, r * 0.30f, style = Fill)
                }

                DemoFeatureOption.ESP_VISUAL -> {
                    // Tactical ESP corner box + radar dot
                    val stroke = w * 0.11f
                    val arm = w * 0.28f
                    drawLine(accent, Offset(0f, 0f), Offset(arm, 0f), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(0f, 0f), Offset(0f, arm), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(w, 0f), Offset(w - arm, 0f), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(w, 0f), Offset(w, arm), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(0f, h), Offset(arm, h), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(0f, h), Offset(0f, h - arm), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(w, h), Offset(w - arm, h), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(w, h), Offset(w, h - arm), stroke, StrokeCap.Round)
                    drawCircle(Color(0xFF00FF66), r * 0.24f)
                    drawCircle(accent.copy(alpha = 0.5f), r * 0.50f, style = Stroke(w * 0.07f))
                }

                DemoFeatureOption.FLOATING_PANEL -> {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(0f, h * 0.12f),
                        size = Size(w, h * 0.76f),
                        cornerRadius = CornerRadius(w * 0.18f),
                        style = Stroke(w * 0.10f),
                    )
                    drawLine(accent, Offset(0f, h * 0.38f), Offset(w, h * 0.38f), w * 0.08f)
                    drawCircle(Color(0xFF00FF66), r * 0.12f, Offset(w * 0.22f, h * 0.25f))
                    drawCircle(Color(0xFFFFD54F), r * 0.12f, Offset(w * 0.42f, h * 0.25f))
                    drawRoundRect(
                        color = accent.copy(alpha = 0.9f),
                        topLeft = Offset(w * 0.18f, h * 0.54f),
                        size = Size(w * 0.40f, h * 0.14f),
                        cornerRadius = CornerRadius(w * 0.06f),
                    )
                    drawCircle(Color(0xFF00FF66), r * 0.15f, Offset(w * 0.76f, h * 0.61f))
                }

                DemoFeatureOption.PERFORMANCE_MODE -> {
                    drawArc(
                        color = accent.copy(alpha = 0.35f),
                        startAngle = 145f,
                        sweepAngle = 250f,
                        useCenter = false,
                        style = Stroke(w * 0.14f, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = accent,
                        startAngle = 145f,
                        sweepAngle = 195f,
                        useCenter = false,
                        style = Stroke(w * 0.14f, cap = StrokeCap.Round),
                    )
                    drawLine(
                        color = Color(0xFF00FF66),
                        start = Offset(cx, cy),
                        end = Offset(cx + r * 0.55f, cy - r * 0.42f),
                        strokeWidth = w * 0.11f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(Color.White, r * 0.14f)
                }
            }
        }
    }
}
