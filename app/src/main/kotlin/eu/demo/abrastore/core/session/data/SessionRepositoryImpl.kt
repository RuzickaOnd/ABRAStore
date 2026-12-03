package eu.demo.abrastore.core.session.data

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.common.DispatcherProvider
import eu.demo.abrastore.core.network.ConnectionConfig
import eu.demo.abrastore.core.network.ConnectionHolder
import eu.demo.abrastore.core.network.PingApi
import eu.demo.abrastore.core.network.parseServerUrl
import eu.demo.abrastore.core.network.safeApiCall
import eu.demo.abrastore.core.session.domain.LoginDefaults
import eu.demo.abrastore.core.session.domain.Session
import eu.demo.abrastore.core.session.domain.SessionRepository
import eu.demo.abrastore.core.util.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException
import kotlin.io.encoding.Base64

/**
 * Static login form defaults (BuildConfig in the app, plain values in tests).
 *
 * [prefillUsername] / [prefillPassword] are a **DEBUG-ONLY** convenience (see D-012): they come from
 * `local.properties` in debug builds and are always empty in release builds.
 */
data class LoginDefaultsConfig(
    val defaultServerUrl: String,
    val prefillUsername: String,
    val prefillPassword: String,
)

class SessionRepositoryImpl(
    private val pingApi: PingApi,
    private val local: SessionLocalDataSource,
    private val cipher: CredentialCipher,
    private val holder: ConnectionHolder,
    private val json: Json,
    private val dispatchers: DispatcherProvider,
    private val defaults: LoginDefaultsConfig,
) : SessionRepository {

    override val session: StateFlow<Session?>
        field = MutableStateFlow<Session?>(null)

    override suspend fun restore(): Session? = withContext(dispatchers.io) {
        val stored = local.read() ?: return@withContext null
        val baseUrl = parseServerUrl(stored.serverUrl)
        val password = try {
            cipher.decrypt(Base64.decode(stored.encryptedPassword), associatedData(stored.serverUrl, stored.username))
                .decodeToString()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Keystore key lost (e.g. restored backup on a new device) → treat as logged out.
            AppLogger.w(TAG, "Stored session could not be decrypted", e)
            null
        }
        if (baseUrl == null || password == null) {
            local.clear()
            return@withContext null
        }
        holder.set(ConnectionConfig(baseUrl, stored.username, password))
        Session(stored.serverUrl, stored.username).also { session.value = it }
    }

    override suspend fun login(serverUrl: String, username: String, password: String): AppResult<Session> =
        withContext(dispatchers.io) {
            val baseUrl = parseServerUrl(serverUrl)
                ?: return@withContext AppResult.Failure(DataError.InvalidServerUrl)
            val normalizedUrl = baseUrl.toString().trimEnd('/')
            val config = ConnectionConfig(baseUrl, username, password)

            when (val result = safeApiCall(json) { pingApi.ping(config) }) {
                is AppResult.Failure -> result
                is AppResult.Success -> {
                    val encrypted = cipher.encrypt(password.encodeToByteArray(), associatedData(normalizedUrl, username))
                    local.save(StoredSession(normalizedUrl, username, Base64.encode(encrypted)))
                    holder.set(config)
                    AppResult.Success(Session(normalizedUrl, username).also { session.value = it })
                }
            }
        }

    override suspend fun logout() = withContext(dispatchers.io) {
        holder.set(null)
        local.clear()
        session.value = null
    }

    /**
     * Server URL and username: the last used ones, otherwise the configured defaults.
     * Password: never the stored (encrypted) one. Only the DEBUG-ONLY prefill password, and only when the
     * prefilled username belongs to it, so a different user never gets someone else's password.
     */
    override suspend fun loginDefaults(): LoginDefaults = withContext(dispatchers.io) {
        val last = local.lastLogin()
        val username = last.username ?: defaults.prefillUsername
        val prefillMatches = defaults.prefillUsername.isNotEmpty() && username == defaults.prefillUsername
        LoginDefaults(
            serverUrl = last.serverUrl ?: defaults.defaultServerUrl,
            username = username,
            password = if (prefillMatches) defaults.prefillPassword else "",
        )
    }

    private fun associatedData(serverUrl: String, username: String): ByteArray =
        "$serverUrl|$username".encodeToByteArray()

    private companion object {
        const val TAG = "SessionRepository"
    }
}
