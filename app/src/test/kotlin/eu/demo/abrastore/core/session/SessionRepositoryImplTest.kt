package eu.demo.abrastore.core.session

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.network.AbraInterceptor
import eu.demo.abrastore.core.network.ConnectionHolder
import eu.demo.abrastore.core.network.NetworkFactory
import eu.demo.abrastore.core.network.PingApi
import eu.demo.abrastore.core.session.data.CredentialCipher
import eu.demo.abrastore.core.session.data.LoginDefaultsConfig
import eu.demo.abrastore.core.session.domain.LoginDefaults
import eu.demo.abrastore.core.session.data.SessionLocalDataSource
import eu.demo.abrastore.core.session.data.SessionRepositoryImpl
import eu.demo.abrastore.testutil.TestDispatcherProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Credentials
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SessionRepositoryImplTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val server = MockWebServer()

    /** Reversible fake (XOR) — the real Tink/Keystore cipher needs a device. */
    private val cipher = object : CredentialCipher {
        override fun encrypt(plaintext: ByteArray, associatedData: ByteArray) = plaintext.map { (it.toInt() xor 0x5A).toByte() }.toByteArray()
        override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray) = encrypt(ciphertext, associatedData)
    }

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.close()

    private fun TestScope.repository(
        holder: ConnectionHolder = ConnectionHolder(),
        defaults: LoginDefaultsConfig = LoginDefaultsConfig("http://default/DEMO", "", ""),
    ): Pair<SessionRepositoryImpl, SessionLocalDataSource> {
        val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) { tmp.newFile("session.preferences_pb").also { it.delete() } }
        val local = SessionLocalDataSource(dataStore)
        val json = NetworkFactory.json()
        val retrofit = NetworkFactory.retrofit(NetworkFactory.okHttpClient(AbraInterceptor(holder)), json)
        val repo = SessionRepositoryImpl(
            pingApi = retrofit.create(PingApi::class.java),
            local = local,
            cipher = cipher,
            holder = holder,
            json = json,
            dispatchers = TestDispatcherProvider(Dispatchers.Unconfined),
            defaults = defaults,
        )
        return repo to local
    }

    @Test
    fun `successful login verifies credentials and stores the encrypted session`() = runTest {
        server.enqueue(MockResponse.Builder().body("""[{"id":"SDDEF00000"}]""").build())
        val holder = ConnectionHolder()
        val (repo, local) = repository(holder)
        val url = server.url("/DEMO/").toString()

        val result = repo.login(url, "hiring2", "secret")

        val session = (result as AppResult.Success).data
        assertEquals("hiring2", session.username)
        assertEquals(session, repo.session.value)
        assertEquals("hiring2", holder.current.value?.username)

        val request = server.takeRequest()
        assertEquals("/DEMO/pmstates", request.url.encodedPath)
        assertEquals(Credentials.basic("hiring2", "secret"), request.headers["Authorization"])

        val stored = local.read()
        assertNotEquals("secret", stored?.encryptedPassword)
        assertEquals(session.serverUrl, repo.loginDefaults().serverUrl)
    }

    @Test
    fun `wrong credentials do not create a session`() = runTest {
        server.enqueue(MockResponse.Builder().code(401).build())
        val (repo, local) = repository()

        val result = repo.login(server.url("/DEMO").toString(), "hiring2", "bad")

        assertEquals(AppResult.Failure(DataError.Unauthorized), result)
        assertNull(repo.session.value)
        assertNull(local.read())
    }

    @Test
    fun `invalid url is rejected without a request`() = runTest {
        val (repo, _) = repository()

        assertEquals(AppResult.Failure(DataError.InvalidServerUrl), repo.login("not a url", "u", "p"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `restore decrypts the stored session and logout clears it`() = runTest {
        server.enqueue(MockResponse.Builder().body("[]").build())
        val holder = ConnectionHolder()
        val (repo, _) = repository(holder)
        repo.login(server.url("/DEMO").toString(), "hiring2", "secret")
        holder.set(null)

        val restored = repo.restore()

        assertEquals("hiring2", restored?.username)
        assertEquals("secret", holder.current.value?.password)

        repo.logout()
        assertNull(repo.session.value)
        assertNull(holder.current.value)
        assertNull(repo.restore())
    }

    @Test
    fun `debug prefill password is offered only for its own username`() = runTest {
        server.enqueue(MockResponse.Builder().body("""[{"id":"SDDEF00000"}]""").build())
        val (repo, _) = repository(defaults = LoginDefaultsConfig("http://default/DEMO", "hiring2", "demo-pass"))

        assertEquals(LoginDefaults("http://default/DEMO", "hiring2", "demo-pass"), repo.loginDefaults())

        // After another user signed in, that user is remembered but must not get the prefill password.
        val url = server.url("/DEMO/").toString()
        repo.login(url, "someone", "secret")
        repo.logout()
        val defaults = repo.loginDefaults()
        assertEquals("someone", defaults.username)
        assertEquals("", defaults.password)
    }
}
