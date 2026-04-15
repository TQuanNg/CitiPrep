package com.wesleyng.citizenapp.domain.repository

interface TextToSpeechEngine {
    fun speak(text: String, onComplete: (() -> Unit)? = null)
    fun stop()
    fun release()
    fun isSpeaking(): Boolean
    fun setSpeechRate(rate: Float)
}