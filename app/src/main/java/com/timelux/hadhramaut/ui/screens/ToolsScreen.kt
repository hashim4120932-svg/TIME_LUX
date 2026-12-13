package com.timelux.hadhramaut.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.WorldCity
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ToolsScreen(settings: TimeLuxSettings) {
    var selectedTool by remember { mutableIntStateOf(0) }
    val tabs = if (settings.isArabic) listOf("العالمية", "المؤقت", "الإيقاف", "بومودورو") else listOf("World", "Timer", "Stopwatch", "Pomodoro")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(selectedTabIndex = selectedTool) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTool == idx, onClick = { selectedTool = idx }, text = { Text(title) })
            }
        }
        Spacer(Modifier.height(16.dp))
        when (selectedTool) {
            0 -> WorldClockView(settings.isArabic)
            1 -> CountdownView(settings.isArabic)
            2 -> StopwatchView(settings.isArabic)
            3 -> PomodoroView(settings.isArabic)
        }
    }
}

@Composable
private fun WorldClockView(isArabic: Boolean) {
    val cities = remember {
        listOf(
            WorldCity("tarim", "تريم – حضرموت", "Tarim, Yemen", "Asia/Aden"),
            WorldCity("riyadh", "الرياض", "Riyadh", "Asia/Riyadh"),
            WorldCity("dubai", "دبي", "Dubai", "Asia/Dubai"),
            WorldCity("london", "لندن", "London", "Europe/London"),
            WorldCity("ny", "نيويورك", "New York", "America/New_York"),
            WorldCity("tokyo", "طوكيو", "Tokyo", "Asia/Tokyo")
        )
    }
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1000); tick++ } }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(cities) { city ->
            val zdt = ZonedDateTime.now(ZoneId.of(city.zoneId))
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isArabic) city.nameAr else city.nameEn, fontWeight = FontWeight.Bold)
                    Text(zdt.format(DateTimeFormatter.ofPattern("hh:mm:ss a")), fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun CountdownView(isArabic: Boolean) {
    var secondsLeft by remember { mutableIntStateOf(300) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
        if (secondsLeft == 0) running = false
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60), fontSize = 54.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { running = !running }) { Text(if (running) (if (isArabic) "إيقاف" else "Pause") else (if (isArabic) "ابدأ" else "Start")) }
            OutlinedButton(onClick = { running = false; secondsLeft = 300 }) { Text(if (isArabic) "إعادة" else "Reset") }
        }
    }
}

@Composable
private fun StopwatchView(isArabic: Boolean) {
    var ms by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) {
            delay(50)
            ms += 50
        }
    }
    val secs = (ms / 1000) % 60
    val mins = (ms / 60000)
    val cs = (ms % 1000) / 10
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(String.format("%02d:%02d.%02d", mins, secs, cs), fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { running = !running }) { Text(if (running) (if (isArabic) "إيقاف" else "Stop") else (if (isArabic) "تشغيل" else "Start")) }
            OutlinedButton(onClick = { running = false; ms = 0L }) { Text(if (isArabic) "تصفير" else "Reset") }
        }
    }
}

@Composable
private fun PomodoroView(isArabic: Boolean) {
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(if (isArabic) "جلسة تركيز بومودورو (25 دقيقة)" else "Pomodoro Focus (25 min)", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60), fontSize = 54.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { running = !running }) { Text(if (running) (if (isArabic) "إيقاف" else "Pause") else (if (isArabic) "ابدأ التركيز" else "Focus")) }
            OutlinedButton(onClick = { running = false; secondsLeft = 25 * 60 }) { Text(if (isArabic) "إعادة" else "Reset") }
        }
    }
}
