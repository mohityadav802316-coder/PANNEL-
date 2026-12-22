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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EngineFeature
import com.example.data.EngineStatus
import com.example.ui.KeyValueTerminalRow
import com.example.ui.NeonGlowCard
import com.example.ui.StatusPill
import com.example.ui.TerminalSectionHeader
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.PanelSurfaceHigh
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun EngineManagerScreen(
    status: EngineStatus,
    features: List<EngineFeature>,
    onToggleFeature: (String, Boolean) -> Unit,
) {
    val modules = listOf(
        "Core Engine" to "core_engine.cpp",
        "Feature Manager" to "feature_manager.cpp",
        "Configuration Manager" to "config_manager.cpp",
        "State Manager" to "state_manager.cpp",
        "Logger" to "logger.cpp",
        "JNI Bridge" to "jni_bridge.cpp",
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            NeonGlowCard(
                highlighted = status.isNativeSoLoaded,
                glowAccent = if (status.isNativeSoLoaded) NeonGreen else StatusWarning,
                modifier = Modifier.widthIn(max = 600.dp),
            ) {
                TerminalSectionHeader(
                    title = "NATIVE ENGINE MANAGER",
                    subtitle = if (status.isNativeSoLoaded) "JNI ACTIVE" else "FALLBACK",
                    accentColor = if (status.isNativeSoLoaded) NeonGreen else StatusWarning,
                )
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueTerminalRow(
                    "BACKEND",
                    status.runtimeBackend,
                    if (status.isNativeSoLoaded) NeonGreen else StatusWarning,
                )
                KeyValueTerminalRow("ENGINE VERSION", status.version, NeonGreenBright)
                KeyValueTerminalRow("STATE", status.stateLabel, NeonGreen)
                KeyValueTerminalRow("ABI ARCHITECTURE", status.architecture)
                KeyValueTerminalRow("ISOLATION", "IN-PROCESS ONLY", NeonGreen)
                if (!status.isNativeSoLoaded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PanelSurfaceHigh,
                        border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Note: Complete C++17 & CMake sources are bundled in app/src/main/cpp/. This build host has no NDK/CMake installed, so the identical Kotlin fallback bridge is transparently active. Opening in Android Studio with NDK compiles libvgl_engine.so automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TerminalTextSecondary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }

        item {
            NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
                TerminalSectionHeader(title = "C++ MODULE ARCHITECTURE", subtitle = "6 MODULES")
                Spacer(modifier = Modifier.height(8.dp))
                modules.forEach { (name, file) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleLarge,
                                color = TerminalTextPrimary,
                            )
                            Text(
                                text = "app/src/main/cpp/$file",
                                style = MaterialTheme.typography.labelSmall,
                                color = TerminalTextMuted,
                            )
                        }
                        StatusPill(
                            text = if (status.isNativeSoLoaded) "LINKED" else "SOURCE",
                            color = if (status.isNativeSoLoaded) NeonGreen else StatusWarning,
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                TerminalSectionHeader(
                    title = "INTERNAL 100% TRUSTED MODULES",
                    subtitle = "${features.count { it.enabled }}/${features.size} ON",
                )
            }
        }

        items(features, key = { it.id }) { feature ->
            NeonGlowCard(
                borderColor = if (feature.enabled) NeonGreen.copy(alpha = 0.55f) else TerminalBorder,
                modifier = Modifier.widthIn(max = 600.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = feature.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = TerminalTextPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(text = feature.category, color = NeonGreenBright)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = feature.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TerminalTextSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = feature.enabled,
                        onCheckedChange = { onToggleFeature(feature.id, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VoidBlack,
                            checkedTrackColor = NeonGreen,
                            uncheckedThumbColor = TerminalTextMuted,
                            uncheckedTrackColor = DarkGreenAccent,
                            uncheckedBorderColor = TerminalBorder,
                        ),
                        modifier = Modifier.testTag("feature_switch_${feature.id}"),
                    )
                }
            }
        }
    }
}
