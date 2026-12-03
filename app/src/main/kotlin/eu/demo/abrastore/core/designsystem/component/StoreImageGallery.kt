package eu.demo.abrastore.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.picture.domain.StoreImage

/**
 * Horizontal gallery of store card images. Tapping an image opens it full screen.
 * Shows a short note when the card has no images.
 */
@Composable
fun StoreImageGallery(
    images: List<StoreImage>,
    articleName: String,
    modifier: Modifier = Modifier,
) {
    var openedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    if (images.isEmpty()) {
        NoImages(modifier)
        return
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        contentPadding = PaddingValues(vertical = Dimens.spaceXs),
    ) {
        itemsIndexed(
            items = images,
            key = { _, image -> image.id },
            contentType = { _, _ -> "image" },
        ) { index, image ->
            val description = stringResource(R.string.gallery_image_description, index + 1, images.size, articleName)
            Box {
                // The placeholder stays behind the image while it decodes (and if decoding fails).
                ImagePlaceholder()
                AsyncImage(
                    model = image.bytes,
                    contentDescription = description,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(Dimens.thumbnailSize)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(role = Role.Image, onClickLabel = stringResource(R.string.gallery_open_image)) {
                            openedIndex = index
                        },
                )
            }
        }
    }

    openedIndex?.let { index ->
        images.getOrNull(index)?.let { image ->
            FullScreenImage(
                image = image,
                contentDescription = stringResource(R.string.gallery_image_description, index + 1, images.size, articleName),
                onDismiss = { openedIndex = null },
            )
        }
    }
}

@Composable
private fun NoImages(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceS),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            Icon(
                imageVector = Icons.Outlined.HideImage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.gallery_no_images),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FullScreenImage(
    image: StoreImage,
    contentDescription: String,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            AsyncImage(
                model = image.bytes,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            FilledTonalIconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Dimens.spaceL),
            ) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.common_close))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StoreImageGalleryPreview() {
    PreviewWrapper {
        StoreImageGallery(
            images = listOf(StoreImage("1", ByteArray(0)), StoreImage("2", ByteArray(0))),
            articleName = "Bottled water 1.5 l",
            modifier = Modifier.padding(Dimens.spaceL),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StoreImageGalleryEmptyPreview() {
    PreviewWrapper {
        StoreImageGallery(images = emptyList(), articleName = "Bottled water 1.5 l", modifier = Modifier.padding(Dimens.spaceL))
    }
}
