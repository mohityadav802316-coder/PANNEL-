package com.example.data

enum class AppRoute {
    SPLASH,
    LOGIN,
    MAIN
}

enum class DashboardTab(val label: String) {
    PANEL("PANEL"),
    PERMISSIONS("PERMS"),
    ENGINE("ENGINE"),
    LOGS("LOGS"),
    SYSTEM("SYSTEM")
}

enum class SystemSubSection {
    HOME,
    CONFIG,
    SETTINGS,
    ABOUT
}

enum class LogLevel {
    INFO,
    WARN,
    DEBUG,
    ERROR
}

data class EngineLogEntry(
    val timestampMs: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
)

data class EngineFeature(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val enabled: Boolean,
)

data class EngineStatus(
    val stateLabel: String = "UNINITIALIZED",
    val version: String = "2.4.0-offline",
    val architecture: String = "unknown",
    val runtimeBackend: String = "INITIALIZING",
    val isNativeSoLoaded: Boolean = false,
    val initializedAtMs: Long = 0L,
    val activationCount: Int = 0,
    val blockedCount: Int = 0,
    val featuresEnabled: Int = 0,
    val featuresTotal: Int = 0,
)

data class EngineConfig(
    val profileMode: String = "BALANCED_HUD",
    val glowIntensity: Float = 0.85f,
    val scanlineFx: Boolean = true,
    val pulseSpeedMs: Int = 1600,
    val verboseLogs: Boolean = true,
    val autoRecheckPerms: Boolean = true,
)

data class DemoUserSession(
    val name: String = "",
    val mobile: String = "",
    val loggedInAtMs: Long = 0L,
    val isLoggedIn: Boolean = false,
)

enum class PermissionKind {
    POST_NOTIFICATIONS,
    DISPLAY_OVERLAY,
    ACCESSIBILITY_OPTIONAL,
    OFFLINE_ISOLATION_AUDIT
}

enum class PermissionStatusType {
    GRANTED,
    MISSING,
    NOT_REQUIRED,
    VERIFIED
}

data class PermissionItem(
    val kind: PermissionKind,
    val title: String,
    val apiName: String,
    val description: String,
    val isRequired: Boolean,
    val status: PermissionStatusType,
    val statusDetail: String,
    val actionLabel: String,
)
