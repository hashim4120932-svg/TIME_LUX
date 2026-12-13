package com.timelux.hadhramaut.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.ClockStyle
import com.timelux.hadhramaut.ui.components.RenderClockFace
import kotlinx.coroutines.delay
import java.time.LocalDateTime

@Composable
fun DeskModeScreen(settings: TimeLuxSettings, onExit: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050608))
            .clickable { onExit() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TIME LUX • DESK & NIGHTSTAND", fontSize = 11.sp, letterSpacing = 3.sp, color = Color(settings.accentColorHex).copy(alpha = 0.7f))
            Spacer(Modifier.height(16.dp))
            RenderClockFace(now = now, settings = settings.copy(digitScale = 1.25f), overrideStyle = ClockStyle.WALL_DIGITAL)
            Spacer(Modifier.height(18.dp))
            Text(
                if (settings.isArabic) "تريم – حضرموت • المس للشاشة الرئيسية" else "Tarim, Hadhramaut • Tap to exit",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}
