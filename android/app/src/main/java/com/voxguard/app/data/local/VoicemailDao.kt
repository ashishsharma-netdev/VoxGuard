package com.voxguard.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VoicemailDao {
    @Query("SELECT * FROM voicemails ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<VoicemailEntity>>

    @Query("SELECT COUNT(*) FROM voicemails WHERE isRead = 0")
    suspend fun unreadCount(): Int

    @Insert
    suspend fun insert(item: VoicemailEntity): Long

    @Query("UPDATE voicemails SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("""
        UPDATE voicemails
        SET syncStatus = :status,
            syncError = :error,
            lastSyncedAtEpochMs = :syncedAtEpochMs
        WHERE id = :id
    """)
    suspend fun updateSyncState(
        id: Long,
        status: String,
        error: String?,
        syncedAtEpochMs: Long?
    )

    @Delete
    suspend fun delete(item: VoicemailEntity)
}
