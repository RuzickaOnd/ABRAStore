package eu.demo.abrastore.core.designsystem.preview

import android.content.res.Configuration
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import eu.demo.abrastore.core.designsystem.theme.AbraStoreTheme

/** Multi-preview for screens: light, dark, Czech locale and 200 % font scale. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Czech", showBackground = true, locale = "cs")
@Preview(name = "Font 200 %", showBackground = true, fontScale = 2f)
annotation class AppPreviews

/** Landscape / tablet-sized preview for adaptive layouts. */
@Preview(name = "Landscape", showBackground = true, widthDp = 891, heightDp = 411)
annotation class LandscapePreview

/** Shared preview wrapper: app theme without dynamic color so previews are deterministic. */
@Composable
fun PreviewWrapper(content: @Composable () -> Unit) {
    AbraStoreTheme(dynamicColor = false) {
        Surface(content = content)
    }
}
