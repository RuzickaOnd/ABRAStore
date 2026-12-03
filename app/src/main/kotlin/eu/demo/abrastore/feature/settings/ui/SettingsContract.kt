package eu.demo.abrastore.feature.settings.ui

import eu.demo.abrastore.feature.settings.domain.AppLanguage
import eu.demo.abrastore.feature.settings.domain.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.System,
    val language: AppLanguage = AppLanguage.System,
    val appVersion: String = "",
)

sealed interface SettingsIntent {
    data class SelectTheme(val mode: ThemeMode) : SettingsIntent
    data class SelectLanguage(val language: AppLanguage) : SettingsIntent
}
