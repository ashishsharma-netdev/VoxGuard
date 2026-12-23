package com.voxguard.app.data.remote
import com.voxguard.app.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

data class RemoteVoicemail(val id: String, val callerNumber: String, val callerName: String?, val durationSeconds: Int, val createdAtEpochMs: Long, val isRead: Boolean, val greetingType: String)

class VoicemailApiClient(private val baseUrl: String = BuildConfig.API_BASE_URL) {
 fun createVoicemail(id: String, callerNumber: String, callerName: String?, durationSeconds: Int, greetingType: String) {
  val payload = JSONObject().apply {
   put("id", id); put("callerNumber", callerNumber); put("callerName", callerName ?: JSONObject.NULL)
   put("audioObjectKey", JSONObject.NULL); put("durationSeconds", durationSeconds); put("greetingType", greetingType)
  }
  request("/api/voicemails", "POST", payload).disconnect()
 }
 fun getVoicemails(): List<RemoteVoicemail> {
  val c = openConnection("/api/voicemails", "GET")
  try {
   if (c.responseCode != HttpURLConnection.HTTP_OK) throw IOException("Voicemail API returned HTTP ${c.responseCode}.")
   val array = JSONArray(c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
   return List(array.length()) { i ->
    val x = array.getJSONObject(i)
    RemoteVoicemail(x.getString("id"), x.getString("callerNumber"), x.optString("callerName").takeUnless { it.isBlank() || it == "null" }, x.optInt("durationSeconds"), Instant.parse(x.getString("createdAt")).toEpochMilli(), x.optBoolean("isRead"), x.optString("greetingType", "TTS"))
   }
  } finally { c.disconnect() }
 }
 fun updateRead(id: String, isRead: Boolean) { request("/api/voicemails/$id/read", "PATCH", JSONObject().put("isRead", isRead)).disconnect() }
 private fun request(path: String, method: String, payload: JSONObject): HttpURLConnection {
  val c = openConnection(path, method).apply { doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8") }
  try {
   c.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(payload.toString()) }
   if (c.responseCode !in 200..299) throw IOException("Voicemail API returned HTTP ${c.responseCode}.")
   return c
  } catch (e: Exception) { c.disconnect(); throw e }
 }
 private fun openConnection(path: String, method: String) = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
  requestMethod = method; connectTimeout = 10_000; readTimeout = 15_000; setRequestProperty("Accept", "application/json")
 }
}
