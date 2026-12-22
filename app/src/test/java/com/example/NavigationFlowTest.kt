package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppRoute
import com.example.data.DashboardTab
import com.example.data.DemoFeatureOption
import com.example.data.GameOption
import com.example.data.LocalPreferencesStore
import com.example.ui.VglViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NavigationFlowTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var app: Application
    private lateinit var store: LocalPreferencesStore

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        app = ApplicationProvider.getApplicationContext()
        store = LocalPreferencesStore(app)
        store.clearAllLocalData()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.createBootstrappedViewModel(): VglViewModel {
        val vm = VglViewModel(app)
        // Advance past Splash delays (320 + 380 + 260 = 960ms)
        advanceTimeBy(1500)
        runCurrent()
        return vm
    }

    @Test
    fun loggedOutLaunchStartsAtLogin() = runTest(testDispatcher) {
        val vm = createBootstrappedViewModel()
        val state = vm.uiState.value
        assertEquals(AppRoute.LOGIN, state.route)
        assertFalse(state.isFlowCompleted)
        assertFalse(state.isMainToggleOn)
    }

    @Test
    fun reopenAlwaysStartsAtSimulatorSelectionAndClearsOldSelection() = runTest(testDispatcher) {
        // Persist login AND previous selections to simulate closing and reopening the app
        store.saveSession("Mohit", "9876543210")
        store.saveSelectedGame(GameOption.FREE_FIRE_MAX)
        store.saveSelectedFeature(DemoFeatureOption.ESP_VISUAL)

        val vm = createBootstrappedViewModel()
        val state = vm.uiState.value

        assertEquals(AppRoute.GAME_SELECTION, state.route)
        assertFalse(state.isFlowCompleted)
        assertFalse(state.isMainToggleOn)
        assertNull(state.selectedGame)
        assertNull(state.selectedFeature)
    }

    @Test
    fun cannotOpenFeaturePageWithoutSelectingProfile() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        vm.proceedFromGameSelection()
        assertEquals(AppRoute.GAME_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)
    }

    @Test
    fun cannotBypassToToggleTabOrToggleActionBeforeFlowCompletes() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        // Try jumping directly to PANEL tab before choosing profile
        vm.selectTab(DashboardTab.PANEL)
        assertEquals(AppRoute.GAME_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)

        // Try calling main toggle directly before completing flow
        vm.onMainTogglePressed()
        assertEquals(AppRoute.GAME_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isMainToggleOn)

        // Pick profile only (no feature yet), try jumping to PANEL tab
        vm.selectGame(GameOption.FREE_FIRE_INDIA)
        vm.selectTab(DashboardTab.PANEL)
        assertEquals(AppRoute.FEATURE_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)
    }

    @Test
    fun cannotOpenLoadingOrToggleWithoutSelectingFeature() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        vm.selectGame(GameOption.FREE_FIRE_INDIA)
        vm.proceedFromGameSelection()
        assertEquals(AppRoute.FEATURE_SELECTION, vm.uiState.value.route)

        // Attempt to proceed without picking a feature
        vm.proceedFromFeatureSelection()
        assertEquals(AppRoute.FEATURE_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)
    }

    @Test
    fun fullFlowCompletesAfter4SecondLoadingAndUnlocksTogglePage() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        // Step 1: Select profile -> Feature Selection directly
        vm.selectGame(GameOption.FREE_FIRE_INDIA)
        vm.proceedFromGameSelection()
        assertEquals(AppRoute.FEATURE_SELECTION, vm.uiState.value.route)

        // Step 2: Select feature -> ~4s Loading Screen
        vm.selectFeature(DemoFeatureOption.HEADSHOT_EFFECT)
        vm.proceedFromFeatureSelection()
        assertEquals(AppRoute.LOADING_FEATURE, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)

        // Halfway through loading, Toggle must NOT be unlocked yet
        advanceTimeBy(2000)
        runCurrent()
        assertEquals(AppRoute.LOADING_FEATURE, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)

        // Finish 4s loading -> Main ON/OFF Toggle page
        advanceTimeBy(2500)
        runCurrent()
        val finalState = vm.uiState.value
        assertEquals(AppRoute.MAIN, finalState.route)
        assertEquals(DashboardTab.PANEL, finalState.activeTab)
        assertTrue(finalState.isFlowCompleted)
        assertEquals(GameOption.FREE_FIRE_INDIA, finalState.selectedGame)
        assertEquals(DemoFeatureOption.HEADSHOT_EFFECT, finalState.selectedFeature)
        assertFalse(finalState.isMainToggleOn)
    }

    @Test
    fun backNavigationPreservesSelectionsAndCancelsLoading() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        vm.selectGame(GameOption.FREE_FIRE_MAX)
        vm.proceedFromGameSelection()
        vm.selectFeature(DemoFeatureOption.FLOATING_PANEL)
        vm.proceedFromFeatureSelection()
        assertEquals(AppRoute.LOADING_FEATURE, vm.uiState.value.route)

        // Press Back during Loading -> returns to Feature Selection and preserves selections
        assertTrue(vm.handleBackPressed())
        assertEquals(AppRoute.FEATURE_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)
        assertEquals(GameOption.FREE_FIRE_MAX, vm.uiState.value.selectedGame)
        assertEquals(DemoFeatureOption.FLOATING_PANEL, vm.uiState.value.selectedFeature)

        // Even after waiting past 4s, cancelled loading must NOT jump to Toggle
        advanceTimeBy(5000)
        runCurrent()
        assertEquals(AppRoute.FEATURE_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)

        // Press Back from Feature Selection -> returns to Simulator Selection preserving both
        assertTrue(vm.handleBackPressed())
        assertEquals(AppRoute.GAME_SELECTION, vm.uiState.value.route)
        assertEquals(GameOption.FREE_FIRE_MAX, vm.uiState.value.selectedGame)
        assertEquals(DemoFeatureOption.FLOATING_PANEL, vm.uiState.value.selectedFeature)
    }

    @Test
    fun changingSelectionRequiresCompletingLoadingAgain() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        // Complete flow once
        vm.selectGame(GameOption.FREE_FIRE_INDIA)
        vm.proceedFromGameSelection()
        vm.selectFeature(DemoFeatureOption.AUTO_AIM)
        vm.proceedFromFeatureSelection()
        advanceTimeBy(4500)
        runCurrent()
        assertTrue(vm.uiState.value.isFlowCompleted)

        // Change game / feature from Toggle page
        vm.openGameSelection()
        assertEquals(AppRoute.GAME_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)
        assertFalse(vm.uiState.value.isMainToggleOn)

        vm.selectGame(GameOption.FREE_FIRE_MAX)
        vm.proceedFromGameSelection()
        vm.selectFeature(DemoFeatureOption.PERFORMANCE_MODE)
        vm.proceedFromFeatureSelection()
        assertEquals(AppRoute.LOADING_FEATURE, vm.uiState.value.route)
        advanceTimeBy(4500)
        runCurrent()

        assertEquals(AppRoute.MAIN, vm.uiState.value.route)
        assertEquals(DashboardTab.PANEL, vm.uiState.value.activeTab)
        assertTrue(vm.uiState.value.isFlowCompleted)
        assertEquals(GameOption.FREE_FIRE_MAX, vm.uiState.value.selectedGame)
        assertEquals(DemoFeatureOption.PERFORMANCE_MODE, vm.uiState.value.selectedFeature)
    }

    @Test
    fun backFromPermissionsBeforeFlowCompletesGoesToSimulatorSelectionNotToggle() = runTest(testDispatcher) {
        store.saveSession("Mohit", "9876543210")
        val vm = createBootstrappedViewModel()

        vm.backToPermissionsFromFlow()
        assertEquals(AppRoute.MAIN, vm.uiState.value.route)
        assertEquals(DashboardTab.PERMISSIONS, vm.uiState.value.activeTab)
        assertFalse(vm.uiState.value.isFlowCompleted)

        // Pressing Back from Permissions must NOT jump to the Toggle page
        assertTrue(vm.handleBackPressed())
        assertEquals(AppRoute.GAME_SELECTION, vm.uiState.value.route)
        assertFalse(vm.uiState.value.isFlowCompleted)
    }
}
