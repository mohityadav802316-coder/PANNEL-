package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DashboardTab
import com.example.data.DemoFeatureOption
import com.example.data.GameOption
import com.example.data.PermissionItem
import com.example.data.SystemSubSection
import com.example.ui.FeatureMiniIconBadge
import com.example.ui.GameAppIconBadge
import com.example.ui.HackerToggleButton
import com.example.ui.KeyValueTerminalRow
import com.example.ui.NeonGlowCard
import com.example.ui.StatusPill
import com.example.ui.TerminalSectionHeader
import com.example.ui.VglUiState
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.PanelSurfaceHigh
import com.example.ui.theme.StatusMissing
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun DashboardScreen(
    state: VglUiState,
    onMainTogglePressed: () -> Unit,
    onOpenTab: (DashboardTab) -> Unit,
    onOpenSystemSection: (SystemSubSection) -> Unit,
    onDismissBanner: () -> Unit,
    onDismissMissingDialog: () -> Unit,
    onOpenSettingsForMissing: () -> Unit,
    onChangeSelection: () -> Unit = {},
) {
    val allRequiredGranted = state.missingRequired.isEmpty()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        // 1. LARGE ON/OFF TOGGLE POSITIONED AT THE VERY TOP (Mandatory spec requirement)
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VGL PHYCHO PANNEL",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = 1.6.sp,
                            color = NeonGreen,
                        )
                        Text(
                            text = "OP // ${state.session.name.ifBlank { "100% TRUSTED OPERATOR" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TerminalTextSecondary,
                        )
                    }
                    StatusPill(
                        text = if (state.isMainToggleOn) "ACTIVE" else "100% TRUSTED",
                        color = if (state.isMainToggleOn) NeonGreenBright else NeonGreen,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                NeonGlowCard(
                    highlighted = state.isMainToggleOn || allRequiredGranted,
                    glowAccent = if (allRequiredGranted) NeonGreen else StatusWarning,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TerminalSectionHeader(
                            title = "MASTER CONTROL",
                            subtitle = if (state.isMainToggleOn) "STATE: ON" else "STATE: OFF",
                            accentColor = if (allRequiredGranted) NeonGreen else StatusWarning,
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        HackerToggleButton(
                            isOn = state.isMainToggleOn,
                            allRequiredGranted = allRequiredGranted,
                            pulseSpeedMs = state.config.pulseSpeedMs,
                            glowIntensity = state.config.glowIntensity,
                            onClick = onMainTogglePressed,
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (allRequiredGranted) {
                                "Tap ON to launch the dedicated full-screen Contact Activity."
                            } else {
                                "Missing ${state.missingRequired.size} required permission(s). Tap ON to view details & open Android Settings."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TerminalTextSecondary,
                            textAlign = TextAlign.Center,
                        )

                        if (!allRequiredGranted) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { onOpenTab(DashboardTab.PERMISSIONS) },
                                border = BorderStroke(1.dp, StatusWarning),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dashboard_fix_permissions_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = StatusWarning,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "OPEN PERMISSION CENTER",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusWarning,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Feedback Banner
        if (!state.statusBannerMessage.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PanelSurfaceHigh,
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.55f)),
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = state.statusBannerMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonGreenBright,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onDismissBanner) {
                            Text("OK", color = NeonGreen)
                        }
                    }
                }
            }
        }

        // Active Game & Feature UI Simulation Profile
        item {
            SelectedSimulationProfileCard(
                selectedGame = state.selectedGame,
                selectedFeature = state.selectedFeature,
                isToggleOn = state.isMainToggleOn,
                onChangeSelection = onChangeSelection,
                modifier = Modifier.widthIn(max = 600.dp),
            )
        }

        // 2. Hero Command Center Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TerminalBorder),
                color = VoidBlack,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .height(126.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vgl_banner_1797864488719),
                        contentDescription = "VGL PHYCHO PANNEL command center artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.62f),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        VoidBlack.copy(alpha = 0.90f),
                                        VoidBlack.copy(alpha = 0.52f),
                                        VoidBlack.copy(alpha = 0.85f),
                                    )
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                    ) {
                        Text(
                            text = "VGL",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            letterSpacing = 6.sp,
                            color = NeonGreen,
                        )
                        Text(
                            text = "PHYCHO PANNEL",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            letterSpacing = 2.6.sp,
                            color = TerminalTextPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "100% TRUSTED COMPANION",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreenBright,
                        )
                    }
                }
            }
        }

        // 3. Engine Status Card
        item {
            NeonGlowCard(
                modifier = Modifier.widthIn(max = 600.dp),
                onClick = { onOpenTab(DashboardTab.ENGINE) },
            ) {
                TerminalSectionHeader(
                    title = "ENGINE STATUS",
                    subtitle = if (state.engineStatus.isNativeSoLoaded) "NATIVE .SO" else "FALLBACK MODE",
                    accentColor = if (state.engineStatus.isNativeSoLoaded) NeonGreen else StatusWarning,
                )
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueTerminalRow("RUNTIME", state.engineStatus.runtimeBackend,
                    if (state.engineStatus.isNativeSoLoaded) NeonGreen else StatusWarning)
                KeyValueTerminalRow("STATE", state.engineStatus.stateLabel, NeonGreenBright)
                KeyValueTerminalRow("TARGET ABI", state.engineStatus.architecture)
                KeyValueTerminalRow(
                    "MODULES ONLINE",
                    "${state.engineStatus.featuresEnabled} / ${state.engineStatus.featuresTotal}",
                    NeonGreen,
                )
                KeyValueTerminalRow("ACTIVATIONS", "${state.engineStatus.activationCount} OK / ${state.engineStatus.blockedCount} BLOCKED")
            }
        }

        // 4. Quick Command Grid (Permissions, Engine, Config, Logs, Settings, About)
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            ) {
                TerminalSectionHeader(title = "COMMAND MODULES", subtitle = "100% TRUSTED SUITE")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    DashboardShortcutTile(
                        title = "Permission Center",
                        subtitle = if (allRequiredGranted) "All required OK" else "${state.missingRequired.size} missing",
                        icon = Icons.Rounded.Security,
                        accent = if (allRequiredGranted) NeonGreen else StatusWarning,
                        tag = "shortcut_permissions",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenTab(DashboardTab.PERMISSIONS) },
                    )
                    DashboardShortcutTile(
                        title = "Engine Manager",
                        subtitle = "${state.engineStatus.featuresEnabled} active",
                        icon = Icons.Rounded.DeveloperBoard,
                        accent = NeonGreen,
                        tag = "shortcut_engine",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenTab(DashboardTab.ENGINE) },
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    DashboardShortcutTile(
                        title = "Configuration",
                        subtitle = state.config.profileMode,
                        icon = Icons.Rounded.Tune,
                        accent = NeonGreenBright,
                        tag = "shortcut_config",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSystemSection(SystemSubSection.CONFIG) },
                    )
                    DashboardShortcutTile(
                        title = "Terminal Logs",
                        subtitle = "${state.logs.size} events",
                        icon = Icons.Rounded.Terminal,
                        accent = NeonGreen,
                        tag = "shortcut_logs",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenTab(DashboardTab.LOGS) },
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    DashboardShortcutTile(
                        title = "Settings",
                        subtitle = "Email & session",
                        icon = Icons.Rounded.Settings,
                        accent = TerminalTextSecondary,
                        tag = "shortcut_settings",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSystemSection(SystemSubSection.SETTINGS) },
                    )
                    DashboardShortcutTile(
                        title = "About",
                        subtitle = "v${state.engineStatus.version.substringBefore('-')}",
                        icon = Icons.Rounded.Info,
                        accent = TerminalTextSecondary,
                        tag = "shortcut_about",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSystemSection(SystemSubSection.ABOUT) },
                    )
                }
            }
        }
    }

    if (state.showMissingPermissionsDialog) {
        MissingPermissionsDialog(
            missingItems = state.missingRequired,
            onDismiss = onDismissMissingDialog,
            onOpenSettings = onOpenSettingsForMissing,
        )
    }
}

@Composable
private fun SelectedSimulationProfileCard(
    selectedGame: GameOption?,
    selectedFeature: DemoFeatureOption?,
    isToggleOn: Boolean,
    onChangeSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasSelection = selectedGame != null || selectedFeature != null
    val statusText = when {
        isToggleOn -> "DEMO ACTIVE"
        hasSelection -> "DEMO OFF • READY"
        else -> "UNSELECTED"
    }
    val statusColor = when {
        isToggleOn -> NeonGreenBright
        hasSelection -> NeonGreen
        else -> StatusWarning
    }

    NeonGlowCard(
        highlighted = hasSelection,
        glowAccent = statusColor,
        borderColor = statusColor.copy(alpha = 0.45f),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                TerminalSectionHeader(
                    title = "SIMULATION PROFILE",
                    accentColor = statusColor,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = statusText, color = statusColor)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Game chip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = VoidBlack.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, TerminalBorder),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(10.dp),
                ) {
                    GameAppIconBadge(
                        game = selectedGame,
                        size = 40.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GAME",
                            style = MaterialTheme.typography.labelSmall,
                            color = TerminalTextMuted,
                        )
                        Text(
                            text = selectedGame?.displayName ?: "Not Selected",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedGame != null) TerminalTextPrimary else TerminalTextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Feature chip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = VoidBlack.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, TerminalBorder),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(10.dp),
                ) {
                    if (selectedFeature != null) {
                        FeatureMiniIconBadge(
                            feature = selectedFeature,
                            size = 40.dp,
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonGreenBright.copy(alpha = 0.14f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "No feature selected",
                                tint = TerminalTextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FEATURE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TerminalTextMuted,
                        )
                        Text(
                            text = selectedFeature?.title ?: "Not Selected",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedFeature != null) TerminalTextPrimary else TerminalTextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (selectedFeature != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${selectedFeature.description} • UI simulation only (does not modify any real game).",
                style = MaterialTheme.typography.bodySmall,
                color = TerminalTextSecondary,
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Select a Game & Feature profile for this UI simulation panel. No real game is modified.",
                style = MaterialTheme.typography.bodySmall,
                color = TerminalTextSecondary,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onChangeSelection,
            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dashboard_change_selection_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hasSelection) "CHANGE GAME / FEATURE" else "SELECT GAME & FEATURE",
                style = MaterialTheme.typography.labelLarge,
                color = NeonGreen,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun DashboardShortcutTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PanelSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, TerminalBorder),
        modifier = modifier
            .height(92.dp)
            .testTag(tag),
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f)),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TerminalTextMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 14.sp),
                    color = TerminalTextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MissingPermissionsDialog(
    missingItems: List<PermissionItem>,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelSurface,
        titleContentColor = StatusWarning,
        textContentColor = TerminalTextPrimary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = "Missing permissions warning",
                tint = StatusWarning,
                modifier = Modifier.size(30.dp),
            )
        },
        title = {
            Text(
                text = "PERMISSIONS REQUIRED",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.2.sp,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Main toggle remains OFF until all required Android permissions are granted:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TerminalTextSecondary,
                )
                missingItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VoidBlack,
                        border = BorderStroke(1.dp, StatusMissing.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "• ${item.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = StatusMissing,
                            )
                            Text(
                                text = item.apiName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TerminalTextMuted,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenSettings,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = VoidBlack,
                ),
                modifier = Modifier.testTag("dialog_open_settings_button"),
            ) {
                Text("OPEN SETTINGS", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", color = TerminalTextSecondary)
            }
        },
    )
}
