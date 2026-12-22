package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Pure offline local persistence backed by SharedPreferences.
 * Stores local demo login, engine HUD configuration, and customizable contact email placeholder.
 */
class LocalPreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSession(): DemoUserSession {
        val name = prefs.getString(KEY_USER_NAME, "").orEmpty()
        val mobile = prefs.getString(KEY_USER_MOBILE, "").orEmpty()
        val loggedInAt = prefs.getLong(KEY_LOGGED_IN_AT, 0L)
        val loggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        return DemoUserSession(
            name = name,
            mobile = mobile,
            loggedInAtMs = loggedInAt,
            isLoggedIn = loggedIn && name.isNotBlank() && mobile.isNotBlank(),
        )
    }

    fun saveSession(name: String, mobile: String): DemoUserSession {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putString(KEY_USER_NAME, name.trim())
            .putString(KEY_USER_MOBILE, mobile.trim())
            .putLong(KEY_LOGGED_IN_AT, now)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
        return DemoUserSession(
            name = name.trim(),
            mobile = mobile.trim(),
            loggedInAtMs = now,
            isLoggedIn = true,
        )
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_MOBILE)
            .remove(KEY_LOGGED_IN_AT)
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .apply()
    }

    fun loadConfig(): EngineConfig {
        return EngineConfig(
            profileMode = prefs.getString(KEY_PROFILE_MODE, "BALANCED_HUD") ?: "BALANCED_HUD",
            glowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 0.85f).coerceIn(0.3f, 1.0f),
            scanlineFx = prefs.getBoolean(KEY_SCANLINE_FX, true),
            pulseSpeedMs = prefs.getInt(KEY_PULSE_SPEED_MS, 1600).coerceIn(800, 3200),
            verboseLogs = prefs.getBoolean(KEY_VERBOSE_LOGS, true),
            autoRecheckPerms = prefs.getBoolean(KEY_AUTO_RECHECK_PERMS, true),
        )
    }

    fun saveConfig(config: EngineConfig) {
        prefs.edit()
            .putString(KEY_PROFILE_MODE, config.profileMode)
            .putFloat(KEY_GLOW_INTENSITY, config.glowIntensity)
            .putBoolean(KEY_SCANLINE_FX, config.scanlineFx)
            .putInt(KEY_PULSE_SPEED_MS, config.pulseSpeedMs)
            .putBoolean(KEY_VERBOSE_LOGS, config.verboseLogs)
            .putBoolean(KEY_AUTO_RECHECK_PERMS, config.autoRecheckPerms)
            .apply()
    }

    fun loadContactEmail(): String {
        val stored = prefs.getString(KEY_CONTACT_EMAIL, DEFAULT_EMAIL_PLACEHOLDER).orEmpty()
        return stored.ifBlank { DEFAULT_EMAIL_PLACEHOLDER }
    }

    fun saveContactEmail(email: String) {
        val value = email.trim().ifBlank { DEFAULT_EMAIL_PLACEHOLDER }
        prefs.edit().putString(KEY_CONTACT_EMAIL, value).apply()
    }

    fun loadSelectedGame(): GameOption? {
        return GameOption.fromId(prefs.getString(KEY_SELECTED_GAME, null))
    }

    fun saveSelectedGame(game: GameOption?) {
        prefs.edit().putString(KEY_SELECTED_GAME, game?.id).apply()
    }

    fun loadSelectedFeature(): DemoFeatureOption? {
        return DemoFeatureOption.fromId(prefs.getString(KEY_SELECTED_FEATURE, null))
    }

    fun saveSelectedFeature(feature: DemoFeatureOption?) {
        prefs.edit().putString(KEY_SELECTED_FEATURE, feature?.id).apply()
    }

    fun clearAllLocalData() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "vgl_phycho_pannel_offline_prefs"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_MOBILE = "user_mobile"
        private const val KEY_LOGGED_IN_AT = "logged_in_at"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_PROFILE_MODE = "cfg_profile_mode"
        private const val KEY_GLOW_INTENSITY = "cfg_glow_intensity"
        private const val KEY_SCANLINE_FX = "cfg_scanline_fx"
        private const val KEY_PULSE_SPEED_MS = "cfg_pulse_speed_ms"
        private const val KEY_VERBOSE_LOGS = "cfg_verbose_logs"
        private const val KEY_AUTO_RECHECK_PERMS = "cfg_auto_recheck_perms"
        private const val KEY_CONTACT_EMAIL = "contact_email_display"
        private const val KEY_SELECTED_GAME = "selected_game_id"
        private const val KEY_SELECTED_FEATURE = "selected_feature_id"
        const val DEFAULT_EMAIL_PLACEHOLDER = "[USER WILL ADD EMAIL HERE]"
    }
}
