package com.timelux.hadhramaut.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.timelux.hadhramaut.data.TimeLuxSettings
import java.time.ZonedDateTime

object HourlyChimeScheduler {
    private const val REQ_CODE = 77759

    fun scheduleNextHour(context: Context, settings: TimeLuxSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, HourlyChimeReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            REQ_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pending)
        if (!settings.hourlyChimeEnabled) return

        val now = ZonedDateTime.now()
        val nextHour = now.withMinute(0).withSecond(0).withNano(0).plusHours(1)
        val triggerMs = nextHour.toInstant().toEpochMilli()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
        }
    }

    fun isHourAllowed(hour: Int, settings: TimeLuxSettings): Boolean {
        if (!settings.hourlyChimeEnabled) return false
        if (hour !in settings.enabledHoursMask) return false
        if (settings.quietHoursEnabled) {
            val s = settings.quietStartHour
            val e = settings.quietEndHour
            val inQuiet = if (s <= e) hour in s until e else (hour >= s || hour < e)
            if (inQuiet) return false
        }
        return true
    }
}
