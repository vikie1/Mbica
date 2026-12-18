package io.vikie1.github.mbica.util

sealed interface LoadingStatus {
    data class Success(val result: Any?) : LoadingStatus
    data class Error(val error: LoadingError) : LoadingStatus
    data class Progress(val current: Long, val total: Long) : LoadingStatus
    data class PreLoadingProcessing(val progress: Int, val finalValue: Int) : LoadingStatus
    data object Started : LoadingStatus
    data object Default : LoadingStatus
}

data class LoadingError(override val message: String?, override val cause: Throwable?) : Error()