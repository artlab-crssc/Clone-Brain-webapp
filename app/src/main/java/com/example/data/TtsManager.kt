package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentSpokenText = MutableStateFlow<String?>(null)
    val currentSpokenText: StateFlow<String?> = _currentSpokenText.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                setupVoice()
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _currentSpokenText.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _currentSpokenText.value = null
                    }
                })
            } else {
                Log.w("TtsManager", "TTS initialization failed with code: $status")
            }
        }
    }

    private fun setupVoice() {
        val cantoneseHk = Locale.Builder().setLanguage("yue").setRegion("HK").build()
        val chineseHk = Locale.Builder().setLanguage("zh").setRegion("HK").build()
        val chineseTw = Locale.TRADITIONAL_CHINESE

        val result = tts?.setLanguage(cantoneseHk)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            val res2 = tts?.setLanguage(chineseHk)
            if (res2 == TextToSpeech.LANG_MISSING_DATA || res2 == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(chineseTw)
            }
        }
        tts?.setSpeechRate(0.95f) // Slightly relaxed pace for natural AAC clarity
        tts?.setPitch(1.0f)
    }

    fun speak(text: String) {
        if (!isInitialized || tts == null) return
        val tradText = com.example.util.ChineseConverter.toTraditional(text)
        _currentSpokenText.value = tradText
        _isSpeaking.value = true
        val params = android.os.Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, System.currentTimeMillis().toString())
        tts?.speak(tradText, TextToSpeech.QUEUE_FLUSH, params, System.currentTimeMillis().toString())
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _currentSpokenText.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
