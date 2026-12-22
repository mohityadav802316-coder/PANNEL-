package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DemoFeatureOption
import com.example.data.GameOption
import com.example.ui.GameAppIconBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

fun featureOptionIcon(feature: DemoFeatureOption): ImageVector = when (feature) {
    DemoFeatureOption.AUTO_AIM -> Icons.Rounded.Adjust
    DemoFeatureOption.HEADSHOT_EFFECT -> Icons.Rounded.TrackChanges
    DemoFeatureOption.ESP_VISUAL -> Icons.Rounded.Radar
    DemoFeatureOption.FLOATING_PANEL -> Icons.Rounded.DashboardCustomize
    DemoFeatureOption.PERFORMANCE_MODE -> Icons.Rounded.Speed
}

private fun featureIllustrationRes(feature: DemoFeatureOption): Int = when (feature) {
    DemoFeatureOption.AUTO_AIM -> R.drawable.feat_auto_aim_1797918505000
    DemoFeatureOption.HEADSHOT_EFFECT -> R.drawable.feat_headshot_1797918507616
    DemoFeatureOption.ESP_VISUAL -> R.drawable.feat_esp_radar_1797918507177
    DemoFeatureOption.FLOATING_PANEL -> R.drawable.feat_floating_ui_1797918508297
    DemoFeatureOption.PERFORMANCE_MODE -> R.drawable.feat_performance_1797918506510
}

private fun featureReferenceSubtitle(feature: DemoFeatureOption): String = when (feature) {
    DemoFeatureOption.AUTO_AIM -> "Aim interface simulation"
    DemoFeatureOption.HEADSHOT_EFFECT -> "Visual effects simulation"
    DemoFeatureOption.ESP_VISUAL -> "Radar interface simulation"
    DemoFeatureOption.FLOATING_PANEL -> "Floating UI demonstration"
    DemoFeatureOption.PERFORMANCE_MODE -> "Performance dashboard"
}

private fun chamferShape(cutPx: Float): Shape = GenericShape { size, _ ->
    val c = cutPx.coerceAtMost(minOf(size.width, size.height) * 0.45f)
    moveTo(c, 0f)
    lineTo(size.width - c, 0f)
    lineTo(size.width, c)
    lineTo(size.width, size.height - c)
    lineTo(size.width - c, size.height)
    lineTo(c, size.height)
    lineTo(0f, size.height - c)
    lineTo(0f, c)
    close()
}

private fun drawChamferBorderPath(w: Float, h: Float, cut: Float, inset: Float = 0f): Path {
    val c = cut.coerceAtMost(minOf(w, h) * 0.45f)
    val l = inset
    val t = inset
    val r = w - inset
    val b = h - inset
    return Path().apply {
        moveTo(l + c, t)
        lineTo(r - c, t)
        lineTo(r, t + c)
        lineTo(r, b - c)
        lineTo(r - c, b)
        lineTo(l + c, b)
        lineTo(l, b - c)
        lineTo(l, t + c)
        close()
    }
}

@Composable
fun FeatureSelectionScreen(
    selectedGame: GameOption?,
    selectedFeature: DemoFeatureOption?,
    onSelectFeature: (DemoFeatureOption) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onOpenSettings: () -> Unit = onBack,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Pure AMOLED cyberpunk green ambient edge glow (no screenshot background)
        CyberEdgeGlowBackground(modifier = Modifier.fillMaxSize())

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            // Top Header: Crown VGL Psycho Panel | STEP 02 / 02 | Settings
            CyberTopHeader(
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            )

            // Scrollable main content so nothing ever clips on small or tall displays
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 2.dp,
                    // Extra bottom breathing room so card 05 clears the global floating CONTACT INFO button
                    bottom = 56.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                // Hero title: SELECT MODULE + accent subtitle
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 2.dp),
                    ) {
                        Text(
                            text = "SELECT MODULE",
                            style = TextStyle(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 27.sp,
                                letterSpacing = 1.6.sp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFFFFF),
                                        Color(0xFFD6FFE6),
                                        Color(0xFF00FF66),
                                    )
                                ),
                            ),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(0.90f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.5.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, NeonGreen.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            Text(
                                text = "  Choose one module to continue  ",
                                fontFamily = SpaceGroteskFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = NeonGreenBright,
                                maxLines = 1,
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.5.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(NeonGreen.copy(alpha = 0.85f), Color.Transparent)
                                        )
                                    )
                            )
                        }
                    }
                }

                // Selected Game glowing chamfered banner
                item {
                    SelectedGameBanner(
                        selectedGame = selectedGame,
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }

                // 5 chamfered cyberpunk feature cards (line-by-line, single select)
                itemsIndexed(
                    items = DemoFeatureOption.entries,
                    key = { _, feature -> feature.id },
                ) { index, feature ->
                    CyberFeatureCard(
                        numberLabel = String.format("%02d.", index + 1),
                        feature = feature,
                        subtitle = featureReferenceSubtitle(feature),
                        isSelected = selectedFeature == feature,
                        onClick = { onSelectFeature(feature) },
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }
            }

            // Bottom Chamfered BACK / NEXT Bar + Footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.82f),
                                Color.Black,
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                ) {
                    CyberActionButton(
                        text = "BACK",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                        filled = false,
                        enabled = true,
                        onClick = onBack,
                        modifier = Modifier
                            .weight(0.40f)
                            .height(50.dp)
                            .testTag("feature_select_back_button"),
                    )

                    CyberActionButton(
                        text = "NEXT",
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        filled = true,
                        enabled = selectedFeature != null,
                        onClick = onNext,
                        modifier = Modifier
                            .weight(0.60f)
                            .height(50.dp)
                            .testTag("feature_select_next_button"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(NeonGreen.copy(alpha = 0.45f))
                    )
                    Text(
                        text = "  VGL Psycho Panel  •  Premium Gaming Experience  ",
                        fontFamily = SpaceGroteskFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = NeonGreenBright.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(NeonGreen.copy(alpha = 0.45f))
                    )
                }
            }
        }
    }
}

@Composable
private fun CyberEdgeGlowBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(color = Color.Black)

        // Subtle emerald neon atmospheric glow at left/right edges matching reference
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00FF66).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(0f, h * 0.24f),
                radius = w * 0.55f,
            ),
            radius = w * 0.55f,
            center = Offset(0f, h * 0.24f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00FF66).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w, h * 0.26f),
                radius = w * 0.55f,
            ),
            radius = w * 0.55f,
            center = Offset(w, h * 0.26f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00D654).copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * 0.08f, h * 0.88f),
                radius = w * 0.52f,
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.08f, h * 0.88f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00D654).copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * 0.94f, h * 0.86f),
                radius = w * 0.52f,
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.94f, h * 0.86f),
        )

        // Crisp subtle diagonal HUD divider lines under top bar
        drawLine(
            color = Color(0xFF00FF66).copy(alpha = 0.35f),
            start = Offset(0f, h * 0.09f),
            end = Offset(w * 0.20f, h * 0.09f),
            strokeWidth = 1.5.dp.toPx(),
        )
        drawLine(
            color = Color(0xFF00FF66).copy(alpha = 0.35f),
            start = Offset(w * 0.80f, h * 0.09f),
            end = Offset(w, h * 0.09f),
            strokeWidth = 1.5.dp.toPx(),
        )
    }
}

@Composable
private fun CyberTopHeader(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val stepCutPx = with(density) { 10.dp.toPx() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier,
    ) {
        // Left: Crown + VGL Psycho Panel
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            VglCrownIcon(modifier = Modifier.size(30.dp))
            Column {
                Text(
                    text = "VGL",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp,
                    color = Color.White,
                    lineHeight = 15.sp,
                )
                Text(
                    text = "Psycho Panel",
                    fontFamily = SpaceGroteskFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = Color(0xFFD6FFE6),
                    lineHeight = 11.sp,
                )
            }
        }

        // Center: Chamfered STEP 02 / 02 pill
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(chamferShape(stepCutPx))
                .background(Color(0xFF021107))
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val path = drawChamferBorderPath(size.width, size.height, stepCutPx, 1f)
                drawPath(path, color = NeonGreen, style = Stroke(width = 1.5.dp.toPx()))
            }
            Text(
                text = "STEP 02 / 02",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = NeonGreenBright,
            )
        }

        // Right: Settings / Permissions shortcut (48.dp touch target)
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier.weight(1f),
        ) {
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("feature_select_top_back"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Open Permissions Settings",
                    tint = NeonGreen,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun VglCrownIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val crown = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.06f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.94f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.72f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF9BFF00), Color(0xFF00FF66))
            ),
        )
        drawRect(
            color = Color(0xFF00FF66),
            topLeft = Offset(w * 0.16f, h * 0.78f),
            size = Size(w * 0.68f, h * 0.12f),
        )
        // Small center cutout diamond
        val gem = Path().apply {
            moveTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.56f, h * 0.55f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.44f, h * 0.55f)
            close()
        }
        drawPath(gem, color = Color(0xFF071B0E))
    }
}

@Composable
private fun SelectedGameBanner(
    selectedGame: GameOption?,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val outerCutPx = with(density) { 12.dp.toPx() }
    val innerCutPx = with(density) { 7.dp.toPx() }
    val gameTitle = selectedGame?.displayName?.uppercase() ?: "NO GAME SELECTED"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = chamferShape(outerCutPx),
                ambientColor = NeonGreen.copy(alpha = 0.40f),
                spotColor = NeonGreen.copy(alpha = 0.55f),
            )
            .clip(chamferShape(outerCutPx))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF04220E),
                        Color(0xFF020C06),
                        Color(0xFF052410),
                    )
                )
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val outerPath = drawChamferBorderPath(size.width, size.height, outerCutPx, 1.5f)
            drawPath(outerPath, color = NeonGreen, style = Stroke(width = 2.dp.toPx()))
            val innerPath = drawChamferBorderPath(size.width, size.height, outerCutPx * 0.8f, 5.dp.toPx())
            drawPath(innerPath, color = NeonGreen.copy(alpha = 0.30f), style = Stroke(width = 1.dp.toPx()))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            GameAppIconBadge(
                game = selectedGame,
                size = 38.dp,
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = gameTitle,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 14.sp,
                letterSpacing = 0.7.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            // Stylized edition accent stripes (tricolor for FF India, gold/orange for FF MAX)
            if (selectedGame != null) {
                EditionRibbonAccent(
                    game = selectedGame,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(34.dp)
                        .height(24.dp),
                )
            }

            // Right chamfered SELECTED GAME pill with checkmark
            Box(
                modifier = Modifier
                    .clip(chamferShape(innerCutPx))
                    .background(Color(0xFF02160A))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val p = drawChamferBorderPath(size.width, size.height, innerCutPx, 1f)
                    drawPath(p, color = NeonGreen.copy(alpha = 0.9f), style = Stroke(width = 1.2.dp.toPx()))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "SELECTED",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 8.sp,
                            color = NeonGreenBright,
                            lineHeight = 9.sp,
                        )
                        Text(
                            text = "GAME",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 9.sp,
                            color = Color.White,
                            lineHeight = 10.sp,
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(NeonGreen),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected game",
                            tint = Color.Black,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditionRibbonAccent(
    game: GameOption,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val skew = w * 0.24f
        when (game) {
            GameOption.FREE_FIRE_INDIA -> {
                val bandH = h / 3f
                val saffron = Path().apply {
                    moveTo(skew, 0f)
                    lineTo(w, 0f)
                    lineTo(w - skew * 0.4f, bandH)
                    lineTo(skew * 0.6f, bandH)
                    close()
                }
                val white = Path().apply {
                    moveTo(skew * 0.6f, bandH)
                    lineTo(w - skew * 0.4f, bandH)
                    lineTo(w - skew * 0.7f, bandH * 2f)
                    lineTo(skew * 0.3f, bandH * 2f)
                    close()
                }
                val green = Path().apply {
                    moveTo(skew * 0.3f, bandH * 2f)
                    lineTo(w - skew * 0.7f, bandH * 2f)
                    lineTo(w - skew, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(saffron, Color(0xFFFF9933))
                drawPath(white, Color.White)
                drawPath(green, Color(0xFF138808))
                drawCircle(
                    color = Color(0xFF1A43BF),
                    radius = bandH * 0.38f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            GameOption.FREE_FIRE_MAX -> {
                val topBand = Path().apply {
                    moveTo(skew, 0f)
                    lineTo(w, 0f)
                    lineTo(w - skew * 0.5f, h * 0.46f)
                    lineTo(skew * 0.5f, h * 0.46f)
                    close()
                }
                val botBand = Path().apply {
                    moveTo(skew * 0.45f, h * 0.54f)
                    lineTo(w - skew * 0.55f, h * 0.54f)
                    lineTo(w - skew, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(topBand, Color(0xFFFFD54F))
                drawPath(botBand, Color(0xFFFF6D00))
            }
        }
    }
}

@Composable
private fun CyberFeatureCard(
    numberLabel: String,
    feature: DemoFeatureOption,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val cutPx = with(density) { 12.dp.toPx() }
    val shape = chamferShape(cutPx)

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) NeonGreenBright else NeonGreen.copy(alpha = 0.52f),
        label = "cyber_card_border",
    )
    val bgStart by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF072B13) else Color(0xFF030B06),
        label = "cyber_card_bg_start",
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.012f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "cyber_card_scale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = if (isSelected) 10.dp else 0.dp,
                shape = shape,
                ambientColor = NeonGreen.copy(alpha = if (isSelected) 0.55f else 0f),
                spotColor = NeonGreen.copy(alpha = if (isSelected) 0.65f else 0f),
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        bgStart,
                        Color(0xFF020704),
                        if (isSelected) Color(0xFF062511) else Color(0xFF020905),
                    )
                )
            )
            .clickable(onClick = onClick)
            .testTag("feature_card_${feature.id}"),
    ) {
        // Metallic double chamfered glowing border
        Canvas(modifier = Modifier.matchParentSize()) {
            val outer = drawChamferBorderPath(size.width, size.height, cutPx, 1.5f)
            drawPath(
                path = outer,
                color = borderColor,
                style = Stroke(width = if (isSelected) 2.2.dp.toPx() else 1.4.dp.toPx()),
            )
            val inner = drawChamferBorderPath(size.width, size.height, cutPx * 0.78f, 4.5.dp.toPx())
            drawPath(
                path = inner,
                color = NeonGreen.copy(alpha = if (isSelected) 0.45f else 0.16f),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            // High-quality 3D Illustration (local bundled asset, pitch-black background blends seamlessly)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .fillMaxHeight()
                    .background(Color.Black.copy(alpha = 0.2f)),
            ) {
                Image(
                    painter = painterResource(id = featureIllustrationRes(feature)),
                    contentDescription = "${feature.title} 3D illustration",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Numbered italic title + subtitle
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "$numberLabel ${feature.title}",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.5.sp,
                    letterSpacing = 0.4.sp,
                    color = if (isSelected) Color.White else Color(0xFFF0FFF5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontFamily = SpaceGroteskFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    color = if (isSelected) Color(0xFFB5F5CC) else Color(0xFF8EA89A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Triple neon chevrons >>>
            Text(
                text = "»»»",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = NeonGreen.copy(alpha = if (isSelected) 1f else 0.55f),
                modifier = Modifier.padding(horizontal = 6.dp),
            )

            // Circular Selection Radio / Solid Neon Checkmark
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) NeonGreenBright else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (isSelected) NeonGreenBright else NeonGreen.copy(alpha = 0.85f),
                        shape = CircleShape,
                    ),
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.Black,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CyberActionButton(
    text: String,
    filled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val density = LocalDensity.current
    val cutPx = with(density) { 10.dp.toPx() }
    val shape = chamferShape(cutPx)

    val contentColor = when {
        filled && enabled -> Color(0xFF001407)
        filled && !enabled -> Color(0xFF4F7A5E)
        else -> Color.White
    }

    val backgroundBrush = when {
        filled && enabled -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF00FF66), Color(0xFF28FF7E), Color(0xFF00E055))
        )
        filled && !enabled -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF0C2615), Color(0xFF0A1D11))
        )
        else -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF041108), Color(0xFF020704))
        )
    }

    val borderStrokeColor = when {
        filled && enabled -> Color(0xFFA8FFCA)
        filled && !enabled -> NeonGreen.copy(alpha = 0.25f)
        else -> NeonGreen.copy(alpha = 0.80f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(
                elevation = if (filled && enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = NeonGreen.copy(alpha = 0.65f),
                spotColor = NeonGreen.copy(alpha = 0.75f),
            )
            .clip(shape)
            .background(backgroundBrush)
            .alpha(if (enabled) 1f else 0.78f)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val path = drawChamferBorderPath(size.width, size.height, cutPx, 1.5f)
            drawPath(path, color = borderStrokeColor, style = Stroke(width = 1.6.dp.toPx()))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 15.sp,
                letterSpacing = 1.2.sp,
                color = contentColor,
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}
