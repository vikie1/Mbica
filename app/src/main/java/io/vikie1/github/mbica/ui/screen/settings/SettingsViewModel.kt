package io.vikie1.github.mbica.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.vikie1.github.mbica.data.dto.ThemeSettings
import io.vikie1.github.mbica.data.repository.SettingsRepository
import io.vikie1.github.mbica.ui.theme.MbicaColourScheme
import io.vikie1.github.mbica.ui.theme.MbicaColourSchemeContrast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(private val settingsRepository: SettingsRepository): ViewModel() {
    val themeUiState: StateFlow<ThemeSettings> = settingsRepository.theme
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = ThemeSettings(
                dynamicColor = true,
                colourScheme = MbicaColourScheme.SYSTEM_DEFAULT,
                contrast = MbicaColourSchemeContrast.DEFAULT
            )
        )

    fun updateThemeUiState(dynamicColor: Boolean) {
        saveDynamicColorPrefs(dynamicColor)
    }

    fun updateThemeUiState(colourScheme: MbicaColourScheme) {
        saveColourScheme(colourScheme)
    }

    fun updateThemeUiState(contrast: MbicaColourSchemeContrast) {
        saveContrast(contrast)
    }

    private fun saveColourScheme(colourScheme: MbicaColourScheme) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                settingsRepository.saveColourScheme(themeUiState.value.colourScheme)
            }
        }
    }

    private fun saveDynamicColorPrefs(dynamicColor: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                settingsRepository.saveDynamicColourOption(themeUiState.value.dynamicColor)
            }
        }
    }

    private fun saveContrast(contrast: MbicaColourSchemeContrast) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                settingsRepository.saveColourSchemeContrast(themeUiState.value.contrast)
            }
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}