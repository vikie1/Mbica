package io.vikie1.github.mbica.ui.screen.home

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.ui.components.BottomNavigationBar
import io.vikie1.github.mbica.ui.components.BottomNavigationItems
import io.vikie1.github.mbica.ui.components.IconTopBar
import io.vikie1.github.mbica.ui.components.ImageInputField
import io.vikie1.github.mbica.ui.screen.AppViewModelProvider
import io.vikie1.github.mbica.util.LoadingStatus
import io.vikie1.github.mbica.util.uploadImageToCloudinary
import kotlinx.serialization.Serializable

@Serializable
data object HomeScreen: NavKey

@Composable
fun HomeScreen(
    navigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory())
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val loadingStatus = viewModel.uploadStatus.collectAsStateWithLifecycle().value

    BottomNavigationBar(
        currentDestination = BottomNavigationItems.HOME,
        content = {
            Scaffold(
                modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = {
                    IconTopBar(scrollBehavior = scrollBehavior)
                }
            ) { innerPadding ->
                PageLayout(
                    uploadStatus = loadingStatus,
                    onSelectImages = viewModel::uploadImage,
                    modifier = Modifier.fillMaxSize().padding(innerPadding)
                )
            }
        },
        onDestinationUpdate = { destination ->
            when(destination) {
                BottomNavigationItems.HOME -> {}
                BottomNavigationItems.SETTINGS -> navigateToSettings()
            }
        }
    )

}

@Composable
private fun PageLayout(
    uploadStatus: LoadingStatus,
    modifier: Modifier = Modifier,
    onSelectImages: (List<Uri>) -> Unit = {}
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.x_small)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.medium)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.lower_medium))
    ) {
        item {
            ImageInputField(uploadStatus, onSelectImages)
        }
        item {
            MyPictures()
        }
    }
}

@Composable
private fun MyPictures(modifier: Modifier = Modifier) {
    Box(modifier)
}