package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameOption
import com.example.ui.CyberGridBackdrop
import com.example.ui.StatusPill
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun GameSelectionScreen(
    selectedGame: GameOption?,
    onSelectGame: (GameOption) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    CyberGridBackdrop(
        showMatrixArt = true,
        showScanlines = true,
        glowIntensity = 0.85f,
        modifier = Modifier.background(Color.Black),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .windowInsetsPadding(WindowInsets.statusBars),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("game_select_top_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = NeonGreen,
                    )
                }
                StatusPill(text = "STEP 1 / 2", color = NeonGreenBright)
                Spacer(modifier = Modifier.width(48.dp))
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                    ) {
                        Text(
                            text = "SIMULATOR SELECTION",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            letterSpacing = 2.2.sp,
                            color = NeonGreen,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Select one simulator profile before choosing a demo feature.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TerminalTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                items(GameOption.entries, key = { it.id }) { game ->
                    GameOptionCard(
                        game = game,
                        isSelected = selectedGame == game,
                        onClick = { onSelectGame(game) },
                        modifier = Modifier.widthIn(max = 600.dp),
                    )
                }

                item {
                    Text(
                        text = "Visual simulation profile only • No external game connection or modification",
                        style = MaterialTheme.typography.labelSmall,
                        color = TerminalTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                }
            }

            // Bottom Back / Next bar
            Surface(
                color = Color.Black.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, TerminalBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        border = BorderStroke(1.dp, TerminalBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.42f)
                            .height(50.dp)
                            .testTag("game_select_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = TerminalTextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BACK",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TerminalTextPrimary,
                        )
                    }

                    Button(
                        onClick = onNext,
                        enabled = selectedGame != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = VoidBlack,
                            disabledContainerColor = DarkGreenAccent.copy(alpha = 0.45f),
                            disabledContentColor = TerminalTextMuted,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.58f)
                            .height(50.dp)
                            .testTag("game_select_next_button"),
                    ) {
                        Text(
                            text = "NEXT",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 1.6.sp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameOptionCard(
    game: GameOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val logoRes = when (game) {
        GameOption.FREE_FIRE_INDIA -> R.drawable.logo_ff_india
        GameOption.FREE_FIRE_MAX -> R.drawable.logo_ff_max
    }
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) NeonGreen else TerminalBorder,
        label = "game_card_border",
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.015f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "game_card_scale",
    )
    val shape = RoundedCornerShape(18.dp)
    val iconShape = RoundedCornerShape(28.dp)

    Surface(
        shape = shape,
        color = Color.Black,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        tonalElevation = if (isSelected) 6.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Pure Black AMOLED showcase displaying only the original high-resolution rounded app icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (isSelected) NeonGreen.copy(alpha = 0.22f) else DarkGreenAccent.copy(alpha = 0.14f),
                                Color.Black,
                            )
                        )
                    ),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(156.dp)
                        .clip(iconShape)
                        .background(Color.Black)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) NeonGreen else TerminalBorder,
                            shape = iconShape,
                        ),
                ) {
                    Image(
                        painter = painterResource(id = logoRes),
                        contentDescription = "${game.displayName} official logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Top-left edition badge
                StatusPill(
                    text = game.badge,
                    color = if (isSelected) NeonGreenBright else NeonGreen,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                )

                // Top-right selection badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.5.dp, borderColor, CircleShape),
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) NeonGreen else TerminalTextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Footer info row with title, subtitle, and status pill (identical height on both cards)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isSelected) DarkGreenAccent.copy(alpha = 0.42f) else PanelSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.displayName,
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = if (isSelected) NeonGreenBright else TerminalTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = game.subtitle,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TerminalTextSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                StatusPill(
                    text = if (isSelected) "SELECTED" else "TAP",
                    color = if (isSelected) NeonGreen else TerminalTextMuted,
                )
            }
        }
    }
}
