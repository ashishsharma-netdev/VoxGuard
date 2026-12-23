package com.voxguard.app.data.local
import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
object DatabaseProvider {
 private val MIGRATION_1_2 = object : Migration(1, 2) {
  override fun migrate(database: SupportSQLiteDatabase) {
   database.execSQL("ALTER TABLE voicemails ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDING'")
   database.execSQL("ALTER TABLE voicemails ADD COLUMN syncError TEXT")
   database.execSQL("ALTER TABLE voicemails ADD COLUMN lastSyncedAtEpochMs INTEGER")
  }
 }
 private val MIGRATION_2_3 = object : Migration(2, 3) {
  override fun migrate(database: SupportSQLiteDatabase) {
   database.execSQL("ALTER TABLE voicemails ADD COLUMN remoteId TEXT")
   database.execSQL("ALTER TABLE voicemails ADD COLUMN readSyncPending INTEGER NOT NULL DEFAULT 0")
  }
 }
 @Volatile private var instance: VoxDatabase? = null
 fun get(context: Context): VoxDatabase = instance ?: synchronized(this) {
  instance ?: Room.databaseBuilder(context.applicationContext, VoxDatabase::class.java, "voxguard.db")
   .addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
 }
}
