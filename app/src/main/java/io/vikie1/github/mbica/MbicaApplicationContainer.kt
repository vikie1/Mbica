package io.vikie1.github.mbica

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import io.vikie1.github.mbica.background.manager.PeriodicTasksWorkManager
import io.vikie1.github.mbica.data.external.MyPicturesDao
import io.vikie1.github.mbica.data.prefs.SETTINGS_PREFERENCE_NAME
import io.vikie1.github.mbica.data.prefs.SettingsDao
import io.vikie1.github.mbica.data.repository.PicturesRepository
import io.vikie1.github.mbica.data.repository.SettingsRepository
import io.vikie1.github.mbica.data.service.PicturesService
import io.vikie1.github.mbica.data.service.SettingsService

interface AppContainer {
    val settingsRepository: SettingsRepository
    val picturesRepository: PicturesRepository
    val periodicTasksWorkManager: PeriodicTasksWorkManager
}

class MbicaApplicationContainer(private val context: Context): AppContainer {
    override val settingsRepository: SettingsRepository by lazy {
        SettingsService(SettingsDao(context.settingsDataStore))
    }
    override val picturesRepository: PicturesRepository by lazy {
        PicturesService(MyPicturesDao())
    }
    override val periodicTasksWorkManager: PeriodicTasksWorkManager = PeriodicTasksWorkManager(context)
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_PREFERENCE_NAME
)