package io.vikie1.github.mbica.data.repository

import android.net.Uri
import io.vikie1.github.mbica.util.LoadingStatus
import kotlinx.coroutines.flow.Flow

interface PicturesRepository {
    val potd: Flow<Uri>
    suspend fun savePicture(imagePath: Uri): Flow<LoadingStatus>
    suspend fun savePictures(imagePathList: List<Uri>): Flow<Pair<LoadingStatus, LoadingStatus>>
}