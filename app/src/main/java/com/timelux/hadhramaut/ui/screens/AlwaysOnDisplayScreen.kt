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
fun AlwaysOnDisplayScreen(settings: TimeLuxSettings, onExit: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var shiftX by remember { mutableIntStateOf(0) }
    var shiftY by remember { mutableIntStateOf(0) }

    // Burn-in protection: subtle pixel shift every 45 seconds
    LaunchedEffect(Unit) {
        var step = 0
        while (true) {
            now = LocalDateTime.now()
            if (step % 45 == 0) {
                val offsets = listOf(-10, -5, 0, 5, 10)
                shiftX = offsets[(step / 45) % offsets.size]
                shiftY = offsets[((step / 45) + 2) % offsets.size]
            }
            step++
            delay(1000)
        }
    }

    val style = if (settings.aodIsAnalog) ClockStyle.CLASSIC_ANALOG else ClockStyle.MINIMAL
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onExit() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .offset(x = shiftX.dp, y = shiftY.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RenderClockFace(now = now, settings = settings.copy(showSeconds = false), overrideStyle = style)
            Spacer(Modifier.height(24.dp))
            Text(
                if (settings.isArabic) "المس الشاشة للخروج من وضع الشاشة الدائمة" else "Tap anywhere to exit Always On Display",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.25f)
            )
        }
    }
}
