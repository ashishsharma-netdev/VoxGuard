package com.voxguard.app.data.remote

import com.voxguard.app.data.local.VoicemailDao
import com.voxguard.app.data.local.VoicemailEntity
import java.util.UUID

data class VoicemailSyncSummary(
    val synced: Int,
    val failed: Int,
    val firstError: String? = null
)

class VoicemailSyncRepository(
    private val api: VoicemailApiClient = VoicemailApiClient()
) {
    suspend fun sync(
        items: List<VoicemailEntity>,
        dao: VoicemailDao
    ): VoicemailSyncSummary {
        var synced = 0
        var failed = 0
        var firstError: String? = null

        items.forEach { item ->
            val remoteId = UUID.nameUUIDFromBytes(
                "voxguard:${item.id}:${item.createdAtEpochMs}:${item.callerNumber}"
                    .toByteArray(Charsets.UTF_8)
            ).toString()

            dao.updateSyncState(item.id, "SYNCING", null, null)
            try {
                api.createVoicemail(
                    id = remoteId,
                    callerNumber = item.callerNumber,
                    callerName = item.callerName,
                    durationSeconds = item.durationSec,
                    greetingType = item.greetingType
                )
                dao.updateSyncState(
                    id = item.id,
                    status = "SYNCED",
                    error = null,
                    syncedAtEpochMs = System.currentTimeMillis()
                )
                synced++
            } catch (error: Exception) {
                val message = error.message ?: "Unexpected synchronization error."
                dao.updateSyncState(item.id, "FAILED", message, null)
                failed++
                if (firstError == null) firstError = message
            }
        }

        return VoicemailSyncSummary(synced, failed, firstError)
    }
}
