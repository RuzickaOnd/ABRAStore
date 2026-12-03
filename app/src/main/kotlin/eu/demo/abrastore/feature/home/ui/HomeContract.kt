package eu.demo.abrastore.feature.home.ui

data class HomeUiState(
    val username: String = "",
    val serverUrl: String = "",
    val isLogoutDialogVisible: Boolean = false,
)

sealed interface HomeIntent {
    data object RequestLogout : HomeIntent
    data object ConfirmLogout : HomeIntent
    data object DismissLogout : HomeIntent
}

sealed interface HomeEffect {
    data object LoggedOut : HomeEffect
}
