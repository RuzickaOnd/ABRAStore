package eu.demo.abrastore.core.session.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

/** Persisted session. The password is stored only as Tink ciphertext (Base64). */
data class StoredSession(
    val serverUrl: String,
    val username: String,
    val encryptedPassword: String,
)

data class LastLogin(val serverUrl: String?, val username: String?)

class SessionLocalDataSource(private val dataStore: DataStore<Preferences>) {

    suspend fun read(): StoredSession? {
        val prefs = dataStore.data.first()
        val url = prefs[SERVER_URL] ?: return null
        val user = prefs[USERNAME] ?: return null
        val password = prefs[ENCRYPTED_PASSWORD] ?: return null
        return StoredSession(url, user, password)
    }

    suspend fun lastLogin(): LastLogin {
        val prefs = dataStore.data.first()
        return LastLogin(prefs[LAST_SERVER_URL], prefs[LAST_USERNAME])
    }

    suspend fun save(session: StoredSession) {
        dataStore.edit {
            it[SERVER_URL] = session.serverUrl
            it[USERNAME] = session.username
            it[ENCRYPTED_PASSWORD] = session.encryptedPassword
            it[LAST_SERVER_URL] = session.serverUrl
            it[LAST_USERNAME] = session.username
        }
    }

    /** Removes the active session but keeps the last server URL and username for convenience. */
    suspend fun clear() {
        dataStore.edit {
            it.remove(SERVER_URL)
            it.remove(USERNAME)
            it.remove(ENCRYPTED_PASSWORD)
        }
    }

    private companion object {
        val SERVER_URL = stringPreferencesKey("server_url")
        val USERNAME = stringPreferencesKey("username")
        val ENCRYPTED_PASSWORD = stringPreferencesKey("encrypted_password")
        val LAST_SERVER_URL = stringPreferencesKey("last_server_url")
        val LAST_USERNAME = stringPreferencesKey("last_username")
    }
}
