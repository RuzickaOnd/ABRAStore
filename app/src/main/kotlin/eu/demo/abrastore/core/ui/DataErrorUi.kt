package eu.demo.abrastore.core.ui

import eu.demo.abrastore.R
import eu.demo.abrastore.core.common.DataError

/** Presentation of a [DataError]: localized message + whether it is a connectivity problem. */
data class ErrorUi(
    val message: UiText,
    val isOffline: Boolean,
)

fun DataError.toErrorUi(): ErrorUi = when (this) {
    DataError.Network -> ErrorUi(uiText(R.string.error_network), isOffline = true)
    DataError.Timeout -> ErrorUi(uiText(R.string.error_timeout), isOffline = true)
    DataError.Unauthorized -> ErrorUi(uiText(R.string.error_unauthorized), isOffline = false)
    DataError.NotFound -> ErrorUi(uiText(R.string.error_not_found), isOffline = false)
    DataError.InvalidServerUrl -> ErrorUi(uiText(R.string.error_invalid_server_url), isOffline = false)
    DataError.CleartextNotPermitted -> ErrorUi(uiText(R.string.error_cleartext_not_permitted), isOffline = false)
    DataError.Serialization -> ErrorUi(uiText(R.string.error_serialization), isOffline = false)
    is DataError.Server -> ErrorUi(
        message = if (message.isNullOrBlank()) {
            uiText(R.string.error_server_code, code)
        } else {
            uiText(R.string.error_server_message, code, message)
        },
        isOffline = false,
    )
    DataError.Unknown -> ErrorUi(uiText(R.string.error_unknown), isOffline = false)
}
