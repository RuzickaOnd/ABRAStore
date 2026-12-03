package eu.demo.abrastore.feature.storecard

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.picture.domain.StoreImage
import eu.demo.abrastore.feature.storecard.domain.BarcodeLookupResult
import eu.demo.abrastore.feature.storecard.domain.FindStoreCardByBarcodeUseCase
import eu.demo.abrastore.feature.storecard.domain.GetStoreCardDetailUseCase
import eu.demo.abrastore.feature.storecard.domain.SearchStoreCardsUseCase
import eu.demo.abrastore.feature.storecard.domain.StoreCardDetail
import eu.demo.abrastore.feature.storecard.domain.StoreStock
import eu.demo.abrastore.testutil.FakeImageRepository
import eu.demo.abrastore.testutil.FakeStoreCardRepository
import eu.demo.abrastore.testutil.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreCardUseCasesTest {

    private val repository = FakeStoreCardRepository()
    private val detail = StoreCardDetail(
        id = "1", code = "C", name = "N", shortName = null, ean = null, mainUnit = "ks", category = null,
        specification = null, note = null, vatRate = 21.0, units = emptyList(),
        stock = listOf(StoreStock("01", "A", 5.0), StoreStock("02", "B", 2.5)),
    )

    @Test
    fun `barcode is normalized and classified`() = runTest {
        val useCase = FindStoreCardByBarcodeUseCase(repository)

        assertEquals(AppResult.Success(BarcodeLookupResult.NotFound("123")), useCase(" 123\r\n"))
        assertEquals(listOf("123"), repository.barcodeQueries)

        repository.barcodeResult = AppResult.Success(listOf(TestData.card))
        assertEquals(AppResult.Success(BarcodeLookupResult.Found(TestData.card)), useCase("8590000000015"))

        repository.barcodeResult = AppResult.Success(listOf(TestData.card, TestData.card2))
        assertTrue((useCase("01") as AppResult.Success).data is BarcodeLookupResult.Multiple)
    }

    @Test
    fun `search ignores too short queries`() = runTest {
        val useCase = SearchStoreCardsUseCase(repository)

        assertEquals(AppResult.Success(emptyList<Any>()), useCase(" a "))
        assertTrue(repository.searchQueries.isEmpty())

        useCase("  balená   voda ")
        assertEquals(listOf("balená voda"), repository.searchQueries)
    }

    @Test
    fun `detail combines images and tolerates image failure`() = runTest {
        val images = FakeImageRepository(AppResult.Success(listOf(StoreImage("P", byteArrayOf(1)))))
        repository.detailResult = AppResult.Success(detail)
        val useCase = GetStoreCardDetailUseCase(repository, images)

        val ok = (useCase("1") as AppResult.Success).data
        assertEquals(1, ok.images.size)
        assertEquals(7.5, ok.detail.totalQuantity, 0.0)

        images.result = AppResult.Failure(DataError.Timeout)
        val partial = (useCase("1") as AppResult.Success).data
        assertEquals(false, partial.imagesLoaded)

        repository.detailResult = AppResult.Failure(DataError.NotFound)
        assertEquals(AppResult.Failure(DataError.NotFound), useCase("1"))
    }
}
