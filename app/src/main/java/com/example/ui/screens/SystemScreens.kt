package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DemoUserSession
import com.example.data.EngineConfig
import com.example.data.EngineStatus
import com.example.data.SystemSubSection
import com.example.ui.KeyValueTerminalRow
import com.example.ui.NeonGlowCard
import com.example.ui.TerminalSectionHeader
import com.example.ui.VglBrandEmblem
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.StatusMissing
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun SystemScreen(
    subSection: SystemSubSection,
    session: DemoUserSession,
    config: EngineConfig,
    engineStatus: EngineStatus,
    contactEmail: String,
    onOpenSubSection: (SystemSubSection) -> Unit,
    onUpdateConfig: ((EngineConfig) -> EngineConfig) -> Unit,
    onResetConfig: () -> Unit,
    onSaveContactEmail: (String) -> Unit,
    onLogout: () -> Unit,
    onClearAllLocalData: () -> Unit,
) {
    when (subSection) {
        SystemSubSection.HOME -> SystemHubContent(
            session = session,
            onOpenSubSection = onOpenSubSection,
            onLogout = onLogout,
        )
        SystemSubSection.CONFIG -> ConfigContent(
            config = config,
            onBack = { onOpenSubSection(SystemSubSection.HOME) },
            onUpdateConfig = onUpdateConfig,
            onResetConfig = onResetConfig,
        )
        SystemSubSection.SETTINGS -> SettingsContent(
            session = session,
            contactEmail = contactEmail,
            onBack = { onOpenSubSection(SystemSubSection.HOME) },
            onSaveContactEmail = onSaveContactEmail,
            onLogout = onLogout,
            onClearAllLocalData = onClearAllLocalData,
        )
        SystemSubSection.ABOUT -> AboutContent(
            engineStatus = engineStatus,
            onBack = { onOpenSubSection(SystemSubSection.HOME) },
        )
    }
}

@Composable
private fun SystemHubContent(
    session: DemoUserSession,
    onOpenSubSection: (SystemSubSection) -> Unit,
    onLogout: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "OPERATOR SESSION", subtitle = "LOCAL ONLY")
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueTerminalRow("NAME", session.name.ifBlank { "100% TRUSTED Operator" }, NeonGreenBright)
                KeyValueTerminalRow("MOBILE", session.mobile.ifBlank { "Local Only" })
                KeyValueTerminalRow("AUTH TYPE", "LOCAL 100% TRUSTED (UNVERIFIED)", StatusWarning)
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            ) {
                SystemMenuRow(
                    title = "Local Configuration",
                    subtitle = "HUD profile, glow intensity, scanlines & pulse speed",
                    icon = Icons.Rounded.Tune,
                    tag = "system_open_config",
                    onClick = { onOpenSubSection(SystemSubSection.CONFIG) },
                )
                SystemMenuRow(
                    title = "Settings",
                    subtitle = "Contact Activity email placeholder, session & data reset",
                    icon = Icons.Rounded.Settings,
                    tag = "system_open_settings",
                    onClick = { onOpenSubSection(SystemSubSection.SETTINGS) },
                )
                SystemMenuRow(
                    title = "About VGL PHYCHO PANNEL",
                    subtitle = "Architecture, 100% TRUSTED isolation & independent notice",
                    icon = Icons.Rounded.Info,
                    tag = "system_open_about",
                    onClick = { onOpenSubSection(SystemSubSection.ABOUT) },
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("system_logout_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = StatusWarning,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LOG OUT LOCAL 100% TRUSTED",
                    style = MaterialTheme.typography.labelLarge,
                    color = StatusWarning,
                )
            }
        }
    }
}

@Composable
private fun SystemMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    NeonGlowCard(onClick = onClick, modifier = Modifier.testTag(tag)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = TerminalTextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TerminalTextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TerminalTextMuted,
            )
        }
    }
}

@Composable
private fun SubSectionHeader(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Navigate back",
                tint = NeonGreen,
            )
        }
        Text(
            text = title,
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 1.5.sp,
            color = NeonGreen,
        )
    }
}

@Composable
private fun ConfigContent(
    config: EngineConfig,
    onBack: () -> Unit,
    onUpdateConfig: ((EngineConfig) -> EngineConfig) -> Unit,
    onResetConfig: () -> Unit,
) {
    val profiles = listOf("BALANCED_HUD", "STEALTH_MINIMAL", "OVERDRIVE_GLOW")

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item { SubSectionHeader("LOCAL CONFIGURATION", onBack) }

        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "HUD PROFILE")
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profiles.forEach { profile ->
                        FilterChip(
                            selected = config.profileMode == profile,
                            onClick = { onUpdateConfig { it.copy(profileMode = profile) } },
                            label = { Text(profile) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkGreenAccent,
                                selectedLabelColor = NeonGreen,
                                labelColor = TerminalTextSecondary,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "VISUAL & ENGINE TUNING")
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "NEON GLOW INTENSITY: ${(config.glowIntensity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreenBright,
                )
                Slider(
                    value = config.glowIntensity,
                    onValueChange = { value -> onUpdateConfig { it.copy(glowIntensity = value) } },
                    valueRange = 0.3f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonGreen,
                        activeTrackColor = NeonGreen,
                        inactiveTrackColor = DarkGreenAccent,
                    ),
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RADAR PULSE PERIOD: ${config.pulseSpeedMs} ms",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreenBright,
                )
                Slider(
                    value = config.pulseSpeedMs.toFloat(),
                    onValueChange = { value -> onUpdateConfig { it.copy(pulseSpeedMs = value.toInt()) } },
                    valueRange = 800f..3200f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonGreen,
                        activeTrackColor = NeonGreen,
                        inactiveTrackColor = DarkGreenAccent,
                    ),
                )

                Spacer(modifier = Modifier.height(8.dp))
                ConfigToggleRow(
                    title = "Terminal Scanline FX",
                    subtitle = "Render CRT scanlines inside the app backdrop",
                    checked = config.scanlineFx,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(scanlineFx = checked) } },
                )
                ConfigToggleRow(
                    title = "Verbose Diagnostic Logs",
                    subtitle = "Record detailed state transitions in ring buffer",
                    checked = config.verboseLogs,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(verboseLogs = checked) } },
                )
                ConfigToggleRow(
                    title = "Auto-Recheck Permissions",
                    subtitle = "Re-audit Android permissions every time app resumes",
                    checked = config.autoRecheckPerms,
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(autoRecheckPerms = checked) } },
                )

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onResetConfig,
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = NeonGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RESTORE DEFAULTS", color = NeonGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConfigToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = TerminalTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TerminalTextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidBlack,
                checkedTrackColor = NeonGreen,
                uncheckedThumbColor = TerminalTextMuted,
                uncheckedTrackColor = DarkGreenAccent,
            ),
        )
    }
}

@Composable
private fun SettingsContent(
    session: DemoUserSession,
    contactEmail: String,
    onBack: () -> Unit,
    onSaveContactEmail: (String) -> Unit,
    onLogout: () -> Unit,
    onClearAllLocalData: () -> Unit,
) {
    var draftEmail by remember(contactEmail) { mutableStateOf(contactEmail) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item { SubSectionHeader("SETTINGS", onBack) }

        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "CONTACT SCREEN EMAIL")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Displayed prominently on the full-screen Contact Activity when the main toggle activates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TerminalTextSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = draftEmail,
                    onValueChange = { draftEmail = it },
                    leadingIcon = {
                        Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = NeonGreen)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = TerminalBorder,
                        focusedTextColor = TerminalTextPrimary,
                        unfocusedTextColor = TerminalTextPrimary,
                        cursorColor = NeonGreen,
                        focusedContainerColor = ObsidianSurface,
                        unfocusedContainerColor = ObsidianSurface,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_email_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSaveContactEmail(draftEmail) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = VoidBlack,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_email_button"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SAVE EMAIL LOCALLY", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "SESSION & STORAGE")
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueTerminalRow("OPERATOR", session.name.ifBlank { "None" })
                KeyValueTerminalRow("STORAGE", "SharedPreferences (100% TRUSTED)")
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, StatusWarning),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = StatusWarning)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CLEAR 100% TRUSTED LOGIN", color = StatusWarning, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClearAllLocalData,
                    border = BorderStroke(1.dp, StatusMissing),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = StatusMissing)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WIPE ALL LOCAL DATA", color = StatusMissing, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AboutContent(
    engineStatus: EngineStatus,
    onBack: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item { SubSectionHeader("ABOUT", onBack) }

        item {
            NeonGlowCard(highlighted = true, modifier = Modifier.widthIn(max = 600.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    VglBrandEmblem(size = 84.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "VGL PHYCHO PANNEL",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp,
                        color = NeonGreen,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Independent Gaming Companion • 100% TRUSTED",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonGreenBright,
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                KeyValueTerminalRow("ENGINE VERSION", engineStatus.version, NeonGreen)
                KeyValueTerminalRow("RUNTIME BRIDGE", engineStatus.runtimeBackend)
                KeyValueTerminalRow("ABI", engineStatus.architecture)
                KeyValueTerminalRow("NETWORK ACCESS", "NONE (0 permissions)", NeonGreen)
                KeyValueTerminalRow("FIREBASE / CLOUD", "DISABLED", NeonGreen)
            }
        }

        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "COMPLIANCE DISCLOSURE")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "VGL PHYCHO PANNEL is an independent 100% TRUSTED companion built with Kotlin, Jetpack Compose, real Android permission APIs, and a bundled C++17 JNI engine architecture under app/src/main/cpp/.\n\nThis application does NOT connect to, modify, inject into, inspect, or automate Free Fire or any third-party app or game. Login is strictly local storage and is not verified identity authentication.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TerminalTextSecondary,
                )
            }
        }
    }
}
