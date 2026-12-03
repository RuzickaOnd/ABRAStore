package eu.demo.abrastore.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.ButtonDefaults
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.picture.domain.StoreImage

/** Presentation state of the images of one store card; images load independently of the rest of a screen. */
sealed interface StoreImagesUi {
    data object Loading : StoreImagesUi
    data object Failed : StoreImagesUi
    data class Loaded(val images: List<StoreImage>) : StoreImagesUi
}

/** Images of a store card: placeholders while loading, a retry on failure, otherwise the gallery. */
@Composable
fun StoreImagesContent(
    state: StoreImagesUi,
    articleName: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        StoreImagesUi.Loading -> StoreImagesLoading(modifier)
        StoreImagesUi.Failed -> StoreImagesFailed(onRetry = onRetry, modifier = modifier)
        is StoreImagesUi.Loaded -> StoreImageGallery(images = state.images, articleName = articleName, modifier = modifier)
    }
}

@Composable
private fun StoreImagesLoading(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.gallery_loading)
    val transition = rememberInfiniteTransition(label = "imagePlaceholder")
    val pulse by transition.animateFloat(
        initialValue = PULSE_MIN_ALPHA,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(PULSE_DURATION_MS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceXs)
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceS),
    ) {
        repeat(PLACEHOLDER_COUNT) {
            ImagePlaceholder(modifier = Modifier.graphicsLayer { alpha = pulse })
        }
    }
}

/** Thumbnail-sized tile with the app icon; shown while images load and behind images being decoded. */
@Composable
fun ImagePlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(Dimens.thumbnailSize)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_launcher_monochrome),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = PLACEHOLDER_ICON_ALPHA),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun StoreImagesFailed(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
        Text(
            text = stringResource(R.string.gallery_load_failed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = onRetry) {
            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Text(text = stringResource(R.string.common_retry), modifier = Modifier.padding(start = Dimens.spaceS))
        }
    }
}

private const val PLACEHOLDER_COUNT = 2
private const val PULSE_MIN_ALPHA = 0.4f
private const val PULSE_DURATION_MS = 800
private const val PLACEHOLDER_ICON_ALPHA = 0.6f

@Preview(showBackground = true)
@Composable
private fun StoreImagesLoadingPreview() {
    PreviewWrapper {
        StoreImagesContent(StoreImagesUi.Loading, articleName = "Bottled water 1.5 l", onRetry = {}, modifier = Modifier.padding(Dimens.spaceL))
    }
}

@Preview(showBackground = true)
@Composable
private fun StoreImagesFailedPreview() {
    PreviewWrapper {
        StoreImagesContent(StoreImagesUi.Failed, articleName = "Bottled water 1.5 l", onRetry = {}, modifier = Modifier.padding(Dimens.spaceL))
    }
}
