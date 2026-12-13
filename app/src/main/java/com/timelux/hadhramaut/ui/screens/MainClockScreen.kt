package com.timelux.hadhramaut.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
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
import androidx.compose.ui.platform.LocalContext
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
    voiceStatus: String,
    onAskTimeVoice: () -> Unit,
    onOpenAod: () -> Unit,
    onOpenDesk: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "aurora")
    val auroraColor by infiniteTransition.animateColor(
        initialValue = Color(0xFF0D2B38),
        targetValue = Color(0xFF2B1648),
        animationSpec = infiniteRepeatable(tween(4500), RepeatMode.Reverse),
        label = "auroraColor"
    )

    val bgBrush = if (!settings.isDarkTheme) {
        when (settings.backgroundTheme) {
            BackgroundTheme.HADHRAMAUT_DAWN -> Brush.verticalGradient(listOf(Color(0xFFFFF8EC), Color(0xFFF3E2C7), Color(0xFFEBD2B0)))
            BackgroundTheme.MIDNIGHT_OBSIDIAN -> Brush.verticalGradient(listOf(Color(0xFFEEF2F8), Color(0xFFDCE4F2)))
            BackgroundTheme.ROYAL_CHAMPAGNE -> Brush.verticalGradient(listOf(Color(0xFFFAF6EE), Color(0xFFEDE0C4)))
            BackgroundTheme.AURORA_ANIMATED -> Brush.linearGradient(listOf(Color(0xFFE6F4F1), Color(0xFFEBE8FA), Color(0xFFFDF5E6)))
            BackgroundTheme.CALM_SAND -> Brush.verticalGradient(listOf(Color(0xFFF8EFE2), Color(0xFFE8D5BA)))
        }
    } else {
        when (settings.backgroundTheme) {
            BackgroundTheme.HADHRAMAUT_DAWN -> Brush.verticalGradient(listOf(Color(0xFF140D2A), Color(0xFF2C194D), Color(0xFF3A1E36)))
            BackgroundTheme.MIDNIGHT_OBSIDIAN -> Brush.verticalGradient(listOf(Color(0xFF070B14), Color(0xFF13203B)))
            BackgroundTheme.ROYAL_CHAMPAGNE -> Brush.verticalGradient(listOf(Color(0xFF1E1710), Color(0xFF382A18)))
            BackgroundTheme.AURORA_ANIMATED -> Brush.linearGradient(listOf(auroraColor, Color(0xFF0F2D27), Color(0xFF090B14)))
            BackgroundTheme.CALM_SAND -> Brush.verticalGradient(listOf(Color(0xFF2B1D14), Color(0xFF442E20)))
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush).padding(20.dp)) {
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
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        if (settings.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        null,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                FilledTonalButton(onClick = onToggleLanguage, shape = RoundedCornerShape(12.dp)) {
                    Text(if (settings.isArabic) "EN" else "عربي")
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RenderClockFace(now = now, settings = settings)
            Spacer(Modifier.height(18.dp))
            FilledTonalButton(
                onClick = onAskTimeVoice,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Mic, null)
                Spacer(Modifier.width(8.dp))
                Text(if (settings.isArabic) "اسأل الساعة: ما هي الساعة الآن؟" else "Ask: What time is it?")
            }
            if (voiceStatus.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(voiceStatus, style = MaterialTheme.typography.labelMedium, color = Color(settings.accentColorHex))
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElevatedButton(
                    onClick = onOpenAod,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Bedtime, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (settings.isArabic) "الشاشة الدائمة" else "Always On")
                }
                ElevatedButton(
                    onClick = onOpenDesk,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.DesktopWindows, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (settings.isArabic) "الوضع المكتبي" else "Desk Mode")
                }
            }
            TextButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    if (settings.isArabic) "تفعيل الشاشة الدائمة التلقائية للنظام (Screen Saver)" else "Enable System Auto Screen Saver",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
