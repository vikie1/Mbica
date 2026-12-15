package io.vikie1.github.mbica.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import io.vikie1.github.mbica.data.dto.ThemeSettings
import io.vikie1.github.mbica.ui.theme.MbicaColourScheme
import io.vikie1.github.mbica.ui.theme.MbicaColourSchemeContrast
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

const val SETTINGS_PREFERENCE_NAME = "settings_preferences"
class SettingsDao(private val dataStore: DataStore<Preferences>) {
    val themePrefs: Flow<ThemeSettings> = dataStore.data.catch {
        if (it is IOException) emptyPreferences()
        else throw it
    }.map { preferences ->
        val colourScheme = MbicaColourScheme.valueOf(
            preferences[COLOUR_SCHEME] ?: MbicaColourScheme.SYSTEM_DEFAULT.name
        )
        val contrast = MbicaColourSchemeContrast.valueOf(
            preferences[COLOUR_SCHEME_CONTRAST] ?: MbicaColourSchemeContrast.DEFAULT.name
        )
        val dynamicColor = preferences[DYNAMIC_COLOUR] ?: true
        return@map ThemeSettings(dynamicColor, colourScheme, contrast)
    }

    suspend fun saveDynamicColourOption(dynamicColor: Boolean) {
        dataStore.edit { preferences ->
            preferences[DYNAMIC_COLOUR] = dynamicColor
        }
    }

    suspend fun saveColourScheme(colourScheme: MbicaColourScheme) {
        dataStore.edit { preferences ->
            preferences[COLOUR_SCHEME] = colourScheme.name
        }
    }

    suspend fun saveContrast(contrast: MbicaColourSchemeContrast) {
        dataStore.edit { preferences ->
            preferences[COLOUR_SCHEME_CONTRAST] = contrast.name
        }
    }

    private companion object {
        val DYNAMIC_COLOUR = booleanPreferencesKey("dynamic_colour")
        val COLOUR_SCHEME = stringPreferencesKey("colour_scheme")
        val COLOUR_SCHEME_CONTRAST = stringPreferencesKey("colour_scheme_contrast")
    }
}