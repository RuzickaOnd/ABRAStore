package eu.demo.abrastore.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.core.session.domain.SessionRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    val state: StateFlow<HomeUiState>
        field = MutableStateFlow(HomeUiState())

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            sessionRepository.session.collect { session ->
                state.update {
                    it.copy(username = session?.username.orEmpty(), serverUrl = session?.serverUrl.orEmpty())
                }
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.RequestLogout -> state.update { it.copy(isLogoutDialogVisible = true) }
            HomeIntent.DismissLogout -> state.update { it.copy(isLogoutDialogVisible = false) }
            HomeIntent.ConfirmLogout -> viewModelScope.launch {
                state.update { it.copy(isLogoutDialogVisible = false) }
                sessionRepository.logout()
                _effects.send(HomeEffect.LoggedOut)
            }
        }
    }
}
