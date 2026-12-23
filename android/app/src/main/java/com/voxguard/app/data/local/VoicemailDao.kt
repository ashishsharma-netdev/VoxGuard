package com.voxguard.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoicemailDao {
    @Query("SELECT * FROM voicemails ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<VoicemailEntity>>

    @Query("SELECT COUNT(*) FROM voicemails WHERE isRead = 0")
    suspend fun unreadCount(): Int

    @Insert suspend fun insert(item: VoicemailEntity): Long
    @Query("UPDATE voicemails SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)
    @Delete suspend fun delete(item: VoicemailEntity)
}
