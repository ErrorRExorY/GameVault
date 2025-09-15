package de.exory.gamevault.util

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ReleaseReminderWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result {
        val gameName = inputData.getString("gameName") ?: return Result.failure()
        val releaseDate = inputData.getString("releaseDate") ?: ""
        val gameId = inputData.getInt("gameId", -1)

        NotificationHelper(applicationContext).showNotification(
            "Release Reminder",
            "$gameName erscheint am $releaseDate!",
            if (gameId != -1) gameId else null
        )
        return Result.success()
    }
}
