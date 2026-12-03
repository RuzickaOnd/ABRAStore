package eu.demo.abrastore.core.designsystem.component

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

// No preview: no UI, only reads the window size class.
/** True for medium and wider windows (≥ 600 dp): tablets, unfolded foldables, landscape, desktop windows. */
@Composable
fun isWideWindow(): Boolean =
    currentWindowAdaptiveInfoV2().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
