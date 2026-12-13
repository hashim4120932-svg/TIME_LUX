package com.timelux.hadhramaut.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.BackgroundTheme
import com.timelux.hadhramaut.ui.components.RenderClockFace
import kotlinx.coroutines.delay
import java.time.LocalDateTime

@Composable
fun MainClockScreen(
    settings: TimeLuxSettings,
    onOpenAod: () -> Unit,
    onOpenDesk: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }

    val bgBrush = when (settings.backgroundTheme) {
        BackgroundTheme.HADHRAMAUT_DAWN -> Brush.verticalGradient(listOf(Color(0xFF0A0B0F), Color(0xFF1D162B), Color(0xFF0D0F17)))
        BackgroundTheme.MIDNIGHT_OBSIDIAN -> Brush.verticalGradient(listOf(Color(0xFF050608), Color(0xFF10131C)))
        BackgroundTheme.ROYAL_CHAMPAGNE -> Brush.verticalGradient(listOf(Color(0xFFF9F6EE), Color(0xFFECE4D0)))
        BackgroundTheme.AURORA_ANIMATED -> Brush.linearGradient(listOf(Color(0xFF0B1F2A), Color(0xFF1C1538), Color(0xFF0A0B0F)))
        BackgroundTheme.CALM_SAND -> Brush.verticalGradient(listOf(Color(0xFF211C17), Color(0xFF12100E)))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush).padding(20.dp)) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("TIME LUX", fontWeight = FontWeight.Bold, color = Color(settings.accentColorHex))
                Text(
                    if (settings.isArabic) "ساعة فجر حضرموت" else "Hadhramaut Dawn",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onToggleTheme) {
                    Icon(if (settings.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, null)
                }
                FilledTonalButton(onClick = onToggleLanguage, shape = RoundedCornerShape(12.dp)) {
                    Text(if (settings.isArabic) "EN" else "عربي")
                }
            }
        }

        // Center Clock
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RenderClockFace(now = now, settings = settings)
        }

        // Bottom Quick Modes
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedButton(
                onClick = onOpenAod,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Bedtime, null)
                Spacer(Modifier.width(8.dp))
                Text(if (settings.isArabic) "الشاشة الدائمة" else "Always On")
            }
            ElevatedButton(
                onClick = onOpenDesk,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.DesktopWindows, null)
                Spacer(Modifier.width(8.dp))
                Text(if (settings.isArabic) "الوضع المكتبي" else "Desk Mode")
            }
        }
    }
}
