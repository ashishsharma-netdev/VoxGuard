package com.voxguard.app.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.voxguard.app.data.local.DatabaseProvider
import com.voxguard.app.data.remote.VoicemailSyncRepository

class VoicemailSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            val dao = DatabaseProvider.get(applicationContext).voicemailDao()
            val candidates = dao.getSyncCandidates()
            val summary = VoicemailSyncRepository().sync(candidates, dao)

            if (summary.failed > 0) {
                Result.retry()
            } else {
                Result.success()
            }
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
