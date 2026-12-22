package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppRoute
import com.example.data.DashboardTab
import com.example.ui.CyberGridBackdrop
import com.example.ui.FloatingContactInfoButton
import com.example.ui.LiveChatConfig
import com.example.ui.LiveChatOpenResult
import com.example.ui.VglUiState
import com.example.ui.VglViewModel
import com.example.ui.WebsiteLiveChatPopup
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EngineManagerScreen
import com.example.ui.screens.FeatureSelectionScreen
import com.example.ui.screens.GameSelectionScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.LogsScreen
import com.example.ui.screens.PermissionCenterScreen
import com.example.ui.screens.SimulationLoadingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SystemScreen
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextMuted
import com.example.ui.theme.VglPanelTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val viewModel: VglViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VglPanelTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                // Launches the completely new full-screen ContactActivity and resets toggle OFF on return
                val contactLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult(),
                ) {
                    viewModel.resetToggleOff()
                }

                // Listen for one-shot launch triggers from the main ON/OFF toggle
                LaunchedEffect(viewModel) {
                    viewModel.launchContactEvent.collectLatest { email ->
                        contactLauncher.launch(ContactActivity.createIntent(this@MainActivity, email))
                    }
                }

                // Always recheck real Android permissions whenever returning to the app
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            if (state.config.autoRecheckPerms) {
                                viewModel.refreshPermissions(logAudit = false)
                            }
                            if (state.isMainToggleOn) {
                                viewModel.resetToggleOff()
                            }
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                // Handle Back navigation cleanly inside non-primary tabs/sub-screens and simulation flow
                val canHandleInternalBack = state.showMissingPermissionsDialog ||
                    state.route == AppRoute.GAME_SELECTION ||
                    state.route == AppRoute.LOADING_GAME ||
                    state.route == AppRoute.FEATURE_SELECTION ||
                    state.route == AppRoute.LOADING_FEATURE ||
                    (state.route == AppRoute.MAIN && state.activeTab != DashboardTab.PANEL)
                BackHandler(enabled = canHandleInternalBack) {
                    viewModel.handleBackPressed()
                }

                var showLiveChatPopup by remember { mutableStateOf(false) }
                var liveChatError by remember { mutableStateOf<String?>(null) }

                // Ensure popup closes cleanly if user logs out back to Login/Splash
                LaunchedEffect(state.route) {
                    if (!LiveChatConfig.shouldShowButton(state.route)) {
                        showLiveChatPopup = false
                        liveChatError = null
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideScreen = maxWidth >= 680.dp

                    when (state.route) {
                        AppRoute.SPLASH -> SplashScreen(
                            progress = state.splashProgress,
                            statusText = state.splashStatus,
                        )
                        AppRoute.LOGIN -> LoginScreen(
                            name = state.loginName,
                            mobile = state.loginMobile,
                            errorText = state.loginError,
                            onNameChange = viewModel::onLoginNameChanged,
                            onMobileChange = viewModel::onLoginMobileChanged,
                            onSubmit = viewModel::submitLocalLogin,
                        )
                        AppRoute.GAME_SELECTION -> GameSelectionScreen(
                            selectedGame = state.selectedGame,
                            onSelectGame = viewModel::selectGame,
                            onBack = viewModel::backToPermissionsFromFlow,
                            onNext = viewModel::proceedFromGameSelection,
                        )
                        AppRoute.LOADING_GAME -> SimulationLoadingScreen(
                            title = state.selectedGame?.displayName?.uppercase() ?: "PREPARING GAME",
                            subtitle = "Preparing visual simulation profile",
                            steps = listOf(
                                "Connecting to Server...",
                                "Checking Device Access...",
                                "Initializing Demo Environment...",
                                "Preparing Gaming Interface...",
                            ),
                            currentStepIndex = state.simLoadingStepIndex,
                            currentStatus = state.simLoadingStatus,
                            progress = state.simLoadingProgress,
                            onCancelBack = viewModel::backToGameSelection,
                        )
                        AppRoute.FEATURE_SELECTION -> FeatureSelectionScreen(
                            selectedGame = state.selectedGame,
                            selectedFeature = state.selectedFeature,
                            onSelectFeature = viewModel::selectFeature,
                            onBack = viewModel::backToGameSelection,
                            onNext = viewModel::proceedFromFeatureSelection,
                            onOpenSettings = viewModel::backToPermissionsFromFlow,
                        )
                        AppRoute.LOADING_FEATURE -> SimulationLoadingScreen(
                            title = state.selectedFeature?.title?.uppercase() ?: "PREPARING FEATURE",
                            subtitle = "Offline visual simulation only",
                            steps = listOf(
                                "Loading ${state.selectedGame?.displayName ?: "Selected"} Profile...",
                                "Loading ${state.selectedFeature?.title ?: "Selected"} Module...",
                                "Preparing Demo Panel Interface...",
                                "Finalizing Offline Configuration...",
                            ),
                            currentStepIndex = state.simLoadingStepIndex,
                            currentStatus = state.simLoadingStatus,
                            progress = state.simLoadingProgress,
                            onCancelBack = viewModel::backToFeatureSelection,
                        )
                        AppRoute.MAIN -> MainDashboardShell(
                            state = state,
                            viewModel = viewModel,
                        )
                    }

                    // Global Floating Contact Info button — hidden on Splash & Login, shown on every post-login screen
                    if (LiveChatConfig.shouldShowButton(state.route)) {
                        val hasBottomControls = state.route == AppRoute.GAME_SELECTION ||
                            state.route == AppRoute.FEATURE_SELECTION ||
                            (state.route == AppRoute.MAIN && !isWideScreen)
                        val bottomOffset = if (hasBottomControls) 88.dp else 18.dp

                        FloatingContactInfoButton(
                            onClick = {
                                liveChatError = null
                                showLiveChatPopup = true
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(end = 14.dp, bottom = bottomOffset),
                        )
                    }
                }

                if (showLiveChatPopup) {
                    WebsiteLiveChatPopup(
                        errorMessage = liveChatError,
                        onOpenChatClick = {
                            when (LiveChatConfig.openExternalChat(this@MainActivity)) {
                                LiveChatOpenResult.Opened -> {
                                    liveChatError = null
                                    showLiveChatPopup = false
                                }
                                LiveChatOpenResult.NoInternet -> {
                                    liveChatError = "No internet connection available. Please connect and try again."
                                }
                                LiveChatOpenResult.NoBrowserFound -> {
                                    liveChatError = "No external browser app found to open the Live Chat link."
                                }
                                LiveChatOpenResult.InvalidUrl -> {
                                    liveChatError = "Blocked unexpected URL redirect."
                                }
                            }
                        },
                        onDismiss = {
                            liveChatError = null
                            showLiveChatPopup = false
                        },
                    )
                }
            }
        }
    }
}

private data class NavTabSpec(
    val tab: DashboardTab,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
)

private val dashboardTabs = listOf(
    NavTabSpec(DashboardTab.PANEL, Icons.Filled.PowerSettingsNew, Icons.Outlined.PowerSettingsNew),
    NavTabSpec(DashboardTab.PERMISSIONS, Icons.Filled.Security, Icons.Outlined.Security),
    NavTabSpec(DashboardTab.ENGINE, Icons.Filled.DeveloperBoard, Icons.Outlined.DeveloperBoard),
    NavTabSpec(DashboardTab.LOGS, Icons.Filled.Terminal, Icons.Outlined.Terminal),
    NavTabSpec(DashboardTab.SYSTEM, Icons.Filled.Settings, Icons.Outlined.Settings),
)

@Composable
private fun MainDashboardShell(
    state: VglUiState,
    viewModel: VglViewModel,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        CyberGridBackdrop(
            showMatrixArt = true,
            showScanlines = state.config.scanlineFx,
            glowIntensity = state.config.glowIntensity,
        ) {
            if (useNavigationRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                ) {
                    NavigationRail(
                        containerColor = ObsidianSurface.copy(alpha = 0.96f),
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        dashboardTabs.forEach { spec ->
                            val selected = state.activeTab == spec.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) spec.filledIcon else spec.outlinedIcon,
                                        contentDescription = spec.tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = spec.tab.label,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonGreen,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = DarkGreenAccent,
                                    unselectedIconColor = TerminalTextMuted,
                                    unselectedTextColor = TerminalTextMuted,
                                ),
                                modifier = Modifier.testTag("nav_${spec.tab.name.lowercase()}"),
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        TabContentRouter(state, viewModel)
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        Box(
                            modifier = Modifier
                                .background(ObsidianSurface.copy(alpha = 0.97f))
                        ) {
                            HorizontalDivider(thickness = 1.dp, color = TerminalBorder)
                            NavigationBar(
                                containerColor = Color.Transparent,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                dashboardTabs.forEach { spec ->
                                    val selected = state.activeTab == spec.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(spec.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) spec.filledIcon else spec.outlinedIcon,
                                                contentDescription = spec.tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = spec.tab.label,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NeonGreen,
                                            selectedTextColor = NeonGreen,
                                            indicatorColor = DarkGreenAccent,
                                            unselectedIconColor = TerminalTextMuted,
                                            unselectedTextColor = TerminalTextMuted,
                                        ),
                                        modifier = Modifier.testTag("nav_${spec.tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        TabContentRouter(state, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContentRouter(
    state: VglUiState,
    viewModel: VglViewModel,
) {
    when (state.activeTab) {
        DashboardTab.PANEL -> {
            if (!state.isFlowCompleted || state.selectedGame == null || state.selectedFeature == null) {
                LaunchedEffect(state.isFlowCompleted, state.selectedGame, state.selectedFeature) {
                    viewModel.openGameSelection()
                }
            } else {
                DashboardScreen(
                    state = state,
                    onMainTogglePressed = viewModel::onMainTogglePressed,
                    onOpenTab = viewModel::selectTab,
                    onOpenSystemSection = viewModel::openSystemSection,
                    onDismissBanner = viewModel::dismissBanner,
                    onDismissMissingDialog = viewModel::dismissMissingPermissionsDialog,
                    onOpenSettingsForMissing = {
                        viewModel.dismissMissingPermissionsDialog()
                        viewModel.selectTab(DashboardTab.PERMISSIONS)
                    },
                    onChangeSelection = viewModel::openGameSelection,
                )
            }
        }
        DashboardTab.PERMISSIONS -> PermissionCenterScreen(
            permissions = state.permissions,
            missingCount = state.missingRequired.size,
            onRefresh = { viewModel.refreshPermissions(logAudit = true) },
            onProceedToGameSelection = viewModel::openGameSelection,
        )
        DashboardTab.ENGINE -> EngineManagerScreen(
            status = state.engineStatus,
            features = state.features,
            onToggleFeature = viewModel::toggleFeature,
        )
        DashboardTab.LOGS -> LogsScreen(
            logs = state.logs,
            activeFilter = state.logFilter,
            onSelectFilter = viewModel::setLogFilter,
            onRunSelfCheck = viewModel::appendCustomDiagnosticLog,
            onClearLogs = viewModel::clearLogs,
        )
        DashboardTab.SYSTEM -> SystemScreen(
            subSection = state.systemSubSection,
            session = state.session,
            config = state.config,
            engineStatus = state.engineStatus,
            contactEmail = state.contactEmail,
            onOpenSubSection = viewModel::openSystemSection,
            onUpdateConfig = viewModel::updateConfig,
            onResetConfig = viewModel::resetConfigDefaults,
            onSaveContactEmail = viewModel::saveContactEmail,
            onLogout = viewModel::logoutLocalDemo,
            onClearAllLocalData = viewModel::resetAllLocalData,
        )
    }
}
