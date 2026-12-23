package com.voxguard.app.data.local

import android.content.Context
import java.io.File

/**
 * Keeps voicemail audio inside the app's private files directory.
 * Callers must still obtain user consent before creating or writing audio.
 */
class VoicemailAudioStorage(context: Context) {
    private val audioDirectory = File(context.applicationContext.filesDir, "voicemails")

    fun createAudioFile(): File {
        if (!audioDirectory.exists() && !audioDirectory.mkdirs()) {
            throw IllegalStateException("Unable to create voicemail storage directory.")
        }
        return File(audioDirectory, "voicemail_" + System.currentTimeMillis() + ".m4a")
    }

    fun isManagedAudioFile(path: String): Boolean {
        if (path.isBlank()) return false
        val candidate = File(path).canonicalFile
        val directory = audioDirectory.canonicalFile
        return candidate.parentFile == directory && candidate.isFile
    }

    fun deleteAudioFile(path: String): Boolean {
        if (!isManagedAudioFile(path)) return false
        return File(path).canonicalFile.delete()
    }
}
