package io.vikie1.github.mbica.ui.screen.media

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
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
import io.vikie1.github.mbica.ui.components.TitleTopBar
import io.vikie1.github.mbica.ui.screen.AppViewModelProvider

data class GalleryScreen(@StringRes val source: Int): NavKey

@Composable
fun GalleryScreen(
    galleryScreen: GalleryScreen,
    navigateUp: () -> Unit,
    navigateToImageView: (Uri, Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MediaViewModel = viewModel(factory = AppViewModelProvider.Factory(galleryScreen))
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val gallery = viewModel.galleryList.collectAsStateWithLifecycle().value

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TitleTopBar(
                title = galleryScreen.source,
                scrollBehavior = scrollBehavior,
                navigationIcon = R.drawable.arrow_back_24px,
                navigationDescription = R.string.navigate_back,
                navigationAction = navigateUp
            )
        }
    ) { innerPadding ->
        PageLayout(
            gallery,
            onImageClick = { navigateToImageView(it, galleryScreen.source) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun PageLayout(
    gallery: List<Uri>,
    modifier: Modifier = Modifier,
    onImageClick: (Uri) -> Unit = { }
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.x_small)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.medium)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.lower_medium))
    ) {
        items(items = gallery, key = { it.hashCode() }) { item ->
            GalleryItem(item, onImageClick)
        }
    }
}

@Composable
private fun GalleryItem(
    imageUri: Uri,
    onImageClick: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable(onClick = { onImageClick(imageUri) })) {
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
        }
    }
}