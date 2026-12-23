package com.voxguard.app.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface VoicemailDao {
 @Query("SELECT * FROM voicemails ORDER BY createdAtEpochMs DESC") fun observeAll(): Flow<List<VoicemailEntity>>
 @Query("SELECT COUNT(*) FROM voicemails WHERE isRead = 0") suspend fun unreadCount(): Int
 @Query("SELECT * FROM voicemails WHERE syncStatus != 'SYNCED' OR readSyncPending = 1") suspend fun getSyncCandidates(): List<VoicemailEntity>
 @Insert suspend fun insert(item: VoicemailEntity): Long
 @Query("UPDATE voicemails SET isRead = 1, readSyncPending = 1 WHERE id = :id") suspend fun markRead(id: Long)
 @Query("""UPDATE voicemails SET syncStatus = :status, syncError = :error, lastSyncedAtEpochMs = :syncedAtEpochMs, remoteId = COALESCE(:remoteId, remoteId) WHERE id = :id""")
 suspend fun updateSyncState(id: Long, status: String, error: String?, syncedAtEpochMs: Long?, remoteId: String? = null)
 @Query("UPDATE voicemails SET readSyncPending = 0 WHERE id = :id") suspend fun markReadSynced(id: Long)
 @Query("SELECT * FROM voicemails WHERE remoteId = :remoteId LIMIT 1") suspend fun findByRemoteId(remoteId: String): VoicemailEntity?
 @Query("""UPDATE voicemails SET callerNumber = :callerNumber, callerName = :callerName, durationSec = :durationSec, createdAtEpochMs = :createdAtEpochMs, isRead = :isRead, greetingType = :greetingType, syncStatus = 'SYNCED', syncError = NULL, lastSyncedAtEpochMs = :syncedAtEpochMs WHERE id = :localId AND readSyncPending = 0""")
 suspend fun updateFromRemote(localId: Long, callerNumber: String, callerName: String?, durationSec: Int, createdAtEpochMs: Long, isRead: Boolean, greetingType: String, syncedAtEpochMs: Long)
 @Delete suspend fun delete(item: VoicemailEntity)
}
