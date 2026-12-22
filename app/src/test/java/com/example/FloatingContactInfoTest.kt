package com.example

import android.content.Context
import android.net.ConnectivityManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppRoute
import com.example.ui.FloatingContactInfoButton
import com.example.ui.LiveChatConfig
import com.example.ui.LiveChatOpenResult
import com.example.ui.WebsiteLiveChatPopup
import com.example.ui.theme.VglPanelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FloatingContactInfoTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonHiddenOnSplashAndLoginAndVisibleOnEveryPostLoginRoute() {
        assertFalse(LiveChatConfig.shouldShowButton(AppRoute.SPLASH))
        assertFalse(LiveChatConfig.shouldShowButton(AppRoute.LOGIN))

        assertTrue(LiveChatConfig.shouldShowButton(AppRoute.GAME_SELECTION))
        assertTrue(LiveChatConfig.shouldShowButton(AppRoute.LOADING_GAME))
        assertTrue(LiveChatConfig.shouldShowButton(AppRoute.FEATURE_SELECTION))
        assertTrue(LiveChatConfig.shouldShowButton(AppRoute.LOADING_FEATURE))
        assertTrue(LiveChatConfig.shouldShowButton(AppRoute.MAIN))
    }

    @Test
    fun onlyExactLiveChatUrlIsAllowed() {
        val exact = "https://chatrn.io/lilycute?utm_source=ig&utm_medium=social&utm_content=link_in_bio"
        assertEquals(exact, LiveChatConfig.LIVE_CHAT_URL)
        assertTrue(LiveChatConfig.isAllowedUrl(exact))
        assertFalse(LiveChatConfig.isAllowedUrl("https://evil.example.com"))
        assertFalse(LiveChatConfig.isAllowedUrl("https://chatrn.io/other"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val result = LiveChatConfig.openExternalChat(context, "https://other.example.com")
        assertEquals(LiveChatOpenResult.InvalidUrl, result)
    }

    @Test
    fun offlineDeviceReturnsNoInternetResult() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        shadowOf(cm).clearAllNetworks()
        assertFalse(LiveChatConfig.isInternetAvailable(context))
        assertEquals(LiveChatOpenResult.NoInternet, LiveChatConfig.openExternalChat(context))
    }

    @Test
    fun floatingButtonDisplaysLabelAndTriggersClick() {
        var clicked = false
        composeRule.setContent {
            VglPanelTheme {
                FloatingContactInfoButton(onClick = { clicked = true })
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("floating_contact_info_button").assertIsDisplayed()
        composeRule.onNodeWithText("CONTACT INFO").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_contact_info_button").performClick()
        assertTrue(clicked)
    }

    @Test
    fun liveChatPopupShowsExactCopyActionsAndError() {
        var clickHerePressed = false
        var dismissed = false
        composeRule.setContent {
            VglPanelTheme {
                WebsiteLiveChatPopup(
                    errorMessage = "No internet connection available. Please connect and try again.",
                    onOpenChatClick = { clickHerePressed = true },
                    onDismiss = { dismissed = true },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_chat_popup_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("WEBSITE LIVE CHAT").assertIsDisplayed()
        composeRule.onNodeWithText("Need Help? Contact Us Through Our Website.").assertIsDisplayed()
        composeRule.onNodeWithText("CLICK HERE").assertIsDisplayed()
        composeRule.onNodeWithTag("live_chat_error_message").assertIsDisplayed()

        composeRule.onNodeWithTag("live_chat_click_here_button").performClick()
        assertTrue(clickHerePressed)

        composeRule.onNodeWithTag("live_chat_close_button").performClick()
        assertTrue(dismissed)
    }
}
