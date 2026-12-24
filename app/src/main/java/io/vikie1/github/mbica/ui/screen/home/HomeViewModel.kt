package io.vikie1.github.mbica.ui.screen.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.data.dto.Source
import io.vikie1.github.mbica.data.repository.PicturesRepository
import io.vikie1.github.mbica.util.LoadingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(private val picturesRepository: PicturesRepository): ViewModel() {
    private val _uploadStatus = MutableStateFlow<LoadingStatus>(LoadingStatus.Default)
    val uploadStatus: StateFlow<LoadingStatus> = _uploadStatus.asStateFlow()
    val potd: StateFlow<Source> = picturesRepository.potd
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = Source(R.string.unspecified, Uri.EMPTY)
        )
    val imageSources: StateFlow<List<Source>> = picturesRepository.sources
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = listOf()
        )

    fun uploadImage(filePaths: List<Uri>) {
        viewModelScope.launch {
            picturesRepository.savePictures(filePaths).collectLatest { loadingStatus ->
                _uploadStatus.update { loadingStatus.second }
            }
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}