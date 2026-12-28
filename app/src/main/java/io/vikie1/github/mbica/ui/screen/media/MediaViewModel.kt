package io.vikie1.github.mbica.ui.screen.media

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.data.repository.PicturesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlin.collections.listOf

class MediaViewModel(
    @StringRes private val source: Int,
    picturesRepository: PicturesRepository
): ViewModel() {
    val galleryList: StateFlow<List<Uri>> = if (source == R.string.personal_repository)
        picturesRepository.myPicturesList
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = listOf()
            )
        else flowOf(listOf<Uri>())
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = listOf()
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}