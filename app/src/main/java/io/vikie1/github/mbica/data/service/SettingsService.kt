package io.vikie1.github.mbica.data.service

import io.vikie1.github.mbica.data.dto.ThemeSettings
import io.vikie1.github.mbica.data.prefs.SettingsDao
import io.vikie1.github.mbica.data.repository.SettingsRepository
import io.vikie1.github.mbica.ui.theme.MbicaColourScheme
import io.vikie1.github.mbica.ui.theme.MbicaColourSchemeContrast
import kotlinx.coroutines.flow.Flow

class SettingsService(private val settingsDao: SettingsDao): SettingsRepository {
    override val theme: Flow<ThemeSettings> = settingsDao.themePrefs

    override suspend fun saveDynamicColourOption(dynamicColor: Boolean) {
        settingsDao.saveDynamicColourOption(dynamicColor)
    }

    override suspend fun saveColourScheme(colourScheme: MbicaColourScheme) {
        settingsDao.saveColourScheme(colourScheme)
    }

    override suspend fun saveColourSchemeContrast(contrast: MbicaColourSchemeContrast) {
        settingsDao.saveContrast(contrast)
    }
}