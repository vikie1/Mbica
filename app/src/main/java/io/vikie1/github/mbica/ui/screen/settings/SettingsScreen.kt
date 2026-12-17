package io.vikie1.github.mbica.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.data.dto.ThemeSettings
import io.vikie1.github.mbica.ui.components.TitleTopBar
import io.vikie1.github.mbica.ui.screen.AppViewModelProvider
import io.vikie1.github.mbica.ui.theme.MbicaColourScheme
import io.vikie1.github.mbica.ui.theme.MbicaColourSchemeContrast
import kotlinx.serialization.Serializable

@Serializable
data object SettingsScreen : NavKey

@Composable
fun SettingsScreen(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory())
) {
    val themeUiState = viewModel.themeUiState.collectAsStateWithLifecycle().value
    val scrollBehavior  = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TitleTopBar(
                title = R.string.settings,
                navigationIcon = R.drawable.arrow_back_24px,
                navigationDescription = R.string.navigate_back,
                navigationAction = navigateUp,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        PageLayout(
            themeSettings = themeUiState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            onDynamicColourUpdate = viewModel::updateThemeUiState,
            onColourSchemeUpdate = viewModel::updateThemeUiState,
            onContrastUpdate = viewModel::updateThemeUiState
        )
    }
}

@Composable
private fun PageLayout(
    themeSettings: ThemeSettings,
    modifier: Modifier = Modifier,
    onDynamicColourUpdate: (Boolean) -> Unit = {},
    onColourSchemeUpdate: (MbicaColourScheme) -> Unit = {},
    onContrastUpdate: (MbicaColourSchemeContrast) -> Unit = {}
) {
    LazyColumn(modifier) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.app_theme_settings),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.small))
                )
                ThemeSettings(
                    uiState = themeSettings,
                    onDynamicColourUpdate,
                    onColourSchemeUpdate,
                    onContrastUpdate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.medium))
                )
            }
        }
        item {
            HorizontalDivider()
        }
    }
}

@Composable
private fun ThemeSettings(
    uiState: ThemeSettings,
    onDynamicColourUpdate: (Boolean) -> Unit,
    onColourSchemeUpdate: (MbicaColourScheme) -> Unit,
    onContrastUpdate: (MbicaColourSchemeContrast) -> Unit,
    modifier: Modifier = Modifier
){
    var themeOptionExpanded by remember { mutableStateOf(false) }
    var currentTheme by remember { mutableIntStateOf(R.string.system) }
    currentTheme = when (uiState.colourScheme) {
        MbicaColourScheme.LIGHT -> R.string.light
        MbicaColourScheme.DARK -> R.string.dark
        MbicaColourScheme.SYSTEM_DEFAULT -> R.string.system
    }
    var contrastExpanded by remember { mutableStateOf(false) }
    var currentContrast by remember { mutableIntStateOf(R.string.default_contrast) }
    currentContrast = when (uiState.contrast) {
        MbicaColourSchemeContrast.DEFAULT -> R.string.default_contrast
        MbicaColourSchemeContrast.MEDIUM_CONTRAST -> R.string.medium_contrast
        MbicaColourSchemeContrast.HIGH_CONTRAST -> R.string.high_contrast
    }

    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.dynamic_colour_theme))
            Switch(
                checked = uiState.dynamicColor,
                onCheckedChange = { onDynamicColourUpdate(it) },
                thumbContent = if (uiState.dynamicColor) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.check_small_24px),
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else {
                    null
                }
            )
        }
        Spacer(Modifier.padding(dimensionResource(R.dimen.x_small)))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.application_theme))
            Box {
                OutlinedButton(
                    enabled = !uiState.dynamicColor,
                    onClick = { themeOptionExpanded = !themeOptionExpanded }
                ) {
                    Text(stringResource(currentTheme))
                    Spacer(Modifier.padding(dimensionResource(R.dimen.medium)))
                    Icon(
                        painter = if (themeOptionExpanded) painterResource(R.drawable.arrow_drop_up_24px) else painterResource(R.drawable.arrow_drop_down_24px),
                        contentDescription = if (themeOptionExpanded) stringResource(R.string.dropdown_open) else stringResource(R.string.dropdown_closed)
                    )
                }
                DropdownMenu(
                    expanded = themeOptionExpanded,
                    onDismissRequest = { themeOptionExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.system)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.brightness_6_24px),
                                contentDescription = null
                            )
                        },
                        onClick = {
                            onColourSchemeUpdate(MbicaColourScheme.SYSTEM_DEFAULT)
                            themeOptionExpanded = !themeOptionExpanded
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.light)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.light_mode_24px),
                                contentDescription = null
                            )
                        },
                        onClick = {
                            onColourSchemeUpdate(MbicaColourScheme.LIGHT)
                            themeOptionExpanded = !themeOptionExpanded
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.dark)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.dark_mode_24px),
                                contentDescription = null
                            )
                        },
                        onClick = {
                            onColourSchemeUpdate(MbicaColourScheme.DARK)
                            themeOptionExpanded = !themeOptionExpanded
                        }
                    )
                }
            }
        }
        Spacer(Modifier.padding(dimensionResource(R.dimen.x_small)))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.contrast))
            Box {
                OutlinedButton(
                    enabled = !uiState.dynamicColor,
                    onClick = { contrastExpanded = !contrastExpanded }
                ) {
                    Text(stringResource(currentContrast))
                    Spacer(Modifier.padding(dimensionResource(R.dimen.medium)))
                    Icon(
                        painter = if (contrastExpanded) painterResource(R.drawable.arrow_drop_up_24px) else painterResource(R.drawable.arrow_drop_down_24px),
                        contentDescription = if (themeOptionExpanded) stringResource(R.string.dropdown_open) else stringResource(R.string.dropdown_closed)
                    )
                }
                DropdownMenu(
                    expanded = contrastExpanded,
                    onDismissRequest = { contrastExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.default_contrast)) },
                        onClick = {
                            onContrastUpdate(MbicaColourSchemeContrast.DEFAULT)
                            contrastExpanded = !contrastExpanded
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.medium_contrast)) },
                        onClick = {
                            onContrastUpdate(MbicaColourSchemeContrast.MEDIUM_CONTRAST)
                            contrastExpanded = !contrastExpanded
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.high_contrast)) },
                        onClick = {
                            onContrastUpdate(MbicaColourSchemeContrast.HIGH_CONTRAST)
                            contrastExpanded = !contrastExpanded
                        }
                    )
                }
            }
        }
    }
}