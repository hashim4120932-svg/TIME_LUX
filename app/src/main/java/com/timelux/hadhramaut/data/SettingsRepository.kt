package com.timelux.hadhramaut.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.timelux.hadhramaut.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "time_lux_prefs")

data class TimeLuxSettings(
    val isArabic: Boolean = true,
    val isDarkTheme: Boolean = true,
    val clockStyle: ClockStyle = ClockStyle.MODERN_DIGITAL,
    val backgroundTheme: BackgroundTheme = BackgroundTheme.HADHRAMAUT_DAWN,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val showDay: Boolean = true,
    val is24Hour: Boolean = false,
    val digitScale: Float = 1.0f,
    val digitSpacing: Float = 2f,
    val accentColorHex: Long = 0xFFD4AF37,
    val fontChoice: Int = 0,
    val dateFormatPattern: String = "dd MMMM yyyy",
    // Hourly Chime
    val hourlyChimeEnabled: Boolean = true,
    val chimeVoiceArabic: Boolean = true,
    val chimeVoiceGender: VoiceGender = VoiceGender.FEMALE,
    val chimeVolume: Float = 0.85f,
    val chimeTone: ChimeTone = ChimeTone.CRYSTAL_BELL,
    val speakFullTime: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 6,
    val enabledHoursMask: Set<Int> = (0..23).toSet(),
    // AOD & Desk
    val autoNightstandMode: Boolean = true,
    val aodBrightness: Float = 0.35f,
    val aodIsAnalog: Boolean = false
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val IS_ARABIC = booleanPreferencesKey("is_arabic")
        val IS_DARK = booleanPreferencesKey("is_dark")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val BG_THEME = stringPreferencesKey("bg_theme")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_DAY = booleanPreferencesKey("show_day")
        val IS_24H = booleanPreferencesKey("is_24h")
        val DIGIT_SCALE = floatPreferencesKey("digit_scale")
        val DIGIT_SPACING = floatPreferencesKey("digit_spacing")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val FONT_CHOICE = intPreferencesKey("font_choice")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val CHIME_ENABLED = booleanPreferencesKey("chime_enabled")
        val CHIME_ARABIC = booleanPreferencesKey("chime_arabic")
        val CHIME_GENDER = stringPreferencesKey("chime_gender")
        val CHIME_VOLUME = floatPreferencesKey("chime_volume")
        val CHIME_TONE = stringPreferencesKey("chime_tone")
        val SPEAK_FULL_TIME = booleanPreferencesKey("speak_full_time")
        val QUIET_ENABLED = booleanPreferencesKey("quiet_enabled")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
        val ENABLED_HOURS = stringSetPreferencesKey("enabled_hours")
        val AUTO_NIGHTSTAND = booleanPreferencesKey("auto_nightstand")
        val AOD_BRIGHTNESS = floatPreferencesKey("aod_brightness")
        val AOD_ANALOG = booleanPreferencesKey("aod_analog")
    }

    val settingsFlow: Flow<TimeLuxSettings> = context.dataStore.data.map { p ->
        TimeLuxSettings(
            isArabic = p[Keys.IS_ARABIC] ?: true,
            isDarkTheme = p[Keys.IS_DARK] ?: true,
            clockStyle = runCatching { ClockStyle.valueOf(p[Keys.CLOCK_STYLE] ?: "") }.getOrDefault(ClockStyle.MODERN_DIGITAL),
            backgroundTheme = runCatching { BackgroundTheme.valueOf(p[Keys.BG_THEME] ?: "") }.getOrDefault(BackgroundTheme.HADHRAMAUT_DAWN),
            showSeconds = p[Keys.SHOW_SECONDS] ?: true,
            showDate = p[Keys.SHOW_DATE] ?: true,
            showDay = p[Keys.SHOW_DAY] ?: true,
            is24Hour = p[Keys.IS_24H] ?: false,
            digitScale = p[Keys.DIGIT_SCALE] ?: 1.0f,
            digitSpacing = p[Keys.DIGIT_SPACING] ?: 2f,
            accentColorHex = p[Keys.ACCENT_COLOR] ?: 0xFFD4AF37,
            fontChoice = p[Keys.FONT_CHOICE] ?: 0,
            dateFormatPattern = p[Keys.DATE_FORMAT] ?: "dd MMMM yyyy",
            hourlyChimeEnabled = p[Keys.CHIME_ENABLED] ?: true,
            chimeVoiceArabic = p[Keys.CHIME_ARABIC] ?: true,
            chimeVoiceGender = runCatching { VoiceGender.valueOf(p[Keys.CHIME_GENDER] ?: "") }.getOrDefault(VoiceGender.FEMALE),
            chimeVolume = p[Keys.CHIME_VOLUME] ?: 0.85f,
            chimeTone = runCatching { ChimeTone.valueOf(p[Keys.CHIME_TONE] ?: "") }.getOrDefault(ChimeTone.CRYSTAL_BELL),
            speakFullTime = p[Keys.SPEAK_FULL_TIME] ?: true,
            quietHoursEnabled = p[Keys.QUIET_ENABLED] ?: true,
            quietStartHour = p[Keys.QUIET_START] ?: 23,
            quietEndHour = p[Keys.QUIET_END] ?: 6,
            enabledHoursMask = p[Keys.ENABLED_HOURS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: (0..23).toSet(),
            autoNightstandMode = p[Keys.AUTO_NIGHTSTAND] ?: true,
            aodBrightness = p[Keys.AOD_BRIGHTNESS] ?: 0.35f,
            aodIsAnalog = p[Keys.AOD_ANALOG] ?: false
        )
    }

    suspend fun update(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }

    suspend fun setArabic(v: Boolean) = update { it[Keys.IS_ARABIC] = v }
    suspend fun setDarkTheme(v: Boolean) = update { it[Keys.IS_DARK] = v }
    suspend fun setClockStyle(v: ClockStyle) = update { it[Keys.CLOCK_STYLE] = v.name }
    suspend fun setBackgroundTheme(v: BackgroundTheme) = update { it[Keys.BG_THEME] = v.name }
    suspend fun setShowSeconds(v: Boolean) = update { it[Keys.SHOW_SECONDS] = v }
    suspend fun setShowDate(v: Boolean) = update { it[Keys.SHOW_DATE] = v }
    suspend fun setShowDay(v: Boolean) = update { it[Keys.SHOW_DAY] = v }
    suspend fun set24Hour(v: Boolean) = update { it[Keys.IS_24H] = v }
    suspend fun setDigitScale(v: Float) = update { it[Keys.DIGIT_SCALE] = v }
    suspend fun setDigitSpacing(v: Float) = update { it[Keys.DIGIT_SPACING] = v }
    suspend fun setAccentColor(v: Long) = update { it[Keys.ACCENT_COLOR] = v }
    suspend fun setFontChoice(v: Int) = update { it[Keys.FONT_CHOICE] = v }
    suspend fun setHourlyChimeEnabled(v: Boolean) = update { it[Keys.CHIME_ENABLED] = v }
    suspend fun setChimeArabic(v: Boolean) = update { it[Keys.CHIME_ARABIC] = v }
    suspend fun setChimeGender(v: VoiceGender) = update { it[Keys.CHIME_GENDER] = v.name }
    suspend fun setChimeVolume(v: Float) = update { it[Keys.CHIME_VOLUME] = v }
    suspend fun setChimeTone(v: ChimeTone) = update { it[Keys.CHIME_TONE] = v.name }
    suspend fun setSpeakFullTime(v: Boolean) = update { it[Keys.SPEAK_FULL_TIME] = v }
    suspend fun setQuietEnabled(v: Boolean) = update { it[Keys.QUIET_ENABLED] = v }
    suspend fun setQuietRange(start: Int, end: Int) = update {
        it[Keys.QUIET_START] = start
        it[Keys.QUIET_END] = end
    }
    suspend fun toggleHour(hour: Int) = update { prefs ->
        val current = prefs[Keys.ENABLED_HOURS]?.mapNotNull { it.toIntOrNull() }?.toMutableSet() ?: (0..23).toMutableSet()
        if (!current.add(hour)) current.remove(hour)
        prefs[Keys.ENABLED_HOURS] = current.map { it.toString() }.toSet()
    }
    suspend fun setAutoNightstand(v: Boolean) = update { it[Keys.AUTO_NIGHTSTAND] = v }
    suspend fun setAodBrightness(v: Float) = update { it[Keys.AOD_BRIGHTNESS] = v }
    suspend fun setAodAnalog(v: Boolean) = update { it[Keys.AOD_ANALOG] = v }
}
