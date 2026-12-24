package io.vikie1.github.mbica.background.worker

import android.app.WallpaperManager
import android.content.Context
import android.net.Uri
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.WorkerParameters
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import io.vikie1.github.mbica.MbicaApplication
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.background.WorkerProperties
import io.vikie1.github.mbica.util.StringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class WallpaperUpdateWorker(
    context: Context,
    parameters: WorkerParameters
): CoroutineWorker(context, parameters) {
    val application = applicationContext as MbicaApplication
    val picturesRepository = application.container.picturesRepository

    override suspend fun doWork(): Result {
        return setWallpaperFromPotd(application, picturesRepository.potd.first().sourceImg)
    }

    private suspend fun setWallpaperFromPotd(
        context: Context,
        imageUri: Uri,
        targetScreen: Int = WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
    ): Result = withContext(Dispatchers.IO) {
        val wallpaperManager = WallpaperManager.getInstance(context)

        if (!wallpaperManager.isSetWallpaperAllowed) {
            throw IllegalStateException("Wallpaper changes are restricted on this device.")
        }

        val request = ImageRequest.Builder(context)
            .data(imageUri)
            .allowHardware(false)
            .build()
        val result = context.imageLoader.execute(request)
        val bitmap = result.image?.toBitmap() ?: return@withContext Result.failure()
        wallpaperManager.setBitmap(bitmap, null, true, targetScreen)
        return@withContext Result.success()
    }

    companion object WallpaperUpdateWorkerProperties: WorkerProperties {
        override val name: Class<out CoroutineWorker> = WallpaperUpdateWorker::class.java
        override val tag: StringResource = StringResource(R.string.wallpaper_updater_worker)
        override val constraints: Constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    }
}