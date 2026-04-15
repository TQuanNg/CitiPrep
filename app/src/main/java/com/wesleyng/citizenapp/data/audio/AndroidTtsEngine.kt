package com.wesleyng.citizenapp.data.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.wesleyng.citizenapp.domain.repository.TextToSpeechEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidTtsEngine @Inject constructor(
    @ApplicationContext context: Context
) : TextToSpeechEngine {

    private var tts: TextToSpeech
    private var currentCallback: (() -> Unit)? = null
    private var isCurrentlySpeaking = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale.US

                // Set up utterance listener for completion callbacks
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isCurrentlySpeaking = true
                    }

                    override fun onDone(utteranceId: String?) {
                        isCurrentlySpeaking = false
                        currentCallback?.invoke()
                        currentCallback = null
                    }

                    override fun onError(utteranceId: String?) {
                        isCurrentlySpeaking = false
                        currentCallback?.invoke()
                        currentCallback = null
                    }
                })
            }
        }
    }

    override fun speak(text: String, onComplete: (() -> Unit)?) {
        currentCallback = onComplete
        val utteranceId = UUID.randomUUID().toString()

        // Clean text by removing content in parentheses (e.g., "seven(7)" becomes "seven")
        val cleanedText = text.replace(Regex("\\([^)]*\\)"), "").trim()

        tts.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    override fun setSpeechRate(rate: Float) {
        tts.setSpeechRate(rate)
    }

    override fun stop() {
        tts.stop()
        isCurrentlySpeaking = false
        currentCallback = null
    }

    override fun isSpeaking(): Boolean {
        return isCurrentlySpeaking
    }

    // Release resources when done
    override fun release() {
        tts.shutdown()
    }
}
