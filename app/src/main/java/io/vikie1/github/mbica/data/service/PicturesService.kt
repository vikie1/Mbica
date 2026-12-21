package io.vikie1.github.mbica.data.service

import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import io.vikie1.github.mbica.BuildConfig
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.data.external.MyPicturesDao
import io.vikie1.github.mbica.data.repository.PicturesRepository
import io.vikie1.github.mbica.util.LoadingStatus
import io.vikie1.github.mbica.util.StringResource
import io.vikie1.github.mbica.util.toJSONObjectList
import io.vikie1.github.mbica.util.uploadImageToCloudinary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.logging.Logger

class PicturesService(private val picturesDao: MyPicturesDao): PicturesRepository {
    override val potd: Flow<Uri> = flow {
        val imageList = JSONArray(picturesDao.fetchList())
        val imageJSONObjectList = imageList.toJSONObjectList()
        emit(imageJSONObjectList.random().getString("secure_url").toUri())
    }

    override suspend fun savePicture(imagePath: Uri): Flow<LoadingStatus> {
        return callbackFlow {
            withContext(Dispatchers.IO) {
                uploadImageToCloudinary(
                    BuildConfig.CLOUDINARY_UPLOAD_PRESET,
                    imagePath
                ).collectLatest { imageUploadStatus ->
                    when(imageUploadStatus) {
                        is LoadingStatus.Default, is LoadingStatus.Progress, is LoadingStatus.Started, is LoadingStatus.Error, is LoadingStatus.PostLoadingProcessing, is LoadingStatus.PreLoadingProcessing -> {
                            trySend(imageUploadStatus)
                        }
                        is LoadingStatus.Success -> {
                            trySend(LoadingStatus.PostLoadingProcessing(StringResource(R.string.image_upload_success_writing_link_to_repository)))
                            val result = imageUploadStatus.result as? Map<*, *> ?: return@collectLatest
                            val imageData: Map<String, String> = mapOf(
                                "secure_url" to result["secure_url"].toString(),
                                "asset_id" to result["asset_id"].toString(),
                                "created_at" to result["created_at"].toString(),
                                "unsecure_url" to result["url"].toString()
                            )
                            val imageDataJson = JSONObject(imageData)
                            val imageList = JSONArray(picturesDao.fetchList())
                            imageList.put(imageDataJson)
                            picturesDao.updateList(imageList.toString())
                            trySend(LoadingStatus.Success(StringResource(R.string.added_image_link_to_repository)))
                        }
                    }
                }
            }

            awaitClose { }
        }
    }

    override suspend fun savePictures(imagePathList: List<Uri>): Flow<Pair<LoadingStatus, LoadingStatus>> {
        return callbackFlow {
            var uploadStatus = Pair<LoadingStatus, LoadingStatus>(first = LoadingStatus.Started, second = LoadingStatus.Default)
            trySend(uploadStatus)
            Log.i("Pictures service", uploadStatus.toString())

            withContext(Dispatchers.IO) {
                val imageJsonDataList: ArrayList<JSONObject> = ArrayList()
                var count = 0

                imagePathList.forEach { imagePath ->
                    uploadStatus = uploadStatus.copy(
                        first = LoadingStatus.Progress(
                            count.toLong(),
                            imagePathList.size.toLong()
                        )
                    )
                    trySend(uploadStatus)
                    Log.i("Pictures service", uploadStatus.toString())

                    uploadImageToCloudinary(
                        BuildConfig.CLOUDINARY_UPLOAD_PRESET,
                        imagePath
                    ).collect { imageUploadStatus ->
                        when (imageUploadStatus) {
                            is LoadingStatus.Default, is LoadingStatus.Progress, is LoadingStatus.Started, is LoadingStatus.Error, is LoadingStatus.PostLoadingProcessing, is LoadingStatus.PreLoadingProcessing -> {
                                uploadStatus = uploadStatus.copy(second = imageUploadStatus)
                                trySend(uploadStatus)
                                Log.i("Pictures service", uploadStatus.toString())
                            }

                            is LoadingStatus.Success -> {
                                val result = imageUploadStatus.result as? Map<*, *>
                                if (result != null) {
                                    uploadStatus = uploadStatus.copy(
                                        second = LoadingStatus.Success(
                                            result["secure_url"].toString().toUri()
                                        )
                                    )
                                    Log.i("Pictures service", uploadStatus.toString())
                                    val imageData: Map<String, String> = mapOf(
                                        "secure_url" to result["secure_url"].toString(),
                                        "asset_id" to result["asset_id"].toString(),
                                        "created_at" to result["created_at"].toString(),
                                        "unsecure_url" to result["url"].toString()
                                    )
                                    imageJsonDataList.add(JSONObject(imageData))
                                } else {
                                    uploadStatus = uploadStatus.copy(
                                        second = LoadingStatus.Success(Uri.EMPTY)
                                    )
                                    Log.i("Pictures service", uploadStatus.toString())
                                }
                                trySend(uploadStatus)
                                count++
                            }
                        }
                    }
                }

                val imageList = JSONArray(picturesDao.fetchList())
                imageJsonDataList.forEach { imageList.put(it) }
                picturesDao.updateList(imageList.toString())
                uploadStatus = uploadStatus.copy(
                    first = LoadingStatus.Success(StringResource(R.string.done))
                )
                trySend(uploadStatus)
                Log.i("Pictures service", uploadStatus.toString())
            }

            awaitClose {  }
        }
    }
}