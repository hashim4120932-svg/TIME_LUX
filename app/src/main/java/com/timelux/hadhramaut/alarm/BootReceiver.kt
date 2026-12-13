package com.timelux.hadhramaut.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.timelux.hadhramaut.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsRepository(context).settingsFlow.first()
                HourlyChimeScheduler.scheduleNextHour(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
