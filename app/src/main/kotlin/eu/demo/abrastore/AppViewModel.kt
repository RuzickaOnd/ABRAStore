package eu.demo.abrastore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.core.session.domain.SessionRepository
import eu.demo.abrastore.feature.settings.domain.SettingsRepository
import eu.demo.abrastore.feature.settings.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    /** False until the persisted session was restored (the splash screen stays visible meanwhile). */
    val isReady: Boolean = false,
    val isLoggedIn: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.System,
)

class AppViewModel(
    private val sessionRepository: SessionRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<AppUiState>
        field = MutableStateFlow(AppUiState())

    init {
        viewModelScope.launch {
            val session = sessionRepository.restore()
            state.update { it.copy(isReady = true, isLoggedIn = session != null) }
        }
        viewModelScope.launch {
            settingsRepository.themeMode.collect { mode -> state.update { it.copy(themeMode = mode) } }
        }
    }
}
