package com.timelux.hadhramaut.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.timelux.hadhramaut.data.TimeLuxSettings
import com.timelux.hadhramaut.model.ChimeTone
import com.timelux.hadhramaut.model.VoiceGender
import kotlinx.coroutines.*
import java.time.LocalTime
import java.util.Locale

class HourlyChimeEngine(private val context: Context) {
    private var tts: TextToSpeech? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun speakTime(
        time: LocalTime,
        settings: TimeLuxSettings,
        isTest: Boolean = false,
        onDone: (() -> Unit)? = null
    ) {
        val text = buildNaturalAnnouncement(time, settings.chimeVoiceArabic, settings.speakFullTime, isTest)
        val locale = if (settings.chimeVoiceArabic) Locale("ar") else Locale.US

        if (settings.chimeTone != ChimeTone.NONE) {
            playChimeTone(settings.chimeTone, settings.chimeVolume)
        }

        val focusReq = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .build()
        audioManager.requestAudioFocus(focusReq)

        tts?.stop()
        tts?.shutdown()
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = locale
                selectPreferredVoice(locale, settings.chimeVoiceGender)
                tts?.setSpeechRate(if (settings.chimeVoiceGender == VoiceGender.MALE) 0.92f else 0.96f)
                tts?.setPitch(if (settings.chimeVoiceGender == VoiceGender.FEMALE) 1.08f else 0.72f)

                val params = Bundle().apply {
                    putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.chimeVolume.coerceIn(0f, 1f))
                }

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        audioManager.abandonAudioFocusRequest(focusReq)
                        onDone?.invoke()
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        audioManager.abandonAudioFocusRequest(focusReq)
                        onDone?.invoke()
                    }
                })

                val delayMs = if (settings.chimeTone != ChimeTone.NONE) 600L else 50L
                CoroutineScope(Dispatchers.Main).launch {
                    delay(delayMs)
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "timelux_chime_${System.currentTimeMillis()}")
                }
            } else {
                audioManager.abandonAudioFocusRequest(focusReq)
                onDone?.invoke()
            }
        }
    }

    private fun selectPreferredVoice(locale: Locale, gender: VoiceGender) {
        val voices = tts?.voices ?: return
        val langMatch = voices.filter {
            it.locale.language == locale.language && !it.isNetworkConnectionRequired
        }.ifEmpty {
            voices.filter { it.locale.language == locale.language }
        }.sortedBy { it.name }

        if (langMatch.isEmpty()) return

        val chosen: Voice = when (gender) {
            VoiceGender.FEMALE -> langMatch.firstOrNull {
                it.name.contains("female", true) ||
                    it.name.contains("-f-", true) ||
                    it.name.contains("sfg", true) ||
                    it.name.contains("arc", true) ||
                    it.name.contains("arz", true)
            } ?: langMatch.first()

            VoiceGender.MALE -> langMatch.firstOrNull {
                it.name.contains("male", true) ||
                    it.name.contains("-m-", true) ||
                    it.name.contains("smg", true) ||
                    it.name.contains("ard", true) ||
                    it.name.contains("are", true) ||
                    it.name.contains("arm", true)
            } ?: langMatch.last()
        }
        tts?.voice = chosen
    }

    private fun playChimeTone(tone: ChimeTone, volume: Float) {
        val volInt = (volume * 100).toInt().coerceIn(10, 100)
        val tg = ToneGenerator(AudioManager.STREAM_ALARM, volInt)
        when (tone) {
            ChimeTone.CRYSTAL_BELL -> tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
            ChimeTone.ROYAL_CHIME -> tg.startTone(ToneGenerator.TONE_SUP_PIP, 380)
            ChimeTone.ZEN_PULSE -> tg.startTone(ToneGenerator.TONE_PROP_ACK, 260)
            ChimeTone.NONE -> {}
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        fun buildNaturalAnnouncement(
            time: LocalTime,
            isArabic: Boolean,
            fullTime: Boolean,
            isTest: Boolean
        ): String {
            val h24 = time.hour
            val m = time.minute
            if (!isArabic) {
                val h12 = when {
                    h24 == 0 -> 12
                    h24 > 12 -> h24 - 12
                    else -> h24
                }
                val period = if (h24 < 12) "AM" else "PM"
                return if (!fullTime || (m == 0 && !isTest)) {
                    "It is $h12 o'clock $period."
                } else {
                    "The time is $h12:${m.toString().padStart(2, '0')} $period."
                }
            }

            val hourWord = when (val h12 = if (h24 % 12 == 0) 12 else h24 % 12) {
                1 -> "الواحدة"
                2 -> "الثانية"
                3 -> "الثالثة"
                4 -> "الرابعة"
                5 -> "الخامسة"
                6 -> "السادسة"
                7 -> "السابعة"
                8 -> "الثامنة"
                9 -> "التاسعة"
                10 -> "العاشرة"
                11 -> "الحادية عشرة"
                12 -> "الثانية عشرة"
                else -> h12.toString()
            }

            val periodAr = when (h24) {
                in 4..11 -> "صباحاً"
                12 -> "ظهراً"
                in 13..16 -> "عصراً"
                in 17..23 -> "مساءً"
                else -> "فجراً"
            }

            return if (!fullTime || m == 0) {
                "الساعة $hourWord $periodAr"
            } else {
                "الساعة الآن $hourWord و $m دقيقة $periodAr"
            }
        }
    }
}
