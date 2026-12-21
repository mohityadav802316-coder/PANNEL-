package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRoute
import com.example.data.DashboardTab
import com.example.data.DemoUserSession
import com.example.data.EngineConfig
import com.example.data.EngineFeature
import com.example.data.EngineLogEntry
import com.example.data.EngineStatus
import com.example.data.LocalPreferencesStore
import com.example.data.LogLevel
import com.example.data.PermissionChecker
import com.example.data.PermissionItem
import com.example.data.SystemSubSection
import com.example.engine.NativeEngineBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VglUiState(
    val route: AppRoute = AppRoute.SPLASH,
    val splashProgress: Float = 0f,
    val splashStatus: String = "LOADING CORE MODULES...",
    val activeTab: DashboardTab = DashboardTab.PANEL,
    val systemSubSection: SystemSubSection = SystemSubSection.HOME,
    val session: DemoUserSession = DemoUserSession(),
    val loginName: String = "",
    val loginMobile: String = "",
    val loginError: String? = null,
    val isMainToggleOn: Boolean = false,
    val permissions: List<PermissionItem> = emptyList(),
    val missingRequired: List<PermissionItem> = emptyList(),
    val showMissingPermissionsDialog: Boolean = false,
    val engineStatus: EngineStatus = EngineStatus(),
    val features: List<EngineFeature> = emptyList(),
    val config: EngineConfig = EngineConfig(),
    val logs: List<EngineLogEntry> = emptyList(),
    val contactEmail: String = LocalPreferencesStore.DEFAULT_EMAIL_PLACEHOLDER,
    val logFilter: LogLevel? = null,
    val statusBannerMessage: String? = null,
)

class VglViewModel(application: Application) : AndroidViewModel(application) {

    private val store = LocalPreferencesStore(application)
    private val _uiState = MutableStateFlow(VglUiState())
    val uiState: StateFlow<VglUiState> = _uiState.asStateFlow()

    private val _launchContactEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val launchContactEvent: SharedFlow<String> = _launchContactEvent.asSharedFlow()

    init {
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            val savedSession = store.loadSession()
            val savedConfig = store.loadConfig()
            val savedEmail = store.loadContactEmail()

            _uiState.update {
                it.copy(
                    session = savedSession,
                    loginName = savedSession.name,
                    loginMobile = savedSession.mobile,
                    config = savedConfig,
                    contactEmail = savedEmail,
                    splashProgress = 0.25f,
                    splashStatus = "LOADING CORE MODULES...",
                )
            }
            delay(320)

            NativeEngineBridge.initialize()
            NativeEngineBridge.applyConfig(savedConfig)
            NativeEngineBridge.appendLog(LogLevel.INFO, "BOOT", "Local preferences synchronized offline.")

            _uiState.update {
                it.copy(
                    splashProgress = 0.65f,
                    splashStatus = "AUDITING LOCAL PERMISSIONS...",
                )
            }
            refreshPermissions(logAudit = true)
            refreshEngineData()
            delay(380)

            _uiState.update {
                it.copy(
                    splashProgress = 1f,
                    splashStatus = "DEMO SHELL READY",
                )
            }
            delay(260)

            _uiState.update {
                it.copy(
                    route = if (savedSession.isLoggedIn) AppRoute.MAIN else AppRoute.LOGIN,
                    activeTab = DashboardTab.PANEL,
                    isMainToggleOn = false,
                )
            }
        }
    }

    fun onLoginNameChanged(value: String) {
        _uiState.update { it.copy(loginName = value, loginError = null) }
    }

    fun onLoginMobileChanged(value: String) {
        val sanitized = value.filter { it.isDigit() || it == '+' || it == ' ' }.take(16)
        _uiState.update { it.copy(loginMobile = sanitized, loginError = null) }
    }

    fun submitLocalLogin() {
        val name = _uiState.value.loginName.trim()
        val mobileDigits = _uiState.value.loginMobile.filter { it.isDigit() }

        when {
            name.length < 2 -> {
                _uiState.update { it.copy(loginError = "Enter a valid name (at least 2 characters).") }
                return
            }
            mobileDigits.length !in 10..13 -> {
                _uiState.update { it.copy(loginError = "Enter a valid mobile number (10 to 13 digits).") }
                return
            }
        }

        val session = store.saveSession(name, mobileDigits)
        NativeEngineBridge.appendLog(LogLevel.INFO, "AUTH", "Local demo session saved for operator '$name' (offline).")
        refreshPermissions(logAudit = false)
        refreshEngineData()
        _uiState.update {
            it.copy(
                session = session,
                loginError = null,
                route = AppRoute.MAIN,
                activeTab = DashboardTab.PANEL,
                systemSubSection = SystemSubSection.HOME,
                isMainToggleOn = false,
                statusBannerMessage = "Local demo login active — offline session saved.",
            )
        }
    }

    fun logoutLocalDemo() {
        store.clearSession()
        NativeEngineBridge.appendLog(LogLevel.INFO, "AUTH", "Local demo session cleared.")
        refreshEngineData()
        _uiState.update {
            it.copy(
                session = DemoUserSession(),
                loginName = "",
                loginMobile = "",
                loginError = null,
                isMainToggleOn = false,
                route = AppRoute.LOGIN,
                activeTab = DashboardTab.PANEL,
                systemSubSection = SystemSubSection.HOME,
                statusBannerMessage = null,
            )
        }
    }

    fun selectTab(tab: DashboardTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                systemSubSection = if (tab == DashboardTab.SYSTEM) SystemSubSection.HOME else it.systemSubSection,
            )
        }
        if (tab == DashboardTab.PERMISSIONS) {
            refreshPermissions(logAudit = false)
        }
        if (tab == DashboardTab.ENGINE || tab == DashboardTab.LOGS) {
            refreshEngineData()
        }
    }

    fun openSystemSection(section: SystemSubSection) {
        _uiState.update {
            it.copy(
                activeTab = DashboardTab.SYSTEM,
                systemSubSection = section,
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun refreshPermissions(logAudit: Boolean = false) {
        val ctx = getApplication<Application>()
        val items = PermissionChecker.inspectAll(ctx)
        val missing = PermissionChecker.getMissingRequired(items)

        if (logAudit) {
            if (missing.isEmpty()) {
                NativeEngineBridge.appendLog(LogLevel.INFO, "PERMS", "All required Android permissions are GRANTED.")
            } else {
                val names = missing.joinToString { it.title }
                NativeEngineBridge.appendLog(LogLevel.WARN, "PERMS", "Missing required permissions: $names")
            }
        }

        _uiState.update {
            it.copy(
                permissions = items,
                missingRequired = missing,
                showMissingPermissionsDialog = if (missing.isEmpty()) false else it.showMissingPermissionsDialog,
            )
        }
        refreshEngineData()
    }

    fun onMainTogglePressed() {
        val currentlyOn = _uiState.value.isMainToggleOn
        if (currentlyOn) {
            resetToggleOff()
            return
        }

        val ctx = getApplication<Application>()
        val items = PermissionChecker.inspectAll(ctx)
        val missing = PermissionChecker.getMissingRequired(items)

        if (missing.isNotEmpty()) {
            NativeEngineBridge.onToggleActivation(permissionsGranted = false)
            refreshEngineData()
            _uiState.update {
                it.copy(
                    isMainToggleOn = false,
                    permissions = items,
                    missingRequired = missing,
                    showMissingPermissionsDialog = true,
                    statusBannerMessage = "Toggle locked OFF — ${missing.size} required permission(s) missing.",
                )
            }
        } else {
            NativeEngineBridge.onToggleActivation(permissionsGranted = true)
            refreshEngineData()
            _uiState.update {
                it.copy(
                    isMainToggleOn = true,
                    permissions = items,
                    missingRequired = emptyList(),
                    showMissingPermissionsDialog = false,
                    statusBannerMessage = null,
                )
            }
            _launchContactEvent.tryEmit(_uiState.value.contactEmail)
        }
    }

    fun dismissMissingPermissionsDialog() {
        _uiState.update { it.copy(showMissingPermissionsDialog = false) }
    }

    fun resetToggleOff() {
        val wasOn = _uiState.value.isMainToggleOn
        if (wasOn || _uiState.value.engineStatus.stateLabel == "ACTIVE_DEMO") {
            NativeEngineBridge.onReturnFromContact()
        }
        refreshEngineData()
        _uiState.update { it.copy(isMainToggleOn = false) }
    }

    fun toggleFeature(featureId: String, enabled: Boolean) {
        NativeEngineBridge.setFeatureEnabled(featureId, enabled)
        refreshEngineData()
    }

    fun updateConfig(transform: (EngineConfig) -> EngineConfig) {
        val updated = transform(_uiState.value.config)
        store.saveConfig(updated)
        NativeEngineBridge.applyConfig(updated)
        refreshEngineData()
        _uiState.update { it.copy(config = updated) }
    }

    fun resetConfigDefaults() {
        NativeEngineBridge.resetConfig()
        val defaults = NativeEngineBridge.getConfig()
        store.saveConfig(defaults)
        refreshEngineData()
        _uiState.update {
            it.copy(
                config = defaults,
                statusBannerMessage = "Local configuration restored to defaults.",
            )
        }
    }

    fun saveContactEmail(email: String) {
        store.saveContactEmail(email)
        val saved = store.loadContactEmail()
        NativeEngineBridge.appendLog(LogLevel.INFO, "CONFIG", "Contact screen email updated locally.")
        refreshEngineData()
        _uiState.update {
            it.copy(
                contactEmail = saved,
                statusBannerMessage = "Contact screen email updated locally.",
            )
        }
    }

    fun setLogFilter(level: LogLevel?) {
        _uiState.update { it.copy(logFilter = level) }
    }

    fun clearLogs() {
        NativeEngineBridge.clearLogs()
        refreshEngineData()
    }

    fun appendCustomDiagnosticLog() {
        val missingCount = _uiState.value.missingRequired.size
        NativeEngineBridge.appendLog(
            LogLevel.DEBUG,
            "DIAG",
            "Self-check OK | backend=${_uiState.value.engineStatus.runtimeBackend} | missingPerms=$missingCount"
        )
        refreshEngineData()
    }

    fun resetAllLocalData() {
        store.clearAllLocalData()
        NativeEngineBridge.resetConfig()
        NativeEngineBridge.clearLogs()
        val defaults = NativeEngineBridge.getConfig()
        refreshEngineData()
        _uiState.update {
            it.copy(
                session = DemoUserSession(),
                loginName = "",
                loginMobile = "",
                config = defaults,
                contactEmail = LocalPreferencesStore.DEFAULT_EMAIL_PLACEHOLDER,
                isMainToggleOn = false,
                route = AppRoute.LOGIN,
                activeTab = DashboardTab.PANEL,
                systemSubSection = SystemSubSection.HOME,
                statusBannerMessage = "All local data reset.",
            )
        }
    }

    fun handleBackPressed(): Boolean {
        val state = _uiState.value
        return when {
            state.showMissingPermissionsDialog -> {
                dismissMissingPermissionsDialog()
                true
            }
            state.route == AppRoute.MAIN && state.activeTab == DashboardTab.SYSTEM && state.systemSubSection != SystemSubSection.HOME -> {
                _uiState.update { it.copy(systemSubSection = SystemSubSection.HOME) }
                true
            }
            state.route == AppRoute.MAIN && state.activeTab != DashboardTab.PANEL -> {
                _uiState.update { it.copy(activeTab = DashboardTab.PANEL) }
                true
            }
            else -> false
        }
    }

    private fun refreshEngineData() {
        val status = NativeEngineBridge.getStatus()
        val features = NativeEngineBridge.getFeatures()
        val logs = NativeEngineBridge.getLogs().asReversed()
        _uiState.update {
            it.copy(
                engineStatus = status,
                features = features,
                logs = logs,
            )
        }
    }
}
