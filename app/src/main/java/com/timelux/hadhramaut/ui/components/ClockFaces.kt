package com.timelux.hadhramaut.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.ClockStyle
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RenderClockFace(
    now: LocalDateTime,
    settings: TimeLuxSettings,
    overrideStyle: ClockStyle? = null,
    compact: Boolean = false
) {
    val style = overrideStyle ?: settings.clockStyle
    val accent = Color(settings.accentColorHex)
    val scale = if (compact) 0.55f else settings.digitScale
    val hourVal = if (settings.is24Hour) now.hour else (if (now.hour % 12 == 0) 12 else now.hour % 12)
    val hh = hourVal.toString().padStart(2, '0')
    val mm = now.minute.toString().padStart(2, '0')
    val ss = now.second.toString().padStart(2, '0')
    val amPm = if (settings.is24Hour) "" else if (now.hour < 12) (if (settings.isArabic) "ص" else "AM") else (if (settings.isArabic) "م" else "PM")

    val fontFamily = when (settings.fontChoice) {
        1 -> FontFamily.Serif
        2 -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }

    when (style) {
        ClockStyle.CLASSIC_ANALOG, ClockStyle.LUXURY_CLASSIC -> {
            val size = if (compact) 140.dp else 260.dp
            AnalogClockCanvas(now, accent, style == ClockStyle.LUXURY_CLASSIC, size)
        }
        ClockStyle.FLIP_CLOCK -> {
            Row(
                horizontalArrangement = Arrangement.spacedBy((8 * scale).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlipCard(hh, accent, scale)
                Text(":", fontSize = (40 * scale).sp, color = accent, fontWeight = FontWeight.Bold)
                FlipCard(mm, accent, scale)
                if (settings.showSeconds && !compact) {
                    FlipCard(ss, accent.copy(alpha = 0.85f), scale * 0.7f)
                }
            }
        }
        ClockStyle.GLASSMORPHISM -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.04f))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                    .padding(horizontal = (28 * scale).dp, vertical = (20 * scale).dp),
                contentAlignment = Alignment.Center
            ) {
                DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily)
            }
        }
        ClockStyle.FUTURISTIC -> {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(if (compact) 150.dp else 260.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(accent.copy(alpha = 0.25f), style = Stroke(4f))
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = (now.second / 60f) * 360f,
                        useCenter = false,
                        style = Stroke(10f, cap = StrokeCap.Round)
                    )
                }
                DigitalReadout(hh, mm, ss, amPm, false, accent, scale * 0.72f, settings.digitSpacing, FontFamily.Monospace)
            }
        }
        ClockStyle.LED_LCD, ClockStyle.MATRIX_DIGITAL -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF06130D))
                    .border(1.5.dp, Color(0xFF00FF88).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, Color(0xFF00FF88), scale, settings.digitSpacing, FontFamily.Monospace)
            }
        }
        ClockStyle.THREE_D -> {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "$hh:$mm",
                    fontSize = (64 * scale).sp,
                    fontWeight = FontWeight.Black,
                    color = accent.copy(alpha = 0.25f),
                    modifier = Modifier.offset(x = 4.dp, y = 5.dp)
                )
                DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily)
            }
        }
        else -> {
            DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily)
        }
    }

    if (!compact && (settings.showDate || settings.showDay)) {
        Spacer(Modifier.height(14.dp))
        val locale = if (settings.isArabic) Locale("ar") else Locale.US
        val dayStr = if (settings.showDay) now.format(DateTimeFormatter.ofPattern("EEEE", locale)) else ""
        val dateStr = if (settings.showDate) now.format(DateTimeFormatter.ofPattern(settings.dateFormatPattern, locale)) else ""
        val combined = listOf(dayStr, dateStr).filter { it.isNotBlank() }.joinToString(" • ")
        Text(
            text = combined,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun DigitalReadout(
    hh: String,
    mm: String,
    ss: String,
    amPm: String,
    showSeconds: Boolean,
    accent: Color,
    scale: Float,
    spacing: Float,
    fontFamily: FontFamily
) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(spacing.dp)) {
        Text(
            text = "$hh:$mm",
            fontSize = (64 * scale).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            letterSpacing = spacing.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (showSeconds) {
            Text(
                text = ":$ss",
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily,
                color = accent,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        if (amPm.isNotEmpty()) {
            Text(
                text = amPm,
                fontSize = (18 * scale).sp,
                fontWeight = FontWeight.SemiBold,
                color = accent,
                modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
            )
        }
    }
}

@Composable
private fun FlipCard(value: String, accent: Color, scale: Float) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1A1D26))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = (18 * scale).dp, vertical = (14 * scale).dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = (50 * scale).sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun AnalogClockCanvas(now: LocalDateTime, accent: Color, isLuxury: Boolean, size: androidx.compose.ui.unit.Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(radius, radius)

        drawCircle(color = Color(0xFF12141C), radius = radius)
        drawCircle(color = accent, radius = radius - 4f, style = Stroke(if (isLuxury) 6f else 3f))

        for (i in 0 until 60) {
            val angle = (i * 6.0 - 90.0) * PI / 180.0
            val isHour = i % 5 == 0
            val inner = radius * (if (isHour) 0.80f else 0.88f)
            val outer = radius * 0.93f
            drawLine(
                color = if (isHour) accent else Color.White.copy(alpha = 0.35f),
                start = Offset(center.x + (inner * cos(angle)).toFloat(), center.y + (inner * sin(angle)).toFloat()),
                end = Offset(center.x + (outer * cos(angle)).toFloat(), center.y + (outer * sin(angle)).toFloat()),
                strokeWidth = if (isHour) 4f else 1.5f,
                cap = StrokeCap.Round
            )
        }

        val hourAngle = (((now.hour % 12) + now.minute / 60f) * 30.0 - 90.0) * PI / 180.0
        val minAngle = ((now.minute + now.second / 60f) * 6.0 - 90.0) * PI / 180.0
        val secAngle = (now.second * 6.0 - 90.0) * PI / 180.0

        drawLine(
            color = Color.White,
            start = center,
            end = Offset(center.x + (radius * 0.50f * cos(hourAngle)).toFloat(), center.y + (radius * 0.50f * sin(hourAngle)).toFloat()),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFE2E8F0),
            start = center,
            end = Offset(center.x + (radius * 0.72f * cos(minAngle)).toFloat(), center.y + (radius * 0.72f * sin(minAngle)).toFloat()),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = center,
            end = Offset(center.x + (radius * 0.82f * cos(secAngle)).toFloat(), center.y + (radius * 0.82f * sin(secAngle)).toFloat()),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
        drawCircle(color = accent, radius = 8f, center = center)
    }
}
