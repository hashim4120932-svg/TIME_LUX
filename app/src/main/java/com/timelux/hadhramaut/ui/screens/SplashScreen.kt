package com.timelux.hadhramaut.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timelux.hadhramaut.R

@Composable
fun SplashScreen(isArabic: Boolean) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "scale"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A0B0F), Color(0xFF191528), Color(0xFF0A0B0F)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.ic_timelux_logo),
                contentDescription = "TIME LUX",
                modifier = Modifier.size(116.dp).scale(pulse)
            )
            Spacer(Modifier.height(18.dp))
            Text("TIME LUX", fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = 6.sp, color = Color(0xFFD4AF37))
            Text(
                if (isArabic) "ساعة فجر حضرموت" else "Hadhramaut Dawn Clock",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFE2D3A3)
            )
            Spacer(Modifier.height(44.dp))
            Text(
                if (isArabic) "تصميم وإعداد: أبو مالك هاشم بلقصير الحضرمي" else "Designed by Abu Malik Hashim Balqasir Al-Hadhrami",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}
