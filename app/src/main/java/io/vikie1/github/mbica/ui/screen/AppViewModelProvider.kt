package io.vikie1.github.mbica.ui.screen

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.MbicaApplication

object AppViewModelProvider {
    fun Factory(key: NavKey? = null) = viewModelFactory {
        initializer {
            ScreensManagerViewModel()
        }
    }
}

fun CreationExtras.frkStaffApplication(): MbicaApplication = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MbicaApplication)