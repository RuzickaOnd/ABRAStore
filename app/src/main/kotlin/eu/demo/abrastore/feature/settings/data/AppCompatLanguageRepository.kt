package eu.demo.abrastore.feature.settings.data

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import eu.demo.abrastore.feature.settings.domain.AppLanguage
import eu.demo.abrastore.feature.settings.domain.LanguageRepository

/** Must be called on the main thread (AppCompatDelegate requirement). */
class AppCompatLanguageRepository : LanguageRepository {

    override fun current(): AppLanguage {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return AppLanguage.System
        val language = locales[0]?.language
        return AppLanguage.entries.firstOrNull { it.languageTag == language } ?: AppLanguage.System
    }

    override fun set(language: AppLanguage) {
        val locales = language.languageTag
            ?.let(LocaleListCompat::forLanguageTags)
            ?: LocaleListCompat.getEmptyLocaleList()
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
