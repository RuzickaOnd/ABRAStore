package eu.demo.abrastore.feature.auth.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.session.domain.SessionRepository
import eu.demo.abrastore.core.ui.UiText
import eu.demo.abrastore.core.ui.toErrorUi
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.R
import eu.demo.abrastore.feature.auth.domain.LoginResult
import eu.demo.abrastore.feature.auth.domain.LoginUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(SavedStateHandleSaveableApi::class)
class LoginViewModel(
    private val login: LoginUseCase,
    private val sessionRepository: SessionRepository,
    private val defaultServerUrl: String,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** Server URL and username survive process death; the password intentionally does not. */
    val serverUrl: TextFieldState by savedStateHandle.saveable(saver = TextFieldState.Saver) { TextFieldState() }
    val username: TextFieldState by savedStateHandle.saveable(saver = TextFieldState.Saver) { TextFieldState() }
    val password: TextFieldState = TextFieldState()

    val state: StateFlow<LoginUiState>
        field = MutableStateFlow(LoginUiState())

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val defaults = sessionRepository.loginDefaults()
            if (serverUrl.text.isEmpty()) serverUrl.setTextAndPlaceCursorAtEnd(defaults.serverUrl)
            if (username.text.isEmpty()) username.setTextAndPlaceCursorAtEnd(defaults.username)
            if (password.text.isEmpty()) password.setTextAndPlaceCursorAtEnd(defaults.password)
        }
    }

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            LoginIntent.Submit -> submit()
            LoginIntent.DismissError -> state.update { it.copy(error = null) }
            LoginIntent.ResetServerUrl -> serverUrl.setTextAndPlaceCursorAtEnd(defaultServerUrl)
        }
    }

    private fun submit() {
        if (state.value.isLoading) return
        state.update { it.copy(isLoading = true, error = null, invalidFields = emptySet()) }
        viewModelScope.launch {
            val result = login(
                serverUrl = serverUrl.text.toString(),
                username = username.text.toString(),
                password = password.text.toString(),
            )
            when (result) {
                is LoginResult.Success -> {
                    state.update { it.copy(isLoading = false) }
                    password.clearText()
                    _effects.send(LoginEffect.LoggedIn)
                }
                LoginResult.EasterEgg -> {
                    state.update { it.copy(isLoading = false) }
                    password.clearText()
                    _effects.send(LoginEffect.ShowEasterEgg)
                }
                is LoginResult.InvalidInput -> state.update {
                    it.copy(isLoading = false, invalidFields = result.fields)
                }
                is LoginResult.Failure -> state.update {
                    it.copy(isLoading = false, error = result.error.toLoginMessage())
                }
            }
        }
    }

    private fun TextFieldState.clearText() = setTextAndPlaceCursorAtEnd("")

    private fun DataError.toLoginMessage(): UiText = when (this) {
        DataError.Unauthorized -> uiText(R.string.login_error_invalid_credentials)
        DataError.NotFound -> uiText(R.string.login_error_connection_not_found)
        else -> toErrorUi().message
    }
}
