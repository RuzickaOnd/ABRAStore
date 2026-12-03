package eu.demo.abrastore.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.feature.settings.domain.LanguageRepository
import eu.demo.abrastore.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val languageRepository: LanguageRepository,
    appVersion: String,
) : ViewModel() {

    val state: StateFlow<SettingsUiState>
        field = MutableStateFlow(SettingsUiState(language = languageRepository.current(), appVersion = appVersion))

    init {
        viewModelScope.launch {
            settingsRepository.themeMode.collect { mode -> state.update { it.copy(themeMode = mode) } }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectTheme -> viewModelScope.launch { settingsRepository.setThemeMode(intent.mode) }
            is SettingsIntent.SelectLanguage -> {
                state.update { it.copy(language = intent.language) }
                languageRepository.set(intent.language)
            }
        }
    }
}
