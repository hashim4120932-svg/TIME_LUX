package com.timelux.hadhramaut.alarm

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.timelux.hadhramaut.R
import com.timelux.hadhramaut.TimeLuxApp
import com.timelux.hadhramaut.audio.HourlyChimeEngine
import com.timelux.hadhramaut.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalTime

class HourlyChimeService : Service() {
    private var engine: HourlyChimeEngine? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification: Notification = NotificationCompat.Builder(this, TimeLuxApp.CHANNEL_CHIME)
            .setSmallIcon(R.drawable.ic_timelux_logo)
            .setContentTitle("TIME LUX")
            .setContentText("التنبيه الصوتي لرأس الساعة")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        startForeground(1001, notification)

        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TimeLux::HourlyChimeWakeLock").apply {
            acquire(15_000L)
        }

        engine = HourlyChimeEngine(this)
        CoroutineScope(Dispatchers.Main).launch {
            val settings = SettingsRepository(applicationContext).settingsFlow.first()
            engine?.speakTime(LocalTime.now(), settings, isTest = false) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        engine?.shutdown()
        if (wakeLock?.isHeld == true) wakeLock?.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
