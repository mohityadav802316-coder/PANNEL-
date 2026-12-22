package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PermissionChecker
import com.example.data.PermissionItem
import com.example.data.PermissionKind
import com.example.data.PermissionStatusType
import com.example.ui.NeonGlowCard
import com.example.ui.StatusPill
import com.example.ui.TerminalSectionHeader
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusMissing
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun PermissionCenterScreen(
    permissions: List<PermissionItem>,
    missingCount: Int,
    onRefresh: () -> Unit,
    onProceedToGameSelection: () -> Unit = {},
) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        onRefresh()
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            NeonGlowCard(
                highlighted = missingCount == 0,
                glowAccent = if (missingCount == 0) NeonGreen else StatusWarning,
                modifier = Modifier.widthIn(max = 600.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TerminalSectionHeader(
                            title = "PERMISSION CENTER",
                            accentColor = if (missingCount == 0) NeonGreen else StatusWarning,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (missingCount == 0) {
                                "All required Android permissions are genuinely granted. Main toggle is unlocked."
                            } else {
                                "$missingCount required permission(s) missing. Status updates automatically when returning from Android Settings."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TerminalTextSecondary,
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("permissions_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Recheck Android permissions",
                            tint = NeonGreen,
                        )
                    }
                }
            }
        }

        items(permissions, key = { it.kind.name }) { item ->
            PermissionCard(
                item = item,
                modifier = Modifier.widthIn(max = 600.dp),
                onAction = {
                    when (item.kind) {
                        PermissionKind.POST_NOTIFICATIONS -> {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                item.status == PermissionStatusType.MISSING
                            ) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PermissionChecker.openNotificationSettings(context)
                            }
                        }
                        PermissionKind.DISPLAY_OVERLAY -> {
                            PermissionChecker.openOverlaySettings(context)
                        }
                        PermissionKind.ACCESSIBILITY_OPTIONAL -> {
                            PermissionChecker.openAccessibilitySettings(context)
                        }
                        PermissionKind.OFFLINE_ISOLATION_AUDIT -> {
                            PermissionChecker.openAppDetailsSettings(context)
                        }
                    }
                },
                onOpenSystemSettings = {
                    when (item.kind) {
                        PermissionKind.POST_NOTIFICATIONS -> PermissionChecker.openNotificationSettings(context)
                        PermissionKind.DISPLAY_OVERLAY -> PermissionChecker.openOverlaySettings(context)
                        PermissionKind.ACCESSIBILITY_OPTIONAL -> PermissionChecker.openAccessibilitySettings(context)
                        PermissionKind.OFFLINE_ISOLATION_AUDIT -> PermissionChecker.openAppDetailsSettings(context)
                    }
                },
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            NeonGlowCard(
                highlighted = true,
                glowAccent = NeonGreen,
                modifier = Modifier.widthIn(max = 600.dp),
            ) {
                Text(
                    text = "GAMING SIMULATION SETUP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (missingCount == 0) {
                        "Permissions verified. Continue to select your Game and UI simulation feature."
                    } else {
                        "You can continue to preview Game & Feature Selection now. Grant missing permissions anytime to unlock the Main ON/OFF toggle."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TerminalTextSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onProceedToGameSelection,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = VoidBlack,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("permissions_next_game_button"),
                ) {
                    Text(
                        text = "NEXT: SELECT GAME",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = VoidBlack,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PermissionCard(
    item: PermissionItem,
    modifier: Modifier = Modifier,
    onAction: () -> Unit,
    onOpenSystemSettings: () -> Unit,
) {
    val badgeColor = when (item.status) {
        PermissionStatusType.GRANTED -> NeonGreen
        PermissionStatusType.VERIFIED -> NeonGreen
        PermissionStatusType.MISSING -> StatusMissing
        PermissionStatusType.NOT_REQUIRED -> StatusInfo
    }
    val badgeText = when (item.status) {
        PermissionStatusType.GRANTED -> "GRANTED"
        PermissionStatusType.VERIFIED -> "VERIFIED"
        PermissionStatusType.MISSING -> "MISSING"
        PermissionStatusType.NOT_REQUIRED -> "NOT REQUIRED"
    }
    val icon = when (item.kind) {
        PermissionKind.POST_NOTIFICATIONS -> Icons.Rounded.NotificationsActive
        PermissionKind.DISPLAY_OVERLAY -> Icons.Rounded.Layers
        PermissionKind.ACCESSIBILITY_OPTIONAL -> Icons.Rounded.AccessibilityNew
        PermissionKind.OFFLINE_ISOLATION_AUDIT -> Icons.Rounded.WifiOff
    }

    NeonGlowCard(
        borderColor = badgeColor.copy(alpha = 0.45f),
        glowAccent = badgeColor,
        highlighted = item.status == PermissionStatusType.MISSING,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TerminalTextPrimary,
                )
                Text(
                    text = item.apiName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TerminalTextMuted,
                )
            }
            StatusPill(text = badgeText, color = badgeColor)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TerminalTextSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "STATUS // ${item.statusDetail}",
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (item.status == PermissionStatusType.MISSING) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = VoidBlack,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("perm_action_${item.kind.name}"),
                ) {
                    Text(item.actionLabel, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenSystemSettings,
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Open Android Settings",
                        tint = NeonGreen,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onOpenSystemSettings,
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("perm_settings_${item.kind.name}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = badgeColor,
                    )
                }
            }
        }
    }
}
