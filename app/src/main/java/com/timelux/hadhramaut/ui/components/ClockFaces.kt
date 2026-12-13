package com.timelux.hadhramaut.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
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
    val scale = if (compact) settings.digitScale * 0.56f else settings.digitScale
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

    // Force LTR for clock digits so HH:MM:SS never reverses in Arabic RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        when (style) {
            ClockStyle.CLASSIC_ANALOG, ClockStyle.LUXURY_CLASSIC -> {
                val size = (if (compact) 150 else 255).dp * settings.digitScale.coerceIn(0.75f, 1.25f)
                AnalogClockCanvas(now, accent, style == ClockStyle.LUXURY_CLASSIC, size, settings.isDarkTheme)
            }
            ClockStyle.WALL_DIGITAL -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (settings.isDarkTheme) Color(0xFF10131C) else Color(0xFFFFFDF7))
                        .border(2.dp, accent, RoundedCornerShape(26.dp))
                        .padding(horizontal = (24 * scale).dp, vertical = (18 * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$hh:$mm",
                            fontSize = (74 * scale).sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (settings.digitSpacing + 2f).sp,
                            color = accent
                        )
                        if (settings.showSeconds && !compact || amPm.isNotEmpty()) {
                            Text(
                                text = listOfNotNull(
                                    if (settings.showSeconds && !compact) ss else null,
                                    amPm.ifEmpty { null }
                                ).joinToString("  "),
                                fontSize = (20 * scale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
            ClockStyle.FLIP_CLOCK -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((8 * scale).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlipCard(hh, accent, scale)
                    Text(":", fontSize = (38 * scale).sp, color = accent, fontWeight = FontWeight.Bold)
                    FlipCard(mm, accent, scale)
                    if (settings.showSeconds && !compact) {
                        FlipCard(ss, accent.copy(alpha = 0.9f), scale * 0.7f)
                    }
                }
            }
            ClockStyle.GLASSMORPHISM -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                if (settings.isDarkTheme)
                                    listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.05f))
                                else
                                    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.55f))
                            )
                        )
                        .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                        .padding(horizontal = (28 * scale).dp, vertical = (20 * scale).dp),
                    contentAlignment = Alignment.Center
                ) {
                    DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily, FontWeight.Bold)
                }
            }
            ClockStyle.FUTURISTIC -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size((if (compact) 155 else 255).dp * settings.digitScale.coerceIn(0.8f, 1.2f))) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(accent.copy(alpha = 0.25f), style = Stroke(4f))
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = (now.second / 60f) * 360f,
                            useCenter = false,
                            style = Stroke(11f, cap = StrokeCap.Round)
                        )
                    }
                    DigitalReadout(hh, mm, ss, amPm, false, accent, scale * 0.68f, settings.digitSpacing, FontFamily.Monospace, FontWeight.Bold)
                }
            }
            ClockStyle.LED_LCD -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF140709))
                        .border(1.5.dp, Color(0xFFFF5252).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 22.dp, vertical = 14.dp)
                ) {
                    DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, Color(0xFFFF5252), scale, settings.digitSpacing, FontFamily.Monospace, FontWeight.ExtraBold, overrideTextColor = Color(0xFFFF5252))
                }
            }
            ClockStyle.MATRIX_DIGITAL -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF06130D))
                        .border(1.5.dp, Color(0xFF00FF88).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 22.dp, vertical = 14.dp)
                ) {
                    DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, Color(0xFF00FF88), scale, settings.digitSpacing, FontFamily.Monospace, FontWeight.ExtraBold, overrideTextColor = Color(0xFF00FF88))
                }
            }
            ClockStyle.THREE_D -> {
                Box(contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.offset(x = 4.dp, y = 5.dp)) {
                        DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent.copy(alpha = 0.35f), scale, settings.digitSpacing, fontFamily, FontWeight.Black, overrideTextColor = accent.copy(alpha = 0.32f))
                    }
                    DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily, FontWeight.Black)
                }
            }
            ClockStyle.ANIMATED_AMBIENT -> {
                val glow by rememberInfiniteTransition(label = "ambient").animateFloat(
                    initialValue = 0.25f, targetValue = 0.75f,
                    animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "glow"
                )
                Box(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(48.dp), ambientColor = accent, spotColor = accent)
                        .clip(RoundedCornerShape(48.dp))
                        .border(2.dp, accent.copy(alpha = glow), RoundedCornerShape(48.dp))
                        .padding(horizontal = 28.dp, vertical = 20.dp)
                ) {
                    DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily, FontWeight.Bold)
                }
            }
            ClockStyle.MINIMAL -> {
                DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing + 2f, fontFamily, FontWeight.ExtraLight)
            }
            ClockStyle.DESK_PRO -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TIME LUX • DESK PRO", fontSize = 11.sp, letterSpacing = 3.sp, color = accent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily, FontWeight.Bold)
                }
            }
            else -> {
                DigitalReadout(hh, mm, ss, amPm, settings.showSeconds && !compact, accent, scale, settings.digitSpacing, fontFamily, FontWeight.Bold)
            }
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
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.82f)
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
    fontFamily: FontFamily,
    weight: FontWeight,
    overrideTextColor: Color? = null
) {
    val textColor = overrideTextColor ?: MaterialTheme.colorScheme.onBackground
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "$hh:$mm",
            fontSize = (62 * scale).sp,
            fontWeight = weight,
            fontFamily = fontFamily,
            letterSpacing = spacing.sp,
            color = textColor
        )
        if (showSeconds) {
            Text(
                text = ":$ss",
                fontSize = (26 * scale).sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                color = accent,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        if (amPm.isNotEmpty()) {
            Text(
                text = amPm,
                fontSize = (18 * scale).sp,
                fontWeight = FontWeight.Bold,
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
            .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = (16 * scale).dp, vertical = (12 * scale).dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = (48 * scale).sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun AnalogClockCanvas(
    now: LocalDateTime,
    accent: Color,
    isLuxury: Boolean,
    size: androidx.compose.ui.unit.Dp,
    isDark: Boolean
) {
    Canvas(modifier = Modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(radius, radius)

        drawCircle(color = if (isDark) Color(0xFF12141C) else Color(0xFFFFFCF5), radius = radius)
        drawCircle(color = accent, radius = radius - 4f, style = Stroke(if (isLuxury) 7f else 3f))

        for (i in 0 until 60) {
            val angle = (i * 6.0 - 90.0) * PI / 180.0
            val isHour = i % 5 == 0
            val inner = radius * (if (isHour) 0.80f else 0.88f)
            val outer = radius * 0.93f
            drawLine(
                color = if (isHour) accent else (if (isDark) Color.White else Color.Black).copy(alpha = 0.35f),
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
            color = if (isDark) Color.White else Color(0xFF1A1C24),
            start = center,
            end = Offset(center.x + (radius * 0.50f * cos(hourAngle)).toFloat(), center.y + (radius * 0.50f * sin(hourAngle)).toFloat()),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF475569),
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
