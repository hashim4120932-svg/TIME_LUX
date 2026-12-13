package com.timelux.hadhramaut.dream

import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimeLuxDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private var rootLayout: LinearLayout? = null
    private var clockView: TextView? = null
    private var dateView: TextView? = null
    private var step = 0

    private val ticker = object : Runnable {
        override fun run() {
            val now = Date()
            val timeFmt = SimpleDateFormat("hh:mm a", Locale("ar"))
            val dateFmt = SimpleDateFormat("EEEE • dd MMMM", Locale("ar"))
            clockView?.text = timeFmt.format(now)
            dateView?.text = dateFmt.format(now)

            if (step % 30 == 0) {
                val shift = ((step / 30) % 5 - 2) * 10f
                rootLayout?.translationX = shift
                rootLayout?.translationY = -shift
            }
            step++
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        val brand = TextView(this).apply {
            text = "TIME LUX"
            textSize = 14f
            setTextColor(0xFFD4AF37.toInt())
            gravity = Gravity.CENTER
        }
        val clock = TextView(this).apply {
            textSize = 64f
            setTextColor(0xFFFFFFFF.toInt())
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

        rootLayout = root
        clockView = clock
        dateView = date
        setContentView(root)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.post(ticker)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(ticker)
        super.onDreamingStopped()
    }
}
