package io.vikie1.github.mbica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.vikie1.github.mbica.ui.screen.AppViewModelProvider
import io.vikie1.github.mbica.ui.screen.ScreensManager
import io.vikie1.github.mbica.ui.screen.ScreensManagerViewModel
import io.vikie1.github.mbica.ui.theme.MbicaTheme

class MainActivity : ComponentActivity() {
    private val screensViewModel: ScreensManagerViewModel by viewModels {
        AppViewModelProvider.Factory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Keep the system splash screen on screen until initial loading finishes
        splashScreen.setKeepOnScreenCondition { screensViewModel.startScreen.value == null }
        setContent {
            MbicaTheme {
                val startDestination by screensViewModel.startScreen.collectAsStateWithLifecycle()

                // Exit splashscreen and initialise Screens once the real starting route is ready
                startDestination?.let { resolvedStart ->
                    ScreensManager(
                        startDestination = resolvedStart,
                        viewModel = screensViewModel
                    )
                }
            }
        }
    }
}