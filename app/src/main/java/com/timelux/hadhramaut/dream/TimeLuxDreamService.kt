package com.timelux.hadhramaut.dream

import android.service.dreams.DreamService
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import kotlinx.coroutines.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class TimeLuxDreamService : DreamService() {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        val brand = TextView(this).apply {
            text = "TIME LUX"
            textSize = 14f
            setTextColor(0xFFD4AF37.toInt())
            gravity = Gravity.CENTER
        }
        val clock = TextView(this).apply {
            textSize = 68f
            setTextColor(0xFFEAEAEA.toInt())
            gravity = Gravity.CENTER
        }
        val date = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFF94A3B8.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(brand)
        root.addView(clock)
        root.addView(date)
        setContentView(root)

        scope.launch {
            var step = 0
            while (isActive) {
                val now = LocalDateTime.now()
                clock.text = now.format(DateTimeFormatter.ofPattern("hh:mm a", Locale("ar")))
                date.text = now.format(DateTimeFormatter.ofPattern("EEEE • dd MMMM", Locale("ar")))
                if (step % 30 == 0) {
                    val shift = ((step / 30) % 5 - 2) * 8f
                    root.translationX = shift
                    root.translationY = -shift
                }
                step++
                delay(1000)
            }
        }
    }

    override fun onDetachedFromWindow() {
        scope.cancel()
        super.onDetachedFromWindow()
    }
}
