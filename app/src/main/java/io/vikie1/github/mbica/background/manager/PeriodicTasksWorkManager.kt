package io.vikie1.github.mbica.background.manager

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import io.vikie1.github.mbica.background.WorkerProperties
import io.vikie1.github.mbica.background.worker.WallpaperUpdateWorker
import java.util.concurrent.TimeUnit

class PeriodicTasksWorkManager(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)

    private fun startWork(
        workRequest: PeriodicWorkRequest.Builder,
        workerProperties: WorkerProperties
    ) {
        workRequest.setConstraints(workerProperties.constraints)
        workManager.enqueueUniquePeriodicWork(
            context.getString(workerProperties.tag.value),
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest.build()
        )
    }

    private fun startWallpaperUpdateService() {
        startWork(
            PeriodicWorkRequestBuilder<WallpaperUpdateWorker>(1, TimeUnit.DAYS),
            WallpaperUpdateWorker.WallpaperUpdateWorkerProperties
        )
    }

    fun startTasks() {
        startWallpaperUpdateService()
    }
}