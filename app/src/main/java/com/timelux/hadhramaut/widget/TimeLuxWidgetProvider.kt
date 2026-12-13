package com.timelux.hadhramaut.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.timelux.hadhramaut.MainActivity
import com.timelux.hadhramaut.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class TimeLuxWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val now = LocalDateTime.now()
        val timeText = now.format(DateTimeFormatter.ofPattern("hh:mm a", Locale("ar")))
        val dateText = now.format(DateTimeFormatter.ofPattern("EEEE • dd MMMM", Locale("ar")))

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_time_lux)
            views.setTextViewText(R.id.widget_time, timeText)
            views.setTextViewText(R.id.widget_date, dateText)

            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
