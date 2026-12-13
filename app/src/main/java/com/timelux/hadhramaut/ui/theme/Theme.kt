package com.timelux.hadhramaut.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF0A0B0F)
val ObsidianSurface = Color(0xFF14161F)
val ChampagneBg = Color(0xFFF7F4EC)
val ChampagneSurface = Color(0xFFFFFFFF)
val GoldAccent = Color(0xFFD4AF37)

@Composable
fun TimeLuxTheme(
    darkTheme: Boolean = true,
    accentColor: Color = GoldAccent,
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            background = ObsidianBg,
            surface = ObsidianSurface,
            onPrimary = Color.Black,
            onBackground = Color(0xFFF5F5F7),
            onSurface = Color(0xFFF5F5F7)
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            background = ChampagneBg,
            surface = ChampagneSurface,
            onPrimary = Color.White,
            onBackground = Color(0xFF16181D),
            onSurface = Color(0xFF16181D)
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
