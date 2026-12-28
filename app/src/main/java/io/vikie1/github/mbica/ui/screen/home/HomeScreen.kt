package io.vikie1.github.mbica.ui.screen.home

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.data.dto.Source
import io.vikie1.github.mbica.ui.components.BottomNavigationBar
import io.vikie1.github.mbica.ui.components.BottomNavigationItems
import io.vikie1.github.mbica.ui.components.IconTopBar
import io.vikie1.github.mbica.ui.components.ImageInputField
import io.vikie1.github.mbica.ui.screen.AppViewModelProvider
import io.vikie1.github.mbica.util.LoadingStatus
import kotlinx.serialization.Serializable

@Serializable
data object HomeScreen: NavKey

@Composable
fun HomeScreen(
    navigateToSettings: () -> Unit,
    navigateToImageView: (Uri, Int) -> Unit,
    navigateToGallery: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory())
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val loadingStatus = viewModel.uploadStatus.collectAsStateWithLifecycle().value
    val potd = viewModel.potd.collectAsStateWithLifecycle().value
    val sources = viewModel.imageSources.collectAsStateWithLifecycle().value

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
                    potd,
                    sources,
                    onSelectImages = viewModel::uploadImage,
                    onImageClick = { imgUri, source ->
                        if (source == R.string.personal_repository) navigateToGallery(source)
                        else navigateToImageView(imgUri, source)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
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
    potd: Source,
    sources: List<Source>,
    modifier: Modifier = Modifier,
    onSelectImages: (List<Uri>) -> Unit = {},
    onImageClick: (Uri, Int) -> Unit = { _, _ -> },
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
            ImagePreview(
                imageUri = potd.sourceImg,
                source = R.string.potd,
                onImageClick
            )
        }
        item(span = { GridItemSpan(2) }) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.sources),
                    style = MaterialTheme.typography.titleLargeEmphasized
                )
                HorizontalDivider(Modifier.fillMaxWidth())
            }
        }
        items(items = sources, key = { it.hashCode() }) {
            ImagePreview(it.sourceImg, it.sourceName, onImageClick)
        }
    }
}

@Composable
private fun ImagePreview(
    imageUri: Uri,
    @StringRes source: Int,
    onImageClick: (Uri, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable(onClick = { onImageClick(imageUri, source) })) {
        Box {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUri)
                    .crossfade(true)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(imageUri.toString())
                    .memoryCacheKey(imageUri.toString())
                    .build(),
                error = painterResource(R.drawable.broken_image_24px),
                fallback = painterResource(R.drawable.broken_image_24px),
                placeholder = painterResource(R.drawable.broken_image_24px),
                contentDescription = stringResource(R.string.picture_of_the_day_wallpaper),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(dimensionResource(R.dimen.image_height))
            )
            Card(Modifier.padding(dimensionResource(R.dimen.small))) {
                Text(
                    text = stringResource(source),
                    modifier = Modifier.padding(dimensionResource(R.dimen.x_small))
                )
            }
        }
    }
}