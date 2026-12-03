@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.settings

import eu.demo.abrastore.feature.settings.domain.AppLanguage
import eu.demo.abrastore.feature.settings.domain.ThemeMode
import eu.demo.abrastore.feature.settings.ui.SettingsIntent
import eu.demo.abrastore.feature.settings.ui.SettingsViewModel
import eu.demo.abrastore.testutil.FakeLanguageRepository
import eu.demo.abrastore.testutil.FakeSettingsRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val language = FakeLanguageRepository(AppLanguage.Czech)

    @Test
    fun `initial state reflects stored settings`() = runTest(mainRule.dispatcher) {
        val vm = SettingsViewModel(settings, language, "1.0.0")
        advanceUntilIdle()

        assertEquals(AppLanguage.Czech, vm.state.value.language)
        assertEquals(ThemeMode.System, vm.state.value.themeMode)
        assertEquals("1.0.0", vm.state.value.appVersion)
    }

    @Test
    fun `selecting theme and language persists them`() = runTest(mainRule.dispatcher) {
        val vm = SettingsViewModel(settings, language, "1.0.0")

        vm.onIntent(SettingsIntent.SelectTheme(ThemeMode.Dark))
        vm.onIntent(SettingsIntent.SelectLanguage(AppLanguage.English))
        advanceUntilIdle()

        assertEquals(ThemeMode.Dark, vm.state.value.themeMode)
        assertEquals(AppLanguage.English, vm.state.value.language)
        assertEquals(AppLanguage.English, language.language)
    }
}
