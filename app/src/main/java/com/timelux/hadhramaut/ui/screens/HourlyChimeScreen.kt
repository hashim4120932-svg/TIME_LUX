package com.timelux.hadhramaut.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.timelux.hadhramaut.alarm.BatteryOptimizationHelper
import com.timelux.hadhramaut.audio.HourlyChimeEngine
import com.timelux.hadhramaut.data.SettingsRepository
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.ChimeTone
import com.timelux.hadhramaut.model.VoiceGender
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun HourlyChimeScreen(
    settings: TimeLuxSettings,
    repo: SettingsRepository,
    chimeEngine: HourlyChimeEngine,
    onReschedule: (TimeLuxSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exactOk = remember { BatteryOptimizationHelper.canScheduleExactAlarms(context) }
    val batteryOk = remember { BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                if (settings.isArabic) "التنبيه الصوتي لرأس كل ساعة" else "Hourly Voice Chime",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Test Voice Button
        item {
            Button(
                onClick = { chimeEngine.speakTime(LocalTime.now(), settings, isTest = true) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.VolumeUp, null)
                Spacer(Modifier.width(8.dp))
                Text(if (settings.isArabic) "اختبار الصوت" else "Test Voice Now", fontWeight = FontWeight.Bold)
            }
        }

        // Master Controls
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SwitchRow(if (settings.isArabic) "تفعيل التنبيه عند الدقيقة 00" else "Enable Hourly Chime (:00)", settings.hourlyChimeEnabled) {
                        scope.launch {
                            repo.setHourlyChimeEnabled(it)
                            onReschedule(settings.copy(hourlyChimeEnabled = it))
                        }
                    }
                    SwitchRow(if (settings.isArabic) "لغة الصوت: العربية" else "Voice Language: Arabic", settings.chimeVoiceArabic) {
                        scope.launch { repo.setChimeArabic(it) }
                    }
                    SwitchRow(if (settings.isArabic) "نطق الوقت كاملاً" else "Speak Full Time", settings.speakFullTime) {
                        scope.launch { repo.setSpeakFullTime(it) }
                    }
                    Text(if (settings.isArabic) "مستوى صوت التنبيه المستقل" else "Independent Chime Volume")
                    Slider(value = settings.chimeVolume, onValueChange = { scope.launch { repo.setChimeVolume(it) } })
                }
            }
        }

        // Voice Gender & Chime Tone
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (settings.isArabic) "اختيار الصوت" else "Voice Selection", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoiceGender.entries.forEach { gender ->
                            FilterChip(
                                selected = settings.chimeVoiceGender == gender,
                                onClick = { scope.launch { repo.setChimeGender(gender) } },
                                label = { Text(if (settings.isArabic) gender.titleAr else gender.titleEn) }
                            )
                        }
                    }
                    Text(if (settings.isArabic) "نغمة ما قبل النطق" else "Pre-Speech Chime Tone", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChimeTone.entries.take(3).forEach { tone ->
                            FilterChip(
                                selected = settings.chimeTone == tone,
                                onClick = { scope.launch { repo.setChimeTone(tone) } },
                                label = { Text(if (settings.isArabic) tone.titleAr else tone.titleEn) }
                            )
                        }
                    }
                }
            }
        }

        // Quiet Hours & Battery / Exact Alarm Permissions
        item {
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SwitchRow(if (settings.isArabic) "إيقاف التنبيه أثناء النوم (${settings.quietStartHour}:00 - ${settings.quietEndHour}:00)" else "Sleep Quiet Hours", settings.quietHoursEnabled) {
                        scope.launch { repo.setQuietEnabled(it) }
                    }
                    if (!exactOk) {
                        OutlinedButton(onClick = { BatteryOptimizationHelper.openExactAlarmSettings(context) }) {
                            Text(if (settings.isArabic) "منح إذن المنبه الدقيق" else "Grant Exact Alarm Permission")
                        }
                    }
                    if (!batteryOk) {
                        OutlinedButton(onClick = { BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(context) }) {
                            Text(if (settings.isArabic) "استثناء التطبيق من توفير البطارية" else "Disable Battery Optimization")
                        }
                    }
                }
            }
        }
    }
}
