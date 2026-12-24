package io.vikie1.github.mbica.data.repository

import android.net.Uri
import io.vikie1.github.mbica.data.dto.Source
import io.vikie1.github.mbica.util.LoadingStatus
import kotlinx.coroutines.flow.Flow

interface PicturesRepository {
    val potd: Flow<Source>
    val sources: Flow<List<Source>>
    val myPicturesList: Flow<List<Uri>>
    suspend fun savePicture(imagePath: Uri): Flow<LoadingStatus>
    suspend fun savePictures(imagePathList: List<Uri>): Flow<Pair<LoadingStatus, LoadingStatus>>
}