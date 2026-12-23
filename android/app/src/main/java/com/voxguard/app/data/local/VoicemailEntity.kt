package com.voxguard.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voicemails")
data class VoicemailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val callerNumber: String,
    val callerName: String? = null,
    val filePath: String,
    val durationSec: Int,
    val createdAtEpochMs: Long,
    val isRead: Boolean = false,
    val greetingType: String
)
