package eu.demo.abrastore.feature.easteregg.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.Confetti
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.LandscapePreview
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.designsystem.theme.EasterEggBackground
import org.koin.androidx.compose.koinViewModel

@Composable
fun EasterEggRoute(
    onFinished: () -> Unit,
    viewModel: EasterEggViewModel = koinViewModel(),
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    EasterEggEffect.Finished -> onFinished()
                }
            }
        }
    }
    LightSystemBars()
    EasterEggScreen()
}

/** White ABRA logo screen with confetti. */
@Composable
fun EasterEggScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EasterEggBackground),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.easter_egg_abra_logo),
            contentDescription = stringResource(R.string.easter_egg_logo_description),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .safeDrawingPadding()
                .padding(Dimens.spaceXxl)
                .widthIn(max = Dimens.logoMaxWidth)
                .fillMaxWidth(),
        )
        Confetti(modifier = Modifier.fillMaxSize())
    }
}

/** The screen is always white, so the status/navigation bar icons must be dark even in dark theme. */
@Composable
private fun LightSystemBars() {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val previousStatus = controller.isAppearanceLightStatusBars
        val previousNavigation = controller.isAppearanceLightNavigationBars
        controller.isAppearanceLightStatusBars = true
        controller.isAppearanceLightNavigationBars = true
        onDispose {
            controller.isAppearanceLightStatusBars = previousStatus
            controller.isAppearanceLightNavigationBars = previousNavigation
        }
    }
}

@AppPreviews
@Composable
private fun EasterEggScreenPreview() {
    EasterEggScreen()
}

@LandscapePreview
@Composable
private fun EasterEggScreenLandscapePreview() {
    EasterEggScreen()
}

@Preview(name = "Font 200 %", fontScale = 2f)
@Composable
private fun EasterEggScreenFontScalePreview() {
    EasterEggScreen()
}
