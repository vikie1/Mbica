package io.vikie1.github.mbica.ui.screen

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.MbicaApplication
import io.vikie1.github.mbica.ui.screen.home.HomeViewModel
import io.vikie1.github.mbica.ui.screen.media.GalleryScreen
import io.vikie1.github.mbica.ui.screen.media.MediaViewModel
import io.vikie1.github.mbica.ui.screen.settings.SettingsViewModel
import io.vikie1.github.mbica.ui.theme.ThemeViewModel

object AppViewModelProvider {
    fun Factory(key: NavKey? = null) = viewModelFactory {
        initializer {
            ScreensManagerViewModel(mbicaApplication().container.periodicTasksWorkManager)
        }

        initializer {
            ThemeViewModel(mbicaApplication().container.settingsRepository)
        }

        initializer {
            SettingsViewModel(mbicaApplication().container.settingsRepository)
        }

        initializer {
            HomeViewModel(mbicaApplication().container.picturesRepository)
        }

        initializer {
            MediaViewModel(
                (key as GalleryScreen).source,
                mbicaApplication().container.picturesRepository
            )
        }
    }
}

fun CreationExtras.mbicaApplication(): MbicaApplication = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MbicaApplication)