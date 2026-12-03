package eu.demo.abrastore.feature.settings

import eu.demo.abrastore.BuildConfig
import eu.demo.abrastore.core.di.SETTINGS_DATASTORE
import eu.demo.abrastore.feature.settings.data.AppCompatLanguageRepository
import eu.demo.abrastore.feature.settings.data.SettingsRepositoryImpl
import eu.demo.abrastore.feature.settings.domain.LanguageRepository
import eu.demo.abrastore.feature.settings.domain.SettingsRepository
import eu.demo.abrastore.feature.settings.ui.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val settingsModule = module {
    single<SettingsRepository> { SettingsRepositoryImpl(get(SETTINGS_DATASTORE)) }
    single<LanguageRepository> { AppCompatLanguageRepository() }
    viewModel {
        SettingsViewModel(
            settingsRepository = get(),
            languageRepository = get(),
            appVersion = BuildConfig.VERSION_NAME,
        )
    }
}
