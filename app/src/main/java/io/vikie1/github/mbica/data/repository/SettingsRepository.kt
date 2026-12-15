package io.vikie1.github.mbica.data.repository

import io.vikie1.github.mbica.data.dto.ThemeSettings
import io.vikie1.github.mbica.ui.theme.MbicaColourScheme
import io.vikie1.github.mbica.ui.theme.MbicaColourSchemeContrast
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val theme: Flow<ThemeSettings>
    suspend fun saveDynamicColourOption(dynamicColor: Boolean)
    suspend fun saveColourScheme(colourScheme: MbicaColourScheme)
    suspend fun saveColourSchemeContrast(contrast: MbicaColourSchemeContrast)
}