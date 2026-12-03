package eu.demo.abrastore.feature.receipt

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.network.AbraInterceptor
import eu.demo.abrastore.core.network.ConnectionConfig
import eu.demo.abrastore.core.network.ConnectionHolder
import eu.demo.abrastore.core.network.NetworkFactory
import eu.demo.abrastore.feature.receipt.data.ReceiptRepositoryImpl
import eu.demo.abrastore.feature.receipt.data.remote.ReceiptApi
import eu.demo.abrastore.testutil.TestDispatcherProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Credentials
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import kotlin.time.Instant

class ReceiptRepositoryImplTest {

    private val server = MockWebServer()
    private lateinit var repository: ReceiptRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val holder = ConnectionHolder().apply {
            set(ConnectionConfig(server.url("/DEMO"), "hiring2", "pass"))
        }
        val json = NetworkFactory.json()
        val retrofit = NetworkFactory.retrofit(NetworkFactory.okHttpClient(AbraInterceptor(holder)), json)
        repository = ReceiptRepositoryImpl(retrofit.create(ReceiptApi::class.java), json, TestDispatcherProvider(Dispatchers.Unconfined))
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `loads receipts to be stocked with filter and basic auth`() = runTest {
        server.enqueue(
            MockResponse.Builder().body(
                """[{"id":"4834000101","displayname":"PR-8\/2025","createdat${'$'}date":"2026-11-27T11:21:04.041Z","firm_id.name":"ABRA Software a.s."}]""",
            ).build(),
        )

        val result = repository.getReceiptsToBeStocked() as AppResult.Success

        val receipt = result.data.single()
        assertEquals("PR-8/2025", receipt.number)
        assertEquals("ABRA Software a.s.", receipt.firmName)
        assertEquals(Instant.parse("2026-11-27T11:21:04.041Z"), receipt.createdAt)

        val request = server.takeRequest()
        assertEquals("/DEMO/receiptcards", request.url.encodedPath)
        assertEquals("pmstate_id eq '1200000101'", request.url.queryParameter("where"))
        assertEquals(Credentials.basic("hiring2", "pass"), request.headers["Authorization"])
    }

    @Test
    fun `first row maps store, article and quantity`() = runTest {
        server.enqueue(
            MockResponse.Builder().body(
                """[{"id":"B7Y3000101","posindex":1,"quantity":25,"qunit":"ks","store_id.code":"01","store_id.name":"Hlavní sklad","storecard_id":"1OF0000101","storecard_id.code":"2023VODA01","storecard_id.name":"Balená voda 1,5 l"}]""",
            ).build(),
        )

        val row = (repository.getFirstRow("4834000101") as AppResult.Success).data

        assertEquals("Hlavní sklad", row?.storeName)
        assertEquals("2023VODA01", row?.articleCode)
        assertEquals(25.0, row?.quantity ?: 0.0, 0.0)
        assertEquals("/DEMO/receiptcards/4834000101/rows", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `no rows returns null`() = runTest {
        server.enqueue(MockResponse.Builder().body("[]").build())

        assertNull((repository.getFirstRow("X") as AppResult.Success).data)
    }

    @Test
    fun `http errors are mapped to DataError`() = runTest {
        server.enqueue(MockResponse.Builder().code(401).body("{}").build())
        assertEquals(AppResult.Failure(DataError.Unauthorized), repository.getReceiptsToBeStocked())

        server.enqueue(
            MockResponse.Builder().code(400)
                .body("""{"title":"Chyba","description":"Neznámá položka"}""").build(),
        )
        assertEquals(AppResult.Failure(DataError.Server(400, "Neznámá položka")), repository.getReceiptsToBeStocked())

        server.enqueue(MockResponse.Builder().body("not json").build())
        assertEquals(AppResult.Failure(DataError.Serialization), repository.getReceiptsToBeStocked())
    }

    @Test
    fun `unreachable server is a network error`() = runTest {
        server.close()
        assertEquals(AppResult.Failure(DataError.Network), repository.getReceiptsToBeStocked())
    }
}
