package io.vikie1.github.mbica.ui.screen

import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.ui.screen.home.HomeScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ScreensManagerViewModel: ViewModel() {
    private val _startScreen = MutableStateFlow<NavKey?>(null)
    val startScreen: StateFlow<NavKey?> = _startScreen.asStateFlow()
    val appRoutes = setOf(HomeScreen)

    private fun initScreens(initialScreen: NavKey) {
        _startScreen.update { initialScreen }
    }

    init {
        initScreens(HomeScreen)
    }
}