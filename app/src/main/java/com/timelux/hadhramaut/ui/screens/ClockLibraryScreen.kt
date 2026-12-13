package com.timelux.hadhramaut.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.timelux.hadhramaut.data.SettingsRepository
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.BackgroundTheme
import com.timelux.hadhramaut.model.ClockStyle
import com.timelux.hadhramaut.ui.components.RenderClockFace
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@Composable
fun ClockLibraryScreen(settings: TimeLuxSettings, repo: SettingsRepository) {
    val scope = rememberCoroutineScope()
    val now = remember { LocalDateTime.now() }
    var previewStyle by remember { mutableStateOf(settings.clockStyle) }

    val colors = listOf(0xFFD4AF37L, 0xFF38BDF8L, 0xFF10B981L, 0xFFF43F5EL, 0xFFA855F7L, 0xFFFFFFFFL)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                if (settings.isArabic) "مكتبة الساعات والتخصيص" else "Clock Library & Customizer",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Live Preview Card
        item {
            Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (settings.isArabic) "معاينة حية: ${previewStyle.titleAr}" else "Live Preview: ${previewStyle.titleEn}",
                        color = Color(settings.accentColorHex),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(12.dp))
                    RenderClockFace(now = now, settings = settings, overrideStyle = previewStyle, compact = true)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { scope.launch { repo.setClockStyle(previewStyle) } }) {
                        Text(if (settings.isArabic) "اعتماد هذا التصميم" else "Apply This Design")
                    }
                }
            }
        }

        // Styles Horizontal Picker
        item {
            Text(if (settings.isArabic) "اختر شكل الساعة (13 تصميماً)" else "Choose Clock Style (13 Designs)", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ClockStyle.entries) { style ->
                    val selected = style == previewStyle
                    FilterChip(
                        selected = selected,
                        onClick = { previewStyle = style },
                        label = { Text(if (settings.isArabic) style.titleAr else style.titleEn) }
                    )
                }
            }
        }

        // Background Themes
        item {
            Text(if (settings.isArabic) "الخلفية" else "Background", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BackgroundTheme.entries) { bg ->
                    FilterChip(
                        selected = bg == settings.backgroundTheme,
                        onClick = { scope.launch { repo.setBackgroundTheme(bg) } },
                        label = { Text(if (settings.isArabic) bg.titleAr else bg.titleEn) }
                    )
                }
            }
        }

        // Accent Colors
        item {
            Text(if (settings.isArabic) "لون الأرقام والإبراز" else "Accent & Digit Color", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                colors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (settings.accentColorHex == hex) 3.dp else 1.dp,
                                color = if (settings.accentColorHex == hex) MaterialTheme.colorScheme.onBackground else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { scope.launch { repo.setAccentColor(hex) } }
                            .padding(3.dp)
                    ) {
                        Surface(color = Color(hex), shape = CircleShape, modifier = Modifier.fillMaxSize()) {}
                    }
                }
            }
        }

        // Toggles & Sliders
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SwitchRow(if (settings.isArabic) "إظهار الثواني" else "Show Seconds", settings.showSeconds) {
                        scope.launch { repo.setShowSeconds(it) }
                    }
                    SwitchRow(if (settings.isArabic) "إظهار التاريخ" else "Show Date", settings.showDate) {
                        scope.launch { repo.setShowDate(it) }
                    }
                    SwitchRow(if (settings.isArabic) "إظهار اليوم" else "Show Day", settings.showDay) {
                        scope.launch { repo.setShowDay(it) }
                    }
                    SwitchRow(if (settings.isArabic) "نظام 24 ساعة" else "24-Hour Format", settings.is24Hour) {
                        scope.launch { repo.set24Hour(it) }
                    }
                    Text(if (settings.isArabic) "حجم الأرقام" else "Digit Size")
                    Slider(
                        value = settings.digitScale,
                        onValueChange = { scope.launch { repo.setDigitScale(it) } },
                        valueRange = 0.7f..1.35f
                    )
                    Text(if (settings.isArabic) "المسافة بين الأرقام" else "Digit Spacing")
                    Slider(
                        value = settings.digitSpacing,
                        onValueChange = { scope.launch { repo.setDigitSpacing(it) } },
                        valueRange = 0f..10f
                    )
                }
            }
        }
    }
}

@Composable
fun SwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
