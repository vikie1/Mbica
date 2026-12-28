package io.vikie1.github.mbica.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import io.vikie1.github.mbica.ui.components.rememberNavState
import io.vikie1.github.mbica.ui.navigation.Navigator
import io.vikie1.github.mbica.ui.navigation.toEntries
import io.vikie1.github.mbica.ui.screen.home.HomeScreen
import io.vikie1.github.mbica.ui.screen.media.GalleryScreen
import io.vikie1.github.mbica.ui.screen.media.ImageViewScreen
import io.vikie1.github.mbica.ui.screen.settings.SettingsScreen


@Composable
fun ScreensManager(
    startDestination: NavKey,
    modifier: Modifier = Modifier,
    viewModel: ScreensManagerViewModel = viewModel(factory = AppViewModelProvider.Factory())
) {
    val navigationState = rememberNavState(startDestination, viewModel.appRoutes)
    val navigator = Navigator(navigationState)

    val entryProvider = entryProvider {
        entry<HomeScreen> {
            HomeScreen(
                navigateToSettings = { navigator.navigate(SettingsScreen) },
                navigateToGallery = { navigator.navigate(GalleryScreen(it)) },
                navigateToImageView = { imageUri, source ->
                    navigator.navigate(
                        ImageViewScreen(
                            imageUri.toString(),
                            source
                        )
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        entry<SettingsScreen> {
            SettingsScreen(
                navigateUp = { navigator.goBack() },
                modifier = Modifier.fillMaxSize()
            )
        }

        entry<ImageViewScreen> { key ->
            ImageViewScreen(
                key,
                navigateUp = { navigator.goBack() },
                modifier = Modifier.fillMaxSize()
            )
        }

        entry<GalleryScreen> { key ->
            GalleryScreen(
                key,
                navigateUp = { navigator.goBack() },
                navigateToImageView = { imageUri, source ->
                    navigator.navigate(
                        ImageViewScreen(
                            imageUri.toString(),
                            source
                        )
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() },
        modifier = modifier
    )
}