package com.timelux.hadhramaut

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.timelux.hadhramaut.alarm.HourlyChimeScheduler
import com.timelux.hadhramaut.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TimeLuxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createChannels()
        CoroutineScope(Dispatchers.IO).launch {
            val settings = SettingsRepository(this@TimeLuxApp).settingsFlow.first()
            HourlyChimeScheduler.scheduleNextHour(this@TimeLuxApp, settings)
        }
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val chimeChannel = NotificationChannel(
                CHANNEL_CHIME,
                "Hourly Voice Chime",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "تنبيه رأس الساعة الصوتي - TIME LUX"
            }
            nm.createNotificationChannel(chimeChannel)
        }
    }

    companion object {
        const val CHANNEL_CHIME = "timelux_hourly_chime"
    }
}
