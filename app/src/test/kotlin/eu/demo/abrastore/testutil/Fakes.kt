package eu.demo.abrastore.testutil

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.picture.domain.StoreCardImageRepository
import eu.demo.abrastore.core.picture.domain.StoreImage
import eu.demo.abrastore.core.session.domain.LoginDefaults
import eu.demo.abrastore.core.session.domain.Session
import eu.demo.abrastore.core.session.domain.SessionRepository
import eu.demo.abrastore.feature.receipt.domain.ReceiptRepository
import eu.demo.abrastore.feature.receipt.domain.ReceiptRow
import eu.demo.abrastore.feature.receipt.domain.ReceiptSummary
import eu.demo.abrastore.feature.settings.domain.AppLanguage
import eu.demo.abrastore.feature.settings.domain.LanguageRepository
import eu.demo.abrastore.feature.settings.domain.SettingsRepository
import eu.demo.abrastore.feature.settings.domain.ThemeMode
import eu.demo.abrastore.feature.storecard.domain.StoreCardDetail
import eu.demo.abrastore.feature.storecard.domain.StoreCardRepository
import eu.demo.abrastore.feature.storecard.domain.StoreCardSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSessionRepository(
    var loginResult: AppResult<Session> = AppResult.Success(Session("http://server/DEMO", "user")),
    var defaults: LoginDefaults = LoginDefaults("http://server/DEMO", "", ""),
) : SessionRepository {
    override val session: StateFlow<Session?>
        field = MutableStateFlow<Session?>(null)

    val loginCalls = mutableListOf<Triple<String, String, String>>()
    var logoutCalls = 0

    override suspend fun restore(): Session? = session.value

    override suspend fun login(serverUrl: String, username: String, password: String): AppResult<Session> {
        loginCalls += Triple(serverUrl, username, password)
        return loginResult.also { if (it is AppResult.Success) session.value = it.data }
    }

    override suspend fun logout() {
        logoutCalls++
        session.value = null
    }

    override suspend fun loginDefaults(): LoginDefaults = defaults

    fun setSession(value: Session?) {
        session.value = value
    }
}

class FakeReceiptRepository(
    var receipts: AppResult<List<ReceiptSummary>> = AppResult.Success(emptyList()),
    var firstRow: AppResult<ReceiptRow?> = AppResult.Success(null),
) : ReceiptRepository {
    var listCalls = 0
    override suspend fun getReceiptsToBeStocked(): AppResult<List<ReceiptSummary>> {
        listCalls++
        return receipts
    }

    override suspend fun getFirstRow(receiptId: String): AppResult<ReceiptRow?> = firstRow
}

class FakeImageRepository(
    var result: AppResult<List<StoreImage>> = AppResult.Success(emptyList()),
) : StoreCardImageRepository {
    val requested = mutableListOf<String>()
    override suspend fun getImages(storeCardId: String): AppResult<List<StoreImage>> {
        requested += storeCardId
        return result
    }
}

class FakeStoreCardRepository(
    var searchResult: AppResult<List<StoreCardSummary>> = AppResult.Success(emptyList()),
    var barcodeResult: AppResult<List<StoreCardSummary>> = AppResult.Success(emptyList()),
    var detailResult: AppResult<StoreCardDetail>? = null,
) : StoreCardRepository {
    val searchQueries = mutableListOf<String>()
    val barcodeQueries = mutableListOf<String>()

    override suspend fun search(query: String): AppResult<List<StoreCardSummary>> {
        searchQueries += query
        return searchResult
    }

    override suspend fun findByBarcode(code: String): AppResult<List<StoreCardSummary>> {
        barcodeQueries += code
        return barcodeResult
    }

    override suspend fun getDetail(storeCardId: String): AppResult<StoreCardDetail> =
        detailResult ?: error("detailResult not set")
}

class FakeSettingsRepository : SettingsRepository {
    override val themeMode: Flow<ThemeMode>
        field = MutableStateFlow(ThemeMode.System)

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeMode.value = mode
    }
}

class FakeLanguageRepository(var language: AppLanguage = AppLanguage.System) : LanguageRepository {
    override fun current(): AppLanguage = language
    override fun set(language: AppLanguage) {
        this.language = language
    }
}

object TestData {
    val receipt = ReceiptSummary("4834000101", "PR-8/2025", null, "ABRA Software a.s.")
    val row = ReceiptRow("B7Y3000101", "01", "Hlavní sklad", "1OF0000101", "2023VODA01", "Balená voda 1,5 l", 25.0, "ks")
    val card = StoreCardSummary("1OF0000101", "2023VODA01", "Balená voda 1,5 l", "8590000000015", "ks")
    val card2 = StoreCardSummary("2100000101", "01", "Panasonic TV", "123698776559", "ks")
}
