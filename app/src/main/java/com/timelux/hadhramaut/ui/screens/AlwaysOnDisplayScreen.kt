package com.timelux.hadhramaut.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
    var brightness by remember { mutableFloatStateOf(settings.aodBrightness.coerceIn(0.25f, 1f)) }
    var selectedStyle by remember {
        mutableStateOf(if (settings.aodIsAnalog) ClockStyle.CLASSIC_ANALOG else ClockStyle.MINIMAL)
    }
    var showControls by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        var step = 0
        while (true) {
            now = LocalDateTime.now()
            if (step % 30 == 0) {
                val offsets = listOf(-10, -5, 0, 5, 10)
                shiftX = offsets[(step / 30) % offsets.size]
                shiftY = offsets[((step / 30) + 2) % offsets.size]
            }
            step++
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showControls = !showControls }
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = shiftX.dp, y = shiftY.dp)
                .alpha(brightness),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RenderClockFace(
                now = now,
                settings = settings.copy(showSeconds = false, isDarkTheme = true),
                overrideStyle = selectedStyle
            )
        }

        AnimatedVisibility(
            visible = showControls,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF14161F))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = selectedStyle == ClockStyle.MINIMAL,
                            onClick = { selectedStyle = ClockStyle.MINIMAL },
                            label = { Text(if (settings.isArabic) "رقمي" else "Digital") }
                        )
                        FilterChip(
                            selected = selectedStyle == ClockStyle.WALL_DIGITAL,
                            onClick = { selectedStyle = ClockStyle.WALL_DIGITAL },
                            label = { Text(if (settings.isArabic) "جدارية" else "Wall") }
                        )
                        FilterChip(
                            selected = selectedStyle == ClockStyle.CLASSIC_ANALOG,
                            onClick = { selectedStyle = ClockStyle.CLASSIC_ANALOG },
                            label = { Text(if (settings.isArabic) "عقارب" else "Analog") }
                        )
                        FilterChip(
                            selected = selectedStyle == ClockStyle.LUXURY_CLASSIC,
                            onClick = { selectedStyle = ClockStyle.LUXURY_CLASSIC },
                            label = { Text(if (settings.isArabic) "فاخرة" else "Luxury") }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(if (settings.isArabic) "السطوع" else "Brightness", fontSize = 12.sp, color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = 0.2f..1f,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onExit) {
                            Text(if (settings.isArabic) "خروج" else "Exit")
                        }
                    }
                }
            }
        }
    }
}
