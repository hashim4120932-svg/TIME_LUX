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
fun DeskModeScreen(settings: TimeLuxSettings, onExit: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var brightness by remember { mutableFloatStateOf(1.0f) }
    var selectedStyle by remember { mutableStateOf(ClockStyle.WALL_DIGITAL) }
    var showControls by remember { mutableStateOf(true) }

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
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showControls = !showControls }
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center).alpha(brightness),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "TIME LUX • DESK & NIGHTSTAND",
                fontSize = 11.sp,
                letterSpacing = 3.sp,
                color = Color(settings.accentColorHex).copy(alpha = 0.75f)
            )
            Spacer(Modifier.height(16.dp))
            RenderClockFace(
                now = now,
                settings = settings.copy(digitScale = 1.15f, isDarkTheme = true),
                overrideStyle = selectedStyle
            )
            Spacer(Modifier.height(14.dp))
            Text(
                if (settings.isArabic) "تريم – حضرموت" else "Tarim, Hadhramaut",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.5f)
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
                            selected = selectedStyle == ClockStyle.WALL_DIGITAL,
                            onClick = { selectedStyle = ClockStyle.WALL_DIGITAL },
                            label = { Text(if (settings.isArabic) "جدارية" else "Wall") }
                        )
                        FilterChip(
                            selected = selectedStyle == ClockStyle.DESK_PRO,
                            onClick = { selectedStyle = ClockStyle.DESK_PRO },
                            label = { Text(if (settings.isArabic) "رقمي" else "Digital") }
                        )
                        FilterChip(
                            selected = selectedStyle == ClockStyle.CLASSIC_ANALOG,
                            onClick = { selectedStyle = ClockStyle.CLASSIC_ANALOG },
                            label = { Text(if (settings.isArabic) "عقارب" else "Analog") }
                        )
                        FilterChip(
                            selected = selectedStyle == ClockStyle.FLIP_CLOCK,
                            onClick = { selectedStyle = ClockStyle.FLIP_CLOCK },
                            label = { Text("Flip") }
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
