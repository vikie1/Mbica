package io.vikie1.github.mbica.util

import android.net.Uri
import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.LocalDateTime
import java.time.ZoneId

fun uploadImageToCloudinary(preset: String, filePath: Uri): Flow<LoadingStatus> {
    return callbackFlow {
        MediaManager.get()
            .upload(filePath)
            .unsigned(preset)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {
                    trySend(LoadingStatus.Started)
                }

                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                    trySend(LoadingStatus.Progress(bytes, totalBytes))
                }

                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    trySend(LoadingStatus.Success(resultData))
                    close()
                }

                override fun onError(requestId: String?, error: ErrorInfo?) {
                    trySend(
                        LoadingStatus.Error(
                            LoadingError(
                                "${error?.code}: ${error?.description}",
                                Throwable(message = "${error?.code}: ${error?.description}")
                            )
                        )
                    )
                    close()
                }

                override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                    trySend(
                        LoadingStatus.Error(
                            LoadingError(
                                "${error?.code}: ${error?.description}",
                                Throwable(message = "${error?.code}: ${error?.description}")
                            )
                        )
                    )
                }
            })
            .dispatch()

        awaitClose {  }
    }
}