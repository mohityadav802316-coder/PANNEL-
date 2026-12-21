package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CyberGridBackdrop
import com.example.ui.StatusPill
import com.example.ui.theme.*

private val Gold = Color(0xFFFFC400)
private val GoldLight = Color(0xFFFFE082)
const val UPI_ID = "mohityadav802316-1@okhdfcbank"

class ContactActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); enableEdgeToEdge()
        setContent {
            VglPanelTheme {
                BackHandler { returnToDashboardAndResetOff() }
                FullScreenPaymentView(onReturnClick = { returnToDashboardAndResetOff() })
            }
        }
    }
    private fun returnToDashboardAndResetOff() { setResult(RESULT_OK); finish() }
    companion object {
        const val EXTRA_CONTACT_EMAIL = "extra_contact_email"
        fun createIntent(context: Context, emailText: String) =
            Intent(context, ContactActivity::class.java)
                .apply { putExtra(EXTRA_CONTACT_EMAIL, emailText) }
    }
}

@Composable
private fun FullScreenPaymentView(onReturnClick: () -> Unit) {
    val context = LocalContext.current
    var reference by remember { mutableStateOf("") }
    val infinite = rememberInfiniteTransition(label = "fx")
    val glow by infinite.animateFloat(0.55f, 1f,
        infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing),
        RepeatMode.Reverse), label = "glow")
    val scanY by infinite.animateFloat(0f, 1f,
        infiniteRepeatable(tween(3800, easing = LinearEasing),
        RepeatMode.Restart), label = "scan")

    CyberGridBackdrop(showMatrixArt = true, showScanlines = true, glowIntensity = 1.0f) {
        Canvas(Modifier.fillMaxSize()) {
            val y = size.height * scanY
            drawLine(Brush.horizontalGradient(listOf(Color.Transparent,
                NeonGreen.copy(.45f*glow), NeonGreenBright.copy(.7f*glow),
                NeonGreen.copy(.45f*glow), Color.Transparent)),
                Offset(0f,y), Offset(size.width,y), 3.dp.toPx())
            val pad=18.dp.toPx(); val len=28.dp.toPx(); val s=2.dp.toPx()
            val f=NeonGreen.copy(.7f*glow)
            drawLine(f,Offset(pad,pad),Offset(pad+len,pad),s)
            drawLine(f,Offset(pad,pad),Offset(pad,pad+len),s)
            drawLine(f,Offset(size.width-pad,pad),Offset(size.width-pad-len,pad),s)
            drawLine(f,Offset(size.width-pad,pad),Offset(size.width-pad,pad+len),s)
            drawLine(f,Offset(pad,size.height-pad),Offset(pad+len,size.height-pad),s)
            drawLine(f,Offset(pad,size.height-pad),Offset(pad,size.height-pad-len),s)
            drawLine(f,Offset(size.width-pad,size.height-pad),
                Offset(size.width-pad-len,size.height-pad),s)
            drawLine(f,Offset(size.width-pad,size.height-pad),
                Offset(size.width-pad,size.height-pad-len),s)
        }
        Column(Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal=20.dp, vertical=14.dp)
            .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {

            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.SpaceBetween) {
                IconButton(onClick=onReturnClick){
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack,"Back",tint=NeonGreen) }
                StatusPill(text="FULL-SCREEN ACTIVE", color=NeonGreenBright)
                Spacer(Modifier.width(48.dp))
            }
            Text("👑", fontSize=54.sp)
            Surface(shape=RoundedCornerShape(18.dp), color=Color.Black,
                border=BorderStroke(3.dp,Gold), modifier=Modifier.fillMaxWidth()) {
                Text("»  Please Pay  «", Modifier.padding(10.dp), color=Color.White,
                    fontSize=38.sp, fontWeight=FontWeight.Black,
                    fontStyle=FontStyle.Italic, textAlign=TextAlign.Center)
            }
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("₹49", fontSize=96.sp, fontWeight=FontWeight.Black,
                    fontStyle=FontStyle.Italic,
                    style=TextStyle(brush=Brush.verticalGradient(
                        listOf(GoldLight,Gold,Color(0xFFFF8F00))),
                        shadow=Shadow(Color.Black,Offset(4f,4f),2f)))
                Text("⏳", fontSize=64.sp)
            }
            Surface(shape=RoundedCornerShape(6.dp), color=Color(0xFFD50000),
                modifier=Modifier.fillMaxWidth(.92f)) {
                Row(Modifier.padding(8.dp), horizontalArrangement=Arrangement.Center) {
                    Text("for ",color=Color.White,fontSize=34.sp,
                        fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic)
                    Text("14 ",color=Color.Yellow,fontSize=34.sp,
                        fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic)
                    Text("Days",color=Color.White,fontSize=34.sp,
                        fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic)
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(shape=RoundedCornerShape(20.dp), color=Color.Black.copy(.92f),
                border=BorderStroke(3.dp,Gold), modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp),
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("UPI ▸",color=Color.White,fontSize=42.sp,
                        fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic)
                    Text("Unified Payments Interface",color=Color.White,fontSize=14.sp)
                    Spacer(Modifier.height(10.dp))
                    Surface(shape=RoundedCornerShape(12.dp),color=Color(0xFF1A1A1A),
                        border=BorderStroke(1.dp,Color.Gray),
                        modifier=Modifier.fillMaxWidth()){
                        Text(UPI_ID,Modifier.padding(12.dp).testTag("upi_id_text"),
                            color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold,
                            textAlign=TextAlign.Center,maxLines=1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick={
                val cb=context.getSystemService(Context.CLIPBOARD_SERVICE)
                    as ClipboardManager
                cb.setPrimaryClip(ClipData.newPlainText("UPI ID",UPI_ID))
                Toast.makeText(context,"UPI ID Copied",Toast.LENGTH_SHORT).show()
            }, colors=ButtonDefaults.buttonColors(containerColor=Gold,
                contentColor=Color.Black), shape=RoundedCornerShape(50.dp),
               modifier=Modifier.fillMaxWidth(.7f).height(58.dp)
                   .testTag("copy_upi_button")) {
                Icon(Icons.Rounded.ContentPaste,null); Spacer(Modifier.width(8.dp))
                Text("Copy",fontSize=26.sp,fontWeight=FontWeight.Black,
                    fontStyle=FontStyle.Italic)
            }
            Spacer(Modifier.height(16.dp))
            Surface(shape=RoundedCornerShape(20.dp),color=Color.Black.copy(.92f),
                border=BorderStroke(3.dp,Gold),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(16.dp),
                    horizontalAlignment=Alignment.CenterHorizontally){
                    Text("⚠ After Payment Please",color=Color.White,fontSize=20.sp,
                        fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,
                        textAlign=TextAlign.Center)
                    Text("Enter Reference Number",color=Color.Yellow,fontSize=22.sp,
                        fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,
                        textAlign=TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value=reference,onValueChange={reference=it},
                        singleLine=true,
                        placeholder={Text("Reference Number Here...")},
                        leadingIcon={Icon(Icons.Rounded.Keyboard,null)},
                        keyboardOptions=KeyboardOptions(
                            keyboardType=KeyboardType.Number),
                        modifier=Modifier.fillMaxWidth().testTag("reference_input"))
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick={
                if(reference.isBlank())
                    Toast.makeText(context,"Reference Number daalo",
                        Toast.LENGTH_SHORT).show()
                else {
                    // TODO: अपना save logic यहाँ लगाओ
                    Toast.makeText(context,"Saved: $reference",
                        Toast.LENGTH_LONG).show()
                }
            }, colors=ButtonDefaults.buttonColors(
                containerColor=Color(0xFF00C853),contentColor=Color.White),
               shape=RoundedCornerShape(50.dp),
               modifier=Modifier.fillMaxWidth().height(64.dp)
                   .testTag("save_button")) {
                Icon(Icons.Rounded.CheckCircle,null,Modifier.size(32.dp))
                Spacer(Modifier.width(8.dp))
                Text("And Save",fontSize=30.sp,fontWeight=FontWeight.Black,
                    fontStyle=FontStyle.Italic)
            }
            Spacer(Modifier.height(10.dp))
            Text("VGL PHYCHO PANNEL",fontFamily=OrbitronFontFamily,
                fontWeight=FontWeight.Bold,letterSpacing=3.2.sp,color=NeonGreen)
        }
    }
}