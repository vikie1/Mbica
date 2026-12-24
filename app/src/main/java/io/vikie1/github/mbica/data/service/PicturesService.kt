package io.vikie1.github.mbica.data.service

import android.net.Uri
import androidx.core.net.toUri
import io.vikie1.github.mbica.BuildConfig
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.data.dto.Source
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Clock
import java.time.LocalDate
import kotlin.math.abs

class PicturesService(private val picturesDao: MyPicturesDao): PicturesRepository {
    override val myPicturesList: Flow<List<Uri>> = flow {
        emit(
            JSONArray(picturesDao.fetchList())
            .toJSONObjectList()
            .map { picturesObjects ->
                picturesObjects.getString("secure_url").toUri()
            }
        )
    }
    override val sources: Flow<List<Source>> = combine(
        myPicturesList.map {
            Source(
                sourceName = R.string.personal_repository,
                sourceImg = it[abs( // make the value selected to be consistent accross the day
                    LocalDate.now(Clock.systemDefaultZone()).toEpochDay().hashCode()
                ) % it.size]
            )
        }
    ) {
        listOf(it[0])
    }
    override val potd: Flow<Source>  = sources.map { sources ->
        val dayKey = LocalDate.now(Clock.systemDefaultZone()).toEpochDay()
        sources[abs(dayKey.hashCode()) % sources.size] // change value once a day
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

                    uploadImageToCloudinary(
                        BuildConfig.CLOUDINARY_UPLOAD_PRESET,
                        imagePath
                    ).collect { imageUploadStatus ->
                        when (imageUploadStatus) {
                            is LoadingStatus.Default, is LoadingStatus.Progress, is LoadingStatus.Started, is LoadingStatus.Error, is LoadingStatus.PostLoadingProcessing, is LoadingStatus.PreLoadingProcessing -> {
                                uploadStatus = uploadStatus.copy(second = imageUploadStatus)
                                trySend(uploadStatus)
                            }

                            is LoadingStatus.Success -> {
                                val result = imageUploadStatus.result as? Map<*, *>
                                if (result != null) {
                                    uploadStatus = uploadStatus.copy(
                                        second = LoadingStatus.Success(
                                            result["secure_url"].toString().toUri()
                                        )
                                    )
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
            }

            awaitClose {  }
        }
    }
}