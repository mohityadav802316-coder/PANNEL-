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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EngineLogEntry
import com.example.data.LogLevel
import com.example.ui.NeonGlowCard
import com.example.ui.TerminalSectionHeader
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusMissing
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogsScreen(
    logs: List<EngineLogEntry>,
    activeFilter: LogLevel?,
    onSelectFilter: (LogLevel?) -> Unit,
    onRunSelfCheck: () -> Unit,
    onClearLogs: () -> Unit,
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val filtered = remember(logs, activeFilter) {
        if (activeFilter == null) logs else logs.filter { it.level == activeFilter }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        NeonGlowCard(modifier = Modifier.widthIn(max = 600.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TerminalSectionHeader(
                        title = "TERMINAL LOGS",
                        subtitle = "${filtered.size} LINES",
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "In-memory 100% TRUSTED ring-buffer log stream",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TerminalTextSecondary,
                    )
                }
                IconButton(
                    onClick = onRunSelfCheck,
                    modifier = Modifier.testTag("logs_self_check_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BugReport,
                        contentDescription = "Run diagnostic self-check",
                        tint = NeonGreenBright,
                    )
                }
                IconButton(
                    onClick = onClearLogs,
                    modifier = Modifier.testTag("logs_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear terminal logs",
                        tint = StatusWarning,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeFilter == null,
                        onClick = { onSelectFilter(null) },
                        label = { Text("ALL") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkGreenAccent,
                            selectedLabelColor = NeonGreen,
                            labelColor = TerminalTextSecondary,
                        ),
                    )
                }
                items(LogLevel.entries) { level ->
                    FilterChip(
                        selected = activeFilter == level,
                        onClick = { onSelectFilter(if (activeFilter == level) null else level) },
                        label = { Text(level.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkGreenAccent,
                            selectedLabelColor = NeonGreen,
                            labelColor = TerminalTextSecondary,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VoidBlack.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, TerminalBorder),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (filtered.isEmpty()) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                ) {
                    Text(
                        text = "> NO MATCHING LOG ENTRIES",
                        fontFamily = JetBrainsMonoFontFamily,
                        color = TerminalTextMuted,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(filtered) { entry ->
                        val levelColor = when (entry.level) {
                            LogLevel.INFO -> NeonGreen
                            LogLevel.WARN -> StatusWarning
                            LogLevel.DEBUG -> StatusInfo
                            LogLevel.ERROR -> StatusMissing
                        }
                        val ts = timeFormatter.format(Date(entry.timestampMs))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "[$ts]",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = TerminalTextMuted,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = entry.level.name,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = levelColor,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "::${entry.tag}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = NeonGreenBright,
                                )
                            }
                            Text(
                                text = "> ${entry.message}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = TerminalTextPrimary,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
