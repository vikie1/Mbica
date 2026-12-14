package io.vikie1.github.mbica.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.ui.components.BottomNavigationBar
import io.vikie1.github.mbica.ui.components.BottomNavigationItems
import kotlinx.serialization.Serializable

@Serializable
data object HomeScreen: NavKey

@Composable
fun HomeScreen(
    navigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier,
        bottomBar = {
            BottomNavigationBar(
                currentDestination = BottomNavigationItems.HOME,
                onDestinationUpdate = { destination ->
                    when(destination) {
                        BottomNavigationItems.HOME -> {}
                        BottomNavigationItems.SETTINGS -> navigateToSettings()
                    }
                }
            )
        }
    ) { innerPadding ->
        PageLayout(modifier = Modifier.fillMaxSize().padding(innerPadding))
    }
}

@Composable
private fun PageLayout(modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) { Greeting(stringResource(R.string.app_desc)) }
}

@Composable
private fun Greeting(name: String, modifier: Modifier = Modifier) {
    val appName =  stringResource(R.string.app_name)
    var displayText by remember { mutableStateOf(name) }

    Text(
        text = "Hello $displayText!",
        modifier = modifier
    )
    Button(onClick = {
        displayText = if (displayText == name) appName
        else name
    }) {
        Text("Click Me!")
    }
}