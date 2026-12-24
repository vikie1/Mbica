package io.vikie1.github.mbica.ui.screen.media

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.ui.components.TitleTopBar
import kotlinx.serialization.Serializable

@Serializable
data class ImageViewScreen(val imgUrl: String, @StringRes val description: Int): NavKey

@Composable
fun ImageViewScreen(
    imageViewScreenRoute: ImageViewScreen,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val imageUrl = imageViewScreenRoute.imgUrl
    val imageDescription = imageViewScreenRoute.description

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TitleTopBar(
                title = imageDescription,
                scrollBehavior = scrollBehavior,
                navigationIcon = R.drawable.arrow_back_24px,
                navigationDescription = R.string.navigate_back,
                navigationAction = navigateUp
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                error = painterResource(R.drawable.broken_image_24px),
                fallback = painterResource(R.drawable.broken_image_24px),
                placeholder = painterResource(R.drawable.broken_image_24px),
                contentDescription = stringResource(imageDescription),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}