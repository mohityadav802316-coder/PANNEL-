package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CyberGridBackdrop
import com.example.ui.StatusPill
import com.example.ui.VglBrandEmblem
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextSecondary

@Composable
fun SplashScreen(
    progress: Float,
    statusText: String,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 360),
        label = "splash_progress",
    )

    CyberGridBackdrop(
        showMatrixArt = true,
        showScanlines = true,
        glowIntensity = 0.9f,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp),
        ) {
            VglBrandEmblem(size = 116.dp, pulseEnabled = true, glowIntensity = 1f)

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "VGL",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 44.sp,
                letterSpacing = 10.sp,
                color = NeonGreen,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "PHYCHO PANNEL",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 4.sp,
                color = NeonGreenBright,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            StatusPill(text = "OFFLINE COMPANION DEMO", color = NeonGreen)

            Spacer(modifier = Modifier.height(44.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
            ) {
                Text(
                    text = statusText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = TerminalTextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PanelSurface,
                    border = BorderStroke(1.dp, TerminalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(DarkGreenAccent, NeonGreen, NeonGreenBright)
                                    )
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${(animatedProgress * 100).toInt()}%  •  NO CLOUD  •  NO FIREBASE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TerminalTextMuted,
                )
            }
        }
    }
}
