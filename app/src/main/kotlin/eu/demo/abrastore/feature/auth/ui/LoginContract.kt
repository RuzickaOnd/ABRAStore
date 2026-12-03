package eu.demo.abrastore.feature.auth.ui

import eu.demo.abrastore.core.ui.UiText
import eu.demo.abrastore.feature.auth.domain.LoginField

data class LoginUiState(
    val isLoading: Boolean = false,
    val invalidFields: Set<LoginField> = emptySet(),
    val error: UiText? = null,
)

sealed interface LoginIntent {
    data object Submit : LoginIntent
    data object DismissError : LoginIntent
    data object ResetServerUrl : LoginIntent
}

sealed interface LoginEffect {
    data object LoggedIn : LoginEffect
    data object ShowEasterEgg : LoginEffect
}
