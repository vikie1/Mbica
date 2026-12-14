package io.vikie1.github.mbica.ui.screen.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object SettingsScreen : NavKey

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Scaffold(modifier) { innerPadding ->
        PageLayout(modifier = Modifier.fillMaxSize().padding(innerPadding))
    }
}

@Composable
private fun PageLayout(modifier: Modifier) {
    TODO("Not yet implemented")
}