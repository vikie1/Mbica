package io.vikie1.github.mbica.data.dto

import io.vikie1.github.mbica.ui.theme.MbicaColourScheme
import io.vikie1.github.mbica.ui.theme.MbicaColourSchemeContrast

data class ThemeSettings(
    val dynamicColor: Boolean = true,
    val colourScheme: MbicaColourScheme = MbicaColourScheme.SYSTEM_DEFAULT,
    val contrast: MbicaColourSchemeContrast = MbicaColourSchemeContrast.DEFAULT
)