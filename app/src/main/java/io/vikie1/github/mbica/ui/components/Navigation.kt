package io.vikie1.github.mbica.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer
import androidx.window.core.layout.WindowSizeClass
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.ui.navigation.NavigationState

/**
 * Create a navigation state that persists config changes and process death.
 */
@Composable
fun rememberNavState(
    startRoute: NavKey,
    topLevelRoutes: Set<NavKey>
): NavigationState {

    val topLevelRoute = rememberSerializable(
        startRoute, topLevelRoutes,
        serializer = MutableStateSerializer(NavKeySerializer())
    ) {
        mutableStateOf(startRoute)
    }

    val backStacks = topLevelRoutes.associateWith { key -> rememberNavBackStack(key) }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks
        )
    }
}

@Composable
fun BottomNavigationBar(
    currentDestination: BottomNavigationItems,
    content: @Composable (() -> Unit),
    onDestinationUpdate: (BottomNavigationItems) -> Unit
) {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val customSuiteType = with(adaptiveInfo) {
        when {
            // 1. Portrait phones (width < 600dp) -> Bottom Navigation Bar
            !windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> {
                NavigationSuiteType.ShortNavigationBarCompact
            }
            // 2. Landscape phones (height < 480dp) -> Navigation Rail
            !windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) -> {
                NavigationSuiteType.WideNavigationRailCollapsed
            }
            // 3. Expanded screens (width >= 840dp & height >= 480dp) -> Navigation Drawer
            windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> {
                NavigationSuiteType.WideNavigationRailExpanded
            }
            // 4. Medium screens (600dp <= width < 840dp & height >= 480dp) -> Navigation Rail
            else -> {
                NavigationSuiteType.WideNavigationRailCollapsed
            }
        }
    }
    NavigationSuiteScaffold(
        content = content,
        navigationSuiteType = customSuiteType,
        navigationItems = {
            BottomNavigationItems.entries.forEachIndexed { index, destination ->
                NavigationSuiteItem(
                    navigationSuiteType = customSuiteType,
                    icon = {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = stringResource(destination.label)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(destination.label),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = currentDestination.ordinal == index,
                    onClick = { onDestinationUpdate(destination) },
                )
            }
        }
    )
}

enum class BottomNavigationItems (
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int
){
    HOME(icon = R.drawable.home_24px, label = R.string.home),
    SETTINGS(icon = R.drawable.settings_24px, label = R.string.settings)
}