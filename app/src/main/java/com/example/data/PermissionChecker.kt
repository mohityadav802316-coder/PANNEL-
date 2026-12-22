package com.example.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Checks real Android permission status using official Android APIs.
 * Never simulates or fakes permission status.
 */
object PermissionChecker {

    fun isNotificationGranted(context: Context): Boolean {
        val systemEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val runtimeGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            runtimeGranted && systemEnabled
        } else {
            systemEnabled
        }
    }

    fun isOverlayGranted(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun isAnyAccessibilityServiceEnabledForThisApp(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        return enabledServices.contains(context.packageName, ignoreCase = true)
    }

    fun isInternetPermissionAbsent(context: Context): Boolean {
        return try {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_PERMISSIONS
                )
            }
            val requested = pkgInfo.requestedPermissions ?: emptyArray()
            !requested.contains(Manifest.permission.INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    fun inspectAll(context: Context): List<PermissionItem> {
        val notifGranted = isNotificationGranted(context)
        val overlayGranted = isOverlayGranted(context)
        val a11yEnabled = isAnyAccessibilityServiceEnabledForThisApp(context)
        val offlineIsolated = isInternetPermissionAbsent(context)

        return listOf(
            PermissionItem(
                kind = PermissionKind.POST_NOTIFICATIONS,
                title = "Notifications",
                apiName = "POST_NOTIFICATIONS",
                description = "Allows status notifications on Android 13+ and verifies system notification channel access.",
                isRequired = true,
                status = if (notifGranted) PermissionStatusType.GRANTED else PermissionStatusType.MISSING,
                statusDetail = if (notifGranted) "Granted via Android system settings" else "Required before activating the main toggle",
                actionLabel = if (notifGranted) "MANAGE" else "ALLOW",
            ),
            PermissionItem(
                kind = PermissionKind.DISPLAY_OVERLAY,
                title = "Display Over Other Apps",
                apiName = "SYSTEM_ALERT_WINDOW",
                description = "Checked via Settings.canDrawOverlays(). No stealth overlay or external game interaction is performed.",
                isRequired = true,
                status = if (overlayGranted) PermissionStatusType.GRANTED else PermissionStatusType.MISSING,
                statusDetail = if (overlayGranted) "Granted via Draw Over Other Apps" else "Required before activating the main toggle",
                actionLabel = if (overlayGranted) "MANAGE" else "OPEN SETTINGS",
            ),
            PermissionItem(
                kind = PermissionKind.ACCESSIBILITY_OPTIONAL,
                title = "Accessibility Service",
                apiName = "BIND_ACCESSIBILITY_SERVICE (Not Declared)",
                description = "Disclosed as NOT required. This 100% TRUSTED app intentionally does NOT declare or request an Accessibility Service and never interacts with other apps or games.",
                isRequired = false,
                status = PermissionStatusType.NOT_REQUIRED,
                statusDetail = if (a11yEnabled) "External flag detected" else "Disabled by design (Policy Compliant)",
                actionLabel = "INSPECT",
            ),
            PermissionItem(
                kind = PermissionKind.OFFLINE_ISOLATION_AUDIT,
                title = "100% TRUSTED Isolation Check",
                apiName = "NO INTERNET PERMISSION",
                description = "Verifies at runtime that android.permission.INTERNET is absent from this APK manifest.",
                isRequired = false,
                status = if (offlineIsolated) PermissionStatusType.VERIFIED else PermissionStatusType.MISSING,
                statusDetail = if (offlineIsolated) "Confirmed — 100% TRUSTED APK manifest" else "INTERNET permission detected",
                actionLabel = "APP INFO",
            ),
        )
    }

    fun getMissingRequired(items: List<PermissionItem>): List<PermissionItem> {
        return items.filter { it.isRequired && it.status != PermissionStatusType.GRANTED }
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        startSafely(context, intent)
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        startSafely(context, intent)
    }

    fun openAccessibilitySettings(context: Context) {
        startSafely(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openAppDetailsSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
        startSafely(context, intent)
    }

    private fun startSafely(context: Context, intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
            }
        }
    }
}
