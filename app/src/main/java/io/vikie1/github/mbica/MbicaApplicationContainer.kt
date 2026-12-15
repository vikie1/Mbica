package io.vikie1.github.mbica

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import io.vikie1.github.mbica.data.prefs.SETTINGS_PREFERENCE_NAME
import io.vikie1.github.mbica.data.prefs.SettingsDao
import io.vikie1.github.mbica.data.repository.SettingsRepository
import io.vikie1.github.mbica.data.service.SettingsService

interface AppContainer {
    val settingsRepository: SettingsRepository
}

class MbicaApplicationContainer(private val context: Context): AppContainer {
    override val settingsRepository: SettingsRepository by lazy {
        SettingsService(SettingsDao(context.settingsDataStore))
    }
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SETTINGS_PREFERENCE_NAME
)