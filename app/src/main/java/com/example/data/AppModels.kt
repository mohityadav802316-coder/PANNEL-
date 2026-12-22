package com.example.data

enum class AppRoute {
    SPLASH,
    LOGIN,
    GAME_SELECTION,
    LOADING_GAME,
    FEATURE_SELECTION,
    LOADING_FEATURE,
    MAIN
}

enum class GameOption(
    val id: String,
    val displayName: String,
    val badge: String,
    val subtitle: String,
) {
    FREE_FIRE_INDIA(
        id = "ff_india",
        displayName = "Free Fire India",
        badge = "INDIA EDITION",
        subtitle = "Visual UI Simulation Profile",
    ),
    FREE_FIRE_MAX(
        id = "ff_max",
        displayName = "Free Fire MAX",
        badge = "MAX EDITION",
        subtitle = "High-Contrast HUD Simulation",
    );

    companion object {
        fun fromId(id: String?): GameOption? = entries.firstOrNull { it.id == id }
    }
}

enum class DemoFeatureOption(
    val id: String,
    val title: String,
    val description: String,
    val badge: String,
) {
    AUTO_AIM(
        id = "auto_aim",
        title = "Auto Aim",
        description = "Aim Visual Simulation",
        badge = "RETICLE UI",
    ),
    HEADSHOT_EFFECT(
        id = "headshot_effect",
        title = "Headshot Effect",
        description = "Visual Effect Simulation",
        badge = "FX OVERLAY",
    ),
    ESP_VISUAL(
        id = "esp_visual",
        title = "ESP Visual",
        description = "Radar Interface Simulation",
        badge = "RADAR HUD",
    ),
    FLOATING_PANEL(
        id = "floating_panel",
        title = "Floating Panel",
        description = "Floating UI Demonstration",
        badge = "PANEL UI",
    ),
    PERFORMANCE_MODE(
        id = "performance_mode",
        title = "Performance Mode",
        description = "Performance Dashboard Simulation",
        badge = "TELEMETRY",
    );

    companion object {
        fun fromId(id: String?): DemoFeatureOption? = entries.firstOrNull { it.id == id }
    }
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
    val version: String = "2.4.0-100%-trusted",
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
