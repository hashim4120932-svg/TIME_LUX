package com.timelux.hadhramaut.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class VoiceQueryHelper(
    private val context: Context,
    private val onTimeAsked: () -> Unit,
    private val onStatus: (String) -> Unit
) {
    private var recognizer: SpeechRecognizer? = null

    fun startListening(isArabic: Boolean) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onStatus(if (isArabic) "التعرف الصوتي غير متوفر على هذا الجهاز" else "Speech recognition unavailable")
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onStatus(if (isArabic) "تحدث الآن: ما هي الساعة الآن؟" else "Listening: What time is it?")
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    onStatus(if (isArabic) "لم أتمكن من السماع، حاول مجدداً" else "Could not hear clearly, try again")
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val combined = matches.joinToString(" ").lowercase()
                    if (
                        combined.contains("ساعة") ||
                        combined.contains("ساعه") ||
                        combined.contains("الوقت") ||
                        combined.contains("كم") ||
                        combined.contains("time") ||
                        combined.contains("clock") ||
                        matches.isNotEmpty()
                    ) {
                        onStatus("")
                        onTimeAsked()
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isArabic) "ar-SA" else "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        recognizer?.startListening(intent)
    }

    fun destroy() {
        recognizer?.destroy()
        recognizer = null
    }
}
