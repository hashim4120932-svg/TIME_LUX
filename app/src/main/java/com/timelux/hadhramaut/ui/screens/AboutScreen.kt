package com.timelux.hadhramaut.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timelux.hadhramaut.R
import com.timelux.hadhramaut.data.TimeLuxSettings

@Composable
fun AboutScreen(settings: TimeLuxSettings) {
    val context = LocalContext.current
    val gold = Color(0xFFD4AF37)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_timelux_logo),
            contentDescription = "TIME LUX",
            modifier = Modifier.size(96.dp).clip(CircleShape).border(2.dp, gold, CircleShape)
        )
        Text("TIME LUX", fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp, color = gold)
        Text(
            if (settings.isArabic) "ساعة فجر حضرموت العالمية" else "Hadhramaut Dawn Luxury Clock",
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, gold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("تصميم وإعداد", fontSize = 14.sp, color = gold, fontWeight = FontWeight.SemiBold)
                Text(
                    "أبو مالك هاشم بلقصير الحضرمي",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = gold.copy(alpha = 0.2f))
                Text("الموقع: اليمن – حضرموت – تريم – ديار آل قصير.", textAlign = TextAlign.Center)
                Text("جوال / واتساب: 777759521", fontWeight = FontWeight.Medium)

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val url = "https://wa.me/967777759521"
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Chat, null)
                    Spacer(Modifier.width(8.dp))
                    Text("تواصل مباشر عبر واتساب", fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (settings.isArabic) "البنية التقنية" else "Technical Architecture",
                    fontWeight = FontWeight.Bold,
                    color = gold
                )
                Text(
                    "Kotlin • Jetpack Compose • Material 3 • AlarmManager Exact Scheduling • Android TextToSpeech • DataStore • AppWidget",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
        }

        Text(
            "© جميع الحقوق محفوظة – أبو مالك هاشم بلقصير الحضرمي.",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = gold,
            textAlign = TextAlign.Center
        )
    }
}
