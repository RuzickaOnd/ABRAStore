package eu.demo.abrastore.feature.auth.domain

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.session.domain.Session
import eu.demo.abrastore.core.session.domain.SessionRepository

enum class LoginField { ServerUrl, Username, Password }

sealed interface LoginResult {
    data class Success(val session: Session) : LoginResult
    data class InvalidInput(val fields: Set<LoginField>) : LoginResult
    data class Failure(val error: DataError) : LoginResult

    /** The hidden ABRA credentials were entered: show the celebration screen, no API call, no session. */
    data object EasterEgg : LoginResult
}

/** Validates and normalizes the login form, then verifies the credentials against the API. */
class LoginUseCase(private val sessionRepository: SessionRepository) {

    suspend operator fun invoke(serverUrl: String, username: String, password: String): LoginResult {
        if (isEasterEgg(username, password)) return LoginResult.EasterEgg

        val normalizedUrl = normalizeServerUrl(serverUrl)
        val invalid = buildSet {
            if (!isValidServerUrl(normalizedUrl)) add(LoginField.ServerUrl)
            if (username.isBlank()) add(LoginField.Username)
            if (password.isEmpty()) add(LoginField.Password)
        }
        if (invalid.isNotEmpty()) return LoginResult.InvalidInput(invalid)

        return when (val result = sessionRepository.login(normalizedUrl, username.trim(), password)) {
            is AppResult.Success -> LoginResult.Success(result.data)
            is AppResult.Failure -> LoginResult.Failure(result.error)
        }
    }

    companion object {
        private const val EASTER_EGG_USERNAME = "abra"
        private const val EASTER_EGG_PASSWORD = "abra"

        /** Hidden feature from the assignment: username `abra` (any case) + password `abra`. */
        fun isEasterEgg(username: String, password: String): Boolean =
            username.trim().equals(EASTER_EGG_USERNAME, ignoreCase = true) && password == EASTER_EGG_PASSWORD

        /** Trims, removes trailing slashes and defaults to `http://` when no scheme is given. */
        fun normalizeServerUrl(raw: String): String {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isEmpty()) return trimmed
            return if ("://" in trimmed) trimmed else "http://$trimmed"
        }

        fun isValidServerUrl(url: String): Boolean {
            val scheme = url.substringBefore("://", missingDelimiterValue = "").lowercase()
            if (scheme != "http" && scheme != "https") return false
            val host = url.substringAfter("://").substringBefore('/').substringBefore(':')
            return host.isNotBlank() && url.none { it.isWhitespace() }
        }
    }
}
