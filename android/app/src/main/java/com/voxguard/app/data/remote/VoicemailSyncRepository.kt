package com.voxguard.app.data.remote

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
    fun sync(items: List<VoicemailEntity>): VoicemailSyncSummary {
        var synced = 0
        var failed = 0
        var firstError: String? = null

        items.forEach { item ->
            try {
                // Stable across retries for this local Room record; the API uses it
                // as the remote primary key to avoid duplicate records.
                val remoteId = UUID.nameUUIDFromBytes(
                    "voxguard:${item.id}:${item.createdAtEpochMs}:${item.callerNumber}"
                        .toByteArray(Charsets.UTF_8)
                ).toString()

                api.createVoicemail(
                    id = remoteId,
                    callerNumber = item.callerNumber,
                    callerName = item.callerName,
                    durationSeconds = item.durationSec,
                    greetingType = item.greetingType
                )
                synced++
            } catch (error: Exception) {
                failed++
                if (firstError == null) {
                    firstError = error.message ?: "Unexpected synchronization error."
                }
            }
        }

        return VoicemailSyncSummary(synced, failed, firstError)
    }
}
