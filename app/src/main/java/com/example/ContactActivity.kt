package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VglPanelTheme

private val HackGreen = Color(0xFF00E676)
private val DimGreen = Color(0xFF00803F)

class ContactActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VglPanelTheme {
                BackHandler { returnToDashboardAndResetOff() }
                FullScreenPaymentView(onReturnClick = { returnToDashboardAndResetOff() })
            }
        }
    }

    private fun returnToDashboardAndResetOff() {
        setResult(RESULT_OK)
        finish()
    }

    companion object {
        const val EXTRA_CONTACT_EMAIL = "extra_contact_email"
        fun createIntent(context: Context, emailText: String) =
            Intent(context, ContactActivity::class.java)
                .apply { putExtra(EXTRA_CONTACT_EMAIL, emailText) }
    }
}

@Composable
private fun HackText(text: String, size: Int = 14, color: Color = HackGreen) {
    Text(text, color = color, fontSize = size.sp, fontFamily = FontFamily.Monospace)
}

@Composable
private fun CodeRain() {
    val time by rememberInfiniteTransition(label = "rain").animateFloat(
        0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "time"
    )
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.MONOSPACE }
    }
    Canvas(Modifier.fillMaxSize()) {
        val word = "FF INDIA "
        val line = 15.sp.toPx()
        val gap = 30.dp.toPx()
        val tail = word.length * 2
        val total = size.height + tail * line
        paint.textSize = 12.sp.toPx()
        for (column in 0..(size.width / gap).toInt()) {
            val speed = 1 + column % 3
            val head = ((time * speed + column * 0.37f) % 1f) * total
            for (i in 0 until tail) {
                val y = head - i * line
                if (y < 0f || y > size.height + line) continue
                val letter = word[(tail - 1 - i) % word.length].toString()
                paint.color = HackGreen.copy(alpha = 0.45f * (1f - i.toFloat() / tail)).toArgb()
                drawContext.canvas.nativeCanvas.drawText(letter, column * gap, y, paint)
            }
        }
    }
}

@Composable
private fun FullScreenPaymentView(onReturnClick: () -> Unit) {
    val context = LocalContext.current
    var reference by rememberSaveable { mutableStateOf("") }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
    CodeRain()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onReturnClick, modifier = Modifier.align(Alignment.Start)) {
            HackText("< back")
        }
        HackText("> premium_access", 18)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.9f))
                .border(1.dp, HackGreen)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HackText("₹29", 40)
            HackText("7 din ke liye (for 7 days)", 14, Color.White)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.9f))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HackText("1. QR scan karke ₹29 pay karein", 13, Color.White)
            HackText("2. Payment ka UTR / Ref number dekhein", 13, Color.White)
            HackText("3. Number neeche likh kar Submit dabayein", 13, Color.White)
        }

        Box(
            modifier = Modifier
                .size(220.dp)
                .background(Color.Black)
                .border(1.dp, HackGreen)
                .padding(8.dp)
                .testTag("qr_box"),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.qr_code),
                contentDescription = "Payment QR code",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().background(Color.White)
            )
        }
        OutlinedTextField(
            value = reference,
            onValueChange = { new -> reference = new.filter { it.isDigit() } },
            singleLine = true,
            shape = RectangleShape,
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp),
            placeholder = { HackText("UTR / Ref number", color = DimGreen) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = HackGreen,
                unfocusedTextColor = HackGreen,
                focusedContainerColor = Color.Black,
                unfocusedContainerColor = Color.Black,
                focusedBorderColor = HackGreen,
                unfocusedBorderColor = DimGreen,
                cursorColor = HackGreen
            ),
            modifier = Modifier.fillMaxWidth().testTag("reference_input")
        )

        OutlinedButton(
            onClick = {
                val message = if (reference.isBlank()) {
                    "Pehle Ref number likhein"
                } else {
                    // TODO: yahan apna save logic lagao
                    "Entered: $reference"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            },
            shape = RectangleShape,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Black),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_button")
        ) {
            HackText("[ SUBMIT ]")
        }

        HackText("VGL PHYCHO PANNEL", 11, DimGreen)
    }
    }
}
