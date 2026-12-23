package com.voxguard.app.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile private var instance: VoxDatabase? = null

    fun get(context: Context): VoxDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext, VoxDatabase::class.java, "voxguard.db"
        ).build().also { instance = it }
    }
}
