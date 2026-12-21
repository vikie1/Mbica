package io.vikie1.github.mbica.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.vikie1.github.mbica.R
import io.vikie1.github.mbica.util.LoadingStatus

@Composable
fun ImageInputField(
    uploadStatus: LoadingStatus,
    onImagesSelect: (List<Uri>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf(Uri.EMPTY) }
    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uriList ->
        if (uriList.isNotEmpty()) onImagesSelect(uriList)
        else Toast.makeText(context, R.string.no_media_selected, Toast.LENGTH_LONG).show()
    }
    if (uploadStatus is LoadingStatus.Success) {
        imageUri = uploadStatus.result as? Uri ?: Uri.EMPTY
    }

    Box(
        modifier = modifier
            .height(dimensionResource(R.dimen.image_height_small))
            .clip(MaterialTheme.shapes.medium)
            .background(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(
                enabled = uploadStatus is LoadingStatus.Default || uploadStatus is LoadingStatus.Error || uploadStatus is LoadingStatus.Success,
                onClick = {
                    // Launch the photo picker and let the user choose only images.
                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUri)
                .crossfade(true)
                .build(),
            error = painterResource(R.drawable.error_24px),
            fallback = ColorPainter(MaterialTheme.colorScheme.tertiaryContainer),
            placeholder = painterResource(R.drawable.broken_image_24px),
            contentDescription = stringResource(R.string.selected_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .background(color = MaterialTheme.colorScheme.tertiaryContainer),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .padding(dimensionResource(R.dimen.medium))
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                )
                .size(dimensionResource(R.dimen.x_large))
        ) {
            Icon(
                painter = painterResource(R.drawable.cloud_upload_24px),
                tint = MaterialTheme.colorScheme.primary,
                contentDescription = stringResource(R.string.upload_image)
            )
        }
        if (uploadStatus is LoadingStatus.Progress || uploadStatus is LoadingStatus.Started) {
            CircularProgressIndicator(
                progress = {
                    if (uploadStatus is LoadingStatus.Progress)
                        uploadStatus.current.toFloat() / uploadStatus.total.toFloat()
                    else 0.0.toFloat()
                },
                modifier = Modifier
                    .align(alignment = Alignment.Center)
                    .size(dimensionResource(R.dimen.icon_large))
                    .background(
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6F),
                        shape = CircleShape
                    ),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}