package io.vikie1.github.mbica.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.vikie1.github.mbica.R

@Composable
fun IconTopBar(
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
    mainNavigation: () -> Unit = {},
    actionIcons: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Box(
                modifier = Modifier.size(dimensionResource(R.dimen.icon_minor)).clickable {
                    mainNavigation()
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = stringResource(R.string.logo),
                    tint = Color.Unspecified
                )
            }
        },
        modifier = modifier,
        actions = actionIcons,
        scrollBehavior = scrollBehavior,
    )
}

@Composable
fun TitleTopBar(
    @StringRes title: Int,
    @DrawableRes navigationIcon: Int,
    @StringRes navigationDescription: Int,
    navigationAction: () -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
    actionIcons: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(stringResource(title))
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = navigationAction) {
                Icon(
                    painter = painterResource(navigationIcon),
                    contentDescription = stringResource(navigationDescription)
                )
            }
        },
        actions = actionIcons,
        scrollBehavior = scrollBehavior
    )
}