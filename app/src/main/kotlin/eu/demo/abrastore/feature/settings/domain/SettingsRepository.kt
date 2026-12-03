package eu.demo.abrastore.feature.settings.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}

/** Per-app language (Android 13+ system setting, AppCompat backport below). */
interface LanguageRepository {
    fun current(): AppLanguage
    fun set(language: AppLanguage)
}
