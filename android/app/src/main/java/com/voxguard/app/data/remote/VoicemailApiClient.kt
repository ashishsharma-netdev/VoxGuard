package com.voxguard.app.data.remote

import com.voxguard.app.BuildConfig
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class VoicemailApiClient(
    private val baseUrl: String = BuildConfig.API_BASE_URL
) {
    fun createVoicemail(
        id: String,
        callerNumber: String,
        callerName: String?,
        durationSeconds: Int,
        greetingType: String
    ) {
        val payload = JSONObject().apply {
            put("id", id)
            put("callerNumber", callerNumber)
            put("callerName", callerName ?: JSONObject.NULL)
            put("audioObjectKey", JSONObject.NULL)
            put("durationSeconds", durationSeconds)
            put("greetingType", greetingType)
        }

        val connection = (URL(baseUrl.trimEnd('/') + "/api/voicemails")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            connection.outputStream.bufferedWriter(Charsets.UTF_8).use {
                it.write(payload.toString())
            }

            val status = connection.responseCode
            if (status != HttpURLConnection.HTTP_CREATED &&
                status != HttpURLConnection.HTTP_OK
            ) {
                throw IOException("Voicemail API returned HTTP $status.")
            }
        } finally {
            connection.disconnect()
        }
    }
}
