package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppRoute
import com.example.ui.theme.DarkGreenAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.StatusMissing
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalTextPrimary
import com.example.ui.theme.TerminalTextSecondary
import com.example.ui.theme.VoidBlack

object LiveChatConfig {
    const val LIVE_CHAT_URL =
        "https://chatrn.io/lilycute?utm_source=ig&utm_medium=social&utm_content=link_in_bio"

    fun shouldShowButton(route: AppRoute): Boolean {
        return route != AppRoute.SPLASH && route != AppRoute.LOGIN
    }

    fun isAllowedUrl(url: String): Boolean {
        return url == LIVE_CHAT_URL
    }

    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun openExternalChat(
        context: Context,
        url: String = LIVE_CHAT_URL,
    ): LiveChatOpenResult {
        if (!isAllowedUrl(url)) {
            return LiveChatOpenResult.InvalidUrl
        }
        if (!isInternetAvailable(context)) {
            return LiveChatOpenResult.NoInternet
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            LiveChatOpenResult.Opened
        } catch (_: ActivityNotFoundException) {
            LiveChatOpenResult.NoBrowserFound
        }
    }
}

sealed interface LiveChatOpenResult {
    data object Opened : LiveChatOpenResult
    data object NoInternet : LiveChatOpenResult
    data object NoBrowserFound : LiveChatOpenResult
    data object InvalidUrl : LiveChatOpenResult
}

@Composable
fun FloatingContactInfoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "contact_fab_float")
    val floatOffsetY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float_y",
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_alpha",
    )

    val shape = RoundedCornerShape(24.dp)

    Surface(
        onClick = onClick,
        shape = shape,
        color = Color.Black.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, NeonGreen.copy(alpha = glowAlpha)),
        modifier = modifier
            .offset(y = floatOffsetY.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = NeonGreen.copy(alpha = 0.45f * glowAlpha),
                spotColor = NeonGreen.copy(alpha = 0.60f * glowAlpha),
            )
            .height(48.dp)
            .semantics { contentDescription = "Open Contact Info and Website Live Chat" }
            .testTag("floating_contact_info_button"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(DarkGreenAccent.copy(alpha = 0.85f))
                    .border(1.dp, NeonGreen.copy(alpha = 0.7f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = NeonGreenBright,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = "CONTACT INFO",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.9.sp,
                color = NeonGreenBright,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun WebsiteLiveChatPopup(
    errorMessage: String?,
    onOpenChatClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PanelSurface,
            border = BorderStroke(1.6.dp, NeonGreen.copy(alpha = 0.80f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .testTag("live_chat_popup_dialog"),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A1B11),
                                Color.Black,
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                // Close button (top right, 48.dp touch target)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("live_chat_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close live chat popup",
                        tint = TerminalTextSecondary,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    // Large glowing Live Chat emblem
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        NeonGreen.copy(alpha = 0.28f),
                                        DarkGreenAccent.copy(alpha = 0.55f),
                                        Color.Black,
                                    )
                                )
                            )
                            .border(2.dp, NeonGreen, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = "Website live chat icon",
                            tint = NeonGreenBright,
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "WEBSITE LIVE CHAT",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 1.6.sp,
                        color = NeonGreen,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Need Help? Contact Us Through Our Website.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TerminalTextPrimary,
                        textAlign = TextAlign.Center,
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StatusMissing.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, StatusMissing.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_chat_error_message"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Connection error",
                                    tint = StatusMissing,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = errorMessage,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = StatusMissing,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onOpenChatClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = VoidBlack,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("live_chat_click_here_button"),
                    ) {
                        Text(
                            text = "CLICK HERE",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Opens external website",
                            tint = VoidBlack,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, TerminalBorder),
                    ) {
                        Text(
                            text = "Opens official support link in external browser",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TerminalTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}
