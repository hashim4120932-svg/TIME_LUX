package com.timelux.hadhramaut.ui.screens

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import com.timelux.hadhramaut.alarm.HourlyChimeScheduler
import com.timelux.hadhramaut.audio.HourlyChimeEngine
import com.timelux.hadhramaut.audio.VoiceQueryHelper
import com.timelux.hadhramaut.data.SettingsRepository
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.ui.screens.*
import com.timelux.hadhramaut.ui.theme.TimeLuxTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    private lateinit var repo: SettingsRepository
    private lateinit var chimeEngine: HourlyChimeEngine
    private var voiceQueryHelper: VoiceQueryHelper? = null

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repo = SettingsRepository(this)
        chimeEngine = HourlyChimeEngine(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val settings by repo.settingsFlow.collectAsState(initial = TimeLuxSettings())
            val scope = rememberCoroutineScope()
            var showSplash by remember { mutableStateOf(true) }
            var currentTab by remember { mutableIntStateOf(0) }
            var isAodActive by remember { mutableStateOf(false) }
            var isDeskMode by remember { mutableStateOf(false) }
            var voiceStatus by remember { mutableStateOf("") }

            DisposableEffect(settings) {
                voiceQueryHelper = VoiceQueryHelper(
                    context = this@MainActivity,
                    onTimeAsked = {
                        chimeEngine.speakTime(LocalTime.now(), settings, isTest = true)
                    },
                    onStatus = { voiceStatus = it }
                )
                onDispose { voiceQueryHelper?.destroy() }
            }

            LaunchedEffect(settings.autoNightstandMode) {
                while (true) {
                    if (settings.autoNightstandMode && isCharging() && isLandscape()) {
                        isDeskMode = true
                    }
                    delay(3000)
                }
            }

            LaunchedEffect(isDeskMode, isAodActive) {
                if (isDeskMode || isAodActive) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(Unit) {
                delay(2000)
                showSplash = false
            }

            val direction = if (settings.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                TimeLuxTheme(darkTheme = settings.isDarkTheme, accentColor = Color(settings.accentColorHex)) {
                    when {
                        showSplash -> SplashScreen(isArabic = settings.isArabic)
                        isAodActive -> AlwaysOnDisplayScreen(
                            settings = settings,
                            onExit = { isAodActive = false }
                        )
                        isDeskMode -> DeskModeScreen(
                            settings = settings,
                            onExit = { isDeskMode = false }
                        )
                        else -> Scaffold(
                            bottomBar = {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentTab == 0,
                                        onClick = { currentTab = 0 },
                                        icon = { Icon(Icons.Rounded.Schedule, null) },
                                        label = { Text(if (settings.isArabic) "الساعة" else "Clock") }
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 1,
                                        onClick = { currentTab = 1 },
                                        icon = { Icon(Icons.Rounded.Palette, null) },
                                        label = { Text(if (settings.isArabic) "التصاميم" else "Styles") }
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 2,
                                        onClick = { currentTab = 2 },
                                        icon = { Icon(Icons.Rounded.RecordVoiceOver, null) },
                                        label = { Text(if (settings.isArabic) "الصوت" else "Chime") }
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 3,
                                        onClick = { currentTab = 3 },
                                        icon = { Icon(Icons.Rounded.Timer, null) },
                                        label = { Text(if (settings.isArabic) "الأدوات" else "Tools") }
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 4,
                                        onClick = { currentTab = 4 },
                                        icon = { Icon(Icons.Rounded.Info, null) },
                                        label = { Text(if (settings.isArabic) "حول" else "About") }
                                    )
                                }
                            }
                        ) { padding ->
                            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                                Crossfade(targetState = currentTab, label = "tab") { tab ->
                                    when (tab) {
                                        0 -> MainClockScreen(
                                            settings = settings,
                                            voiceStatus = voiceStatus,
                                            onAskTimeVoice = {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    this@MainActivity,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (!granted) {
                                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                } else {
                                                    voiceQueryHelper?.startListening(settings.isArabic)
                                                }
                                            },
                                            onOpenAod = { isAodActive = true },
                                            onOpenDesk = { isDeskMode = true },
                                            onToggleTheme = { scope.launch { repo.setDarkTheme(!settings.isDarkTheme) } },
                                            onToggleLanguage = { scope.launch { repo.setArabic(!settings.isArabic) } }
                                        )
                                        1 -> ClockLibraryScreen(settings = settings, repo = repo)
                                        2 -> HourlyChimeScreen(
                                            settings = settings,
                                            repo = repo,
                                            chimeEngine = chimeEngine,
                                            onReschedule = { HourlyChimeScheduler.scheduleNextHour(this@MainActivity, it) }
                                        )
                                        3 -> ToolsScreen(settings = settings)
                                        4 -> AboutScreen(settings = settings)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun isCharging(): Boolean {
        val status = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val plugged = status?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        return plugged == BatteryManager.BATTERY_PLUGGED_AC ||
            plugged == BatteryManager.BATTERY_PLUGGED_USB ||
            plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS
    }

    private fun isLandscape(): Boolean {
        return resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    override fun onDestroy() {
        voiceQueryHelper?.destroy()
        chimeEngine.shutdown()
        super.onDestroy()
    }
}
