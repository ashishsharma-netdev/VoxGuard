package com.voxguard.app.data.remote
import com.voxguard.app.data.local.VoicemailDao
import com.voxguard.app.data.local.VoicemailEntity
import java.util.UUID

data class VoicemailSyncSummary(val synced: Int, val failed: Int, val downloaded: Int, val firstError: String? = null)
class VoicemailSyncRepository(private val api: VoicemailApiClient = VoicemailApiClient()) {
 suspend fun sync(items: List<VoicemailEntity>, dao: VoicemailDao): VoicemailSyncSummary {
  var synced = 0; var failed = 0; var downloaded = 0; var firstError: String? = null
  items.forEach { item ->
   try {
    var remoteId = item.remoteId
    // Retry POST with the same ID after failures; the API treats this as idempotent.
    if (remoteId == null || item.syncStatus != "SYNCED") {
     if (remoteId == null) {
      remoteId = UUID.nameUUIDFromBytes("voxguard:${item.id}:${item.createdAtEpochMs}:${item.callerNumber}".toByteArray(Charsets.UTF_8)).toString()
     }
     dao.updateSyncState(item.id, "SYNCING", null, null, remoteId)
     api.createVoicemail(remoteId, item.callerNumber, item.callerName, item.durationSec, item.greetingType)
     dao.updateSyncState(item.id, "SYNCED", null, System.currentTimeMillis(), remoteId)
     synced++
    }
    if (remoteId != null && item.readSyncPending) {
     api.updateRead(remoteId, item.isRead)
     dao.markReadSynced(item.id)
    }
   } catch (e: Exception) {
    val message = e.message ?: "Unexpected synchronization error."
    dao.updateSyncState(item.id, "FAILED", message, null, item.remoteId)
    failed++; if (firstError == null) firstError = message
   }
  }
  try {
   api.getVoicemails().forEach { remote ->
    val existing = dao.findByRemoteId(remote.id)
    if (existing == null) {
     dao.insert(VoicemailEntity(callerNumber = remote.callerNumber, callerName = remote.callerName, filePath = "", durationSec = remote.durationSeconds, createdAtEpochMs = remote.createdAtEpochMs, isRead = remote.isRead, greetingType = remote.greetingType, syncStatus = "SYNCED", lastSyncedAtEpochMs = System.currentTimeMillis(), remoteId = remote.id))
     downloaded++
    } else {
     dao.updateFromRemote(existing.id, remote.callerNumber, remote.callerName, remote.durationSeconds, remote.createdAtEpochMs, remote.isRead, remote.greetingType, System.currentTimeMillis())
    }
   }
  } catch (e: Exception) { if (firstError == null) firstError = e.message ?: "Unable to retrieve cloud metadata."; failed++ }
  return VoicemailSyncSummary(synced, failed, downloaded, firstError)
 }
}
