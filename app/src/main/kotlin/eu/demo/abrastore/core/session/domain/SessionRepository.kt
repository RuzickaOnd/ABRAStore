package eu.demo.abrastore.core.session.domain

import eu.demo.abrastore.core.common.AppResult
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    /** Current session, null when logged out. */
    val session: StateFlow<Session?>

    /** Restores a persisted session (e.g. after process death). Returns null when there is none. */
    suspend fun restore(): Session?

    /** Verifies the credentials against the API and persists the session on success. */
    suspend fun login(serverUrl: String, username: String, password: String): AppResult<Session>

    /** Clears the session and the stored (encrypted) password. */
    suspend fun logout()

    suspend fun loginDefaults(): LoginDefaults
}
