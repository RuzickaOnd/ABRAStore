package eu.demo.abrastore

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.demo.abrastore.core.designsystem.theme.AbraStoreTheme
import eu.demo.abrastore.feature.settings.domain.ThemeMode
import eu.demo.abrastore.navigation.AppNavigation
import eu.demo.abrastore.navigation.HomeKey
import eu.demo.abrastore.navigation.LoginKey
import org.koin.androidx.viewmodel.ext.android.viewModel

/** AppCompatActivity is required for the per-app language backport (AppCompatDelegate) below Android 13. */
class MainActivity : AppCompatActivity() {

    private val appViewModel: AppViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !appViewModel.state.value.isReady }
        enableEdgeToEdge()

        setContent {
            val state by appViewModel.state.collectAsStateWithLifecycle()
            val darkTheme = when (state.themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            AbraStoreTheme(darkTheme = darkTheme) {
                if (state.isReady) {
                    // Start key is decided once; later navigation is driven by the back stack itself.
                    val startKey = remember { if (state.isLoggedIn) HomeKey else LoginKey }
                    AppNavigation(startKey = startKey)
                }
            }
        }
    }
}
