package io.vikie1.github.mbica.ui.screen

import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.background.manager.PeriodicTasksWorkManager
import io.vikie1.github.mbica.ui.screen.home.HomeScreen
import io.vikie1.github.mbica.ui.screen.settings.SettingsScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ScreensManagerViewModel(periodicTasks: PeriodicTasksWorkManager): ViewModel() {
    private val _startScreen = MutableStateFlow<NavKey?>(null)
    val startScreen: StateFlow<NavKey?> = _startScreen.asStateFlow()
    val appRoutes = setOf(HomeScreen, SettingsScreen)

    private fun initScreens(initialScreen: NavKey) {
        _startScreen.update { initialScreen }
    }

    init {
        initScreens(HomeScreen)
        periodicTasks.startTasks()
    }
}