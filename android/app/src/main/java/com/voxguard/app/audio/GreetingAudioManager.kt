package com.voxguard.app.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class GreetingAudioManager(
    context: Context,
    private val onReady: (Boolean) -> Unit = {}
) : TextToSpeech.OnInitListener, AutoCloseable {
    private val ready = AtomicBoolean(false)
    private val engine = TextToSpeech(context.applicationContext, this)

    override fun onInit(status: Int) {
        val ok = status == TextToSpeech.SUCCESS
        if (ok) engine.language = Locale.getDefault()
        ready.set(ok)
        onReady(ok)
    }

    fun speakPreview(text: String): Boolean {
        if (!ready.get() || text.isBlank()) return false
        return engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voxguard-preview") == TextToSpeech.SUCCESS
    }

    override fun close() {
        engine.stop()
        engine.shutdown()
    }
}
