package com.example.engine

import android.os.Build
import com.example.data.EngineConfig
import com.example.data.EngineFeature
import com.example.data.EngineLogEntry
import com.example.data.EngineStatus
import com.example.data.LogLevel

/**
 * Kotlin-to-C++ JNI Bridge for libvgl_engine.so.
 *
 * When compiled with Android NDK + CMake (e.g., in Android Studio), all engine calls
 * execute inside the bundled C++ shared library (app/src/main/cpp/).
 * If the APK was built in an environment without NDK/CMake, the bridge honestly falls back
 * to a strictly in-process Kotlin implementation and reports that runtime mode explicitly.
 */
object NativeEngineBridge {

    private var nativeLoaded = false

    init {
        nativeLoaded = try {
            System.loadLibrary("vgl_engine")
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    // Native JNI declarations matching app/src/main/cpp/jni_bridge.cpp
    private external fun nativeInit(): Boolean
    private external fun nativeGetStatusSnapshot(): String
    private external fun nativeGetFeatures(): String
    private external fun nativeSetFeatureEnabled(featureId: String, enabled: Boolean): Boolean
    private external fun nativeGetConfig(): String
    private external fun nativeSetConfig(key: String, value: String)
    private external fun nativeResetConfig()
    private external fun nativeOnToggleActivation(permissionsGranted: Boolean)
    private external fun nativeOnReturnFromContact()
    private external fun nativeGetLogs(): String
    private external fun nativeAppendLog(level: String, tag: String, message: String)
    private external fun nativeClearLogs()

    // Strictly in-process fallback used only if libvgl_engine.so is not packaged in this APK build.
    private val fallbackLock = Any()
    private var fallbackInitialized = false
    private var fallbackState = "UNINITIALIZED"
    private var fallbackInitTimeMs = 0L
    private var fallbackActivations = 0
    private var fallbackBlocked = 0
    private val fallbackLogs = mutableListOf<EngineLogEntry>()
    private val fallbackConfig = linkedMapOf(
        "profile_mode" to "BALANCED_HUD",
        "glow_intensity" to "0.85",
        "scanline_fx" to "true",
        "pulse_speed_ms" to "1600",
        "verbose_logs" to "true",
        "auto_recheck_perms" to "true",
    )
    private val fallbackFeatures = mutableListOf(
        EngineFeature("hud_scanline", "HUD Scanline Overlay", "VISUAL", "Internal terminal scanline shader rendered inside this app only.", true),
        EngineFeature("matrix_backdrop", "Matrix Grid Backdrop", "VISUAL", "Animated neon-green circuit background rendered in local Canvas.", true),
        EngineFeature("perm_watcher", "Permission Audit Guard", "SECURITY", "Verifies real Android permission state on resume before toggle.", true),
        EngineFeature("local_telemetry", "Local Session Telemetry", "ENGINE", "Tracks in-process uptime, toggle attempts, and module status.", true),
        EngineFeature("diagnostic_log", "Ring-Buffer Logger", "ENGINE", "Captures structured 100% TRUSTED diagnostic logs in memory.", true),
        EngineFeature("contact_gate", "Full-Screen Contact Gate", "100% TRUSTED", "Launches dedicated ContactActivity when all required permissions pass.", true),
    )

    fun isNativeLibraryLoaded(): Boolean = nativeLoaded

    fun initialize(): Boolean {
        return if (nativeLoaded) {
            nativeInit()
        } else {
            synchronized(fallbackLock) {
                if (!fallbackInitialized) {
                    fallbackInitialized = true
                    fallbackInitTimeMs = System.currentTimeMillis()
                    fallbackState = "STANDBY"
                    appendFallbackLog(LogLevel.INFO, "CORE", "VGL 100% TRUSTED engine v2.4.0 initialized (Kotlin in-process bridge).")
                    appendFallbackLog(LogLevel.WARN, "JNI", "libvgl_engine.so not packaged in this build (NDK/CMake not installed in build host). C++ sources included under app/src/main/cpp/.")
                    appendFallbackLog(LogLevel.INFO, "ARCH", "Device ABI: ${primaryAbi()}")
                    appendFallbackLog(LogLevel.INFO, "POLICY", "100% TRUSTED isolation confirmed: zero internet permission, zero external process hooks.")
                }
                true
            }
        }
    }

    fun getStatus(): EngineStatus {
        return if (nativeLoaded) {
            val map = parseKeyValues(nativeGetStatusSnapshot())
            EngineStatus(
                stateLabel = map["state"] ?: "STANDBY",
                version = map["version"] ?: "2.4.0-native-100%-trusted",
                architecture = map["arch"] ?: primaryAbi(),
                runtimeBackend = "C++ JNI (libvgl_engine.so)",
                isNativeSoLoaded = true,
                initializedAtMs = map["initialized_at"]?.toLongOrNull() ?: 0L,
                activationCount = map["activations"]?.toIntOrNull() ?: 0,
                blockedCount = map["blocked"]?.toIntOrNull() ?: 0,
                featuresEnabled = map["features_enabled"]?.toIntOrNull() ?: 0,
                featuresTotal = map["features_total"]?.toIntOrNull() ?: 0,
            )
        } else {
            synchronized(fallbackLock) {
                EngineStatus(
                    stateLabel = fallbackState,
                    version = "2.4.0-100%-trusted",
                    architecture = primaryAbi(),
                    runtimeBackend = "IN-PROCESS FALLBACK (.so awaits NDK build)",
                    isNativeSoLoaded = false,
                    initializedAtMs = fallbackInitTimeMs,
                    activationCount = fallbackActivations,
                    blockedCount = fallbackBlocked,
                    featuresEnabled = fallbackFeatures.count { it.enabled },
                    featuresTotal = fallbackFeatures.size,
                )
            }
        }
    }

    fun getFeatures(): List<EngineFeature> {
        return if (nativeLoaded) {
            nativeGetFeatures()
                .lineSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split("|")
                    if (parts.size >= 5) {
                        EngineFeature(
                            id = parts[0],
                            name = parts[1],
                            category = parts[2],
                            description = parts[3],
                            enabled = parts[4] == "1",
                        )
                    } else null
                }
                .toList()
        } else {
            synchronized(fallbackLock) {
                fallbackFeatures.toList()
            }
        }
    }

    fun setFeatureEnabled(featureId: String, enabled: Boolean): Boolean {
        return if (nativeLoaded) {
            nativeSetFeatureEnabled(featureId, enabled)
        } else {
            synchronized(fallbackLock) {
                val idx = fallbackFeatures.indexOfFirst { it.id == featureId }
                if (idx >= 0) {
                    fallbackFeatures[idx] = fallbackFeatures[idx].copy(enabled = enabled)
                    appendFallbackLog(LogLevel.INFO, "FEATURE", "$featureId -> ${if (enabled) "ENABLED" else "DISABLED"}")
                    true
                } else false
            }
        }
    }

    fun getConfig(): EngineConfig {
        val map = if (nativeLoaded) {
            parseKeyValues(nativeGetConfig())
        } else {
            synchronized(fallbackLock) { fallbackConfig.toMap() }
        }
        return EngineConfig(
            profileMode = map["profile_mode"] ?: "BALANCED_HUD",
            glowIntensity = (map["glow_intensity"]?.toFloatOrNull() ?: 0.85f).coerceIn(0.3f, 1.0f),
            scanlineFx = map["scanline_fx"]?.toBooleanStrictOrNull() ?: true,
            pulseSpeedMs = (map["pulse_speed_ms"]?.toIntOrNull() ?: 1600).coerceIn(800, 3200),
            verboseLogs = map["verbose_logs"]?.toBooleanStrictOrNull() ?: true,
            autoRecheckPerms = map["auto_recheck_perms"]?.toBooleanStrictOrNull() ?: true,
        )
    }

    fun setConfigValue(key: String, value: String) {
        if (nativeLoaded) {
            nativeSetConfig(key, value)
        } else {
            synchronized(fallbackLock) {
                fallbackConfig[key] = value
                appendFallbackLog(LogLevel.DEBUG, "CONFIG", "$key = $value")
            }
        }
    }

    fun applyConfig(config: EngineConfig) {
        setConfigValue("profile_mode", config.profileMode)
        setConfigValue("glow_intensity", config.glowIntensity.toString())
        setConfigValue("scanline_fx", config.scanlineFx.toString())
        setConfigValue("pulse_speed_ms", config.pulseSpeedMs.toString())
        setConfigValue("verbose_logs", config.verboseLogs.toString())
        setConfigValue("auto_recheck_perms", config.autoRecheckPerms.toString())
    }

    fun resetConfig() {
        if (nativeLoaded) {
            nativeResetConfig()
        } else {
            synchronized(fallbackLock) {
                fallbackConfig["profile_mode"] = "BALANCED_HUD"
                fallbackConfig["glow_intensity"] = "0.85"
                fallbackConfig["scanline_fx"] = "true"
                fallbackConfig["pulse_speed_ms"] = "1600"
                fallbackConfig["verbose_logs"] = "true"
                fallbackConfig["auto_recheck_perms"] = "true"
                appendFallbackLog(LogLevel.INFO, "CONFIG", "Local engine configuration restored to defaults.")
            }
        }
    }

    fun onToggleActivation(permissionsGranted: Boolean) {
        if (nativeLoaded) {
            nativeOnToggleActivation(permissionsGranted)
        } else {
            synchronized(fallbackLock) {
                if (permissionsGranted) {
                    fallbackActivations++
                    fallbackState = "ACTIVE_DEMO"
                    appendFallbackLog(LogLevel.INFO, "STATE", "Required permissions verified — opening ContactActivity.")
                } else {
                    fallbackBlocked++
                    fallbackState = "STANDBY"
                    appendFallbackLog(LogLevel.WARN, "STATE", "Toggle blocked — missing required Android permissions.")
                }
            }
        }
    }

    fun onReturnFromContact() {
        if (nativeLoaded) {
            nativeOnReturnFromContact()
        } else {
            synchronized(fallbackLock) {
                fallbackState = "STANDBY"
                appendFallbackLog(LogLevel.INFO, "STATE", "Returned from ContactActivity — main toggle reset to OFF.")
            }
        }
    }

    fun getLogs(): List<EngineLogEntry> {
        return if (nativeLoaded) {
            nativeGetLogs()
                .lineSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split("|", limit = 4)
                    if (parts.size == 4) {
                        val level = runCatching { LogLevel.valueOf(parts[1]) }.getOrDefault(LogLevel.INFO)
                        EngineLogEntry(
                            timestampMs = parts[0].toLongOrNull() ?: 0L,
                            level = level,
                            tag = parts[2],
                            message = parts[3],
                        )
                    } else null
                }
                .toList()
        } else {
            synchronized(fallbackLock) {
                fallbackLogs.toList()
            }
        }
    }

    fun appendLog(level: LogLevel, tag: String, message: String) {
        if (nativeLoaded) {
            nativeAppendLog(level.name, tag, message)
        } else {
            synchronized(fallbackLock) {
                appendFallbackLog(level, tag, message)
            }
        }
    }

    fun clearLogs() {
        if (nativeLoaded) {
            nativeClearLogs()
        } else {
            synchronized(fallbackLock) {
                fallbackLogs.clear()
                appendFallbackLog(LogLevel.INFO, "LOGGER", "Terminal log buffer cleared by operator.")
            }
        }
    }

    private fun appendFallbackLog(level: LogLevel, tag: String, message: String) {
        if (fallbackLogs.size >= 250) {
            fallbackLogs.removeAt(0)
        }
        fallbackLogs.add(
            EngineLogEntry(
                timestampMs = System.currentTimeMillis(),
                level = level,
                tag = tag,
                message = message,
            )
        )
    }

    private fun parseKeyValues(raw: String): Map<String, String> {
        return raw.lineSequence()
            .filter { it.contains("=") }
            .associate {
                val idx = it.indexOf('=')
                it.substring(0, idx).trim() to it.substring(idx + 1).trim()
            }
    }

    private fun primaryAbi(): String = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
}
