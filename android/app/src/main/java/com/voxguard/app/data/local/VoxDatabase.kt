package com.voxguard.app.data.local
import androidx.room.Database
import androidx.room.RoomDatabase
@Database(entities = [VoicemailEntity::class], version = 3, exportSchema = false)
abstract class VoxDatabase : RoomDatabase() { abstract fun voicemailDao(): VoicemailDao }
