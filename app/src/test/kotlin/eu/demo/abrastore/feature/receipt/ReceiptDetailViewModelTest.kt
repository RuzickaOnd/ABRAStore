@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.receipt

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.designsystem.component.StoreImagesUi
import eu.demo.abrastore.core.picture.domain.StoreCardImageRepository
import eu.demo.abrastore.core.picture.domain.StoreImage
import eu.demo.abrastore.feature.receipt.ui.detail.ReceiptDetailContent
import eu.demo.abrastore.feature.receipt.ui.detail.ReceiptDetailIntent
import eu.demo.abrastore.feature.receipt.ui.detail.ReceiptDetailViewModel
import eu.demo.abrastore.testutil.FakeImageRepository
import eu.demo.abrastore.testutil.FakeReceiptRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import eu.demo.abrastore.testutil.TestData
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReceiptDetailViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val receipts = FakeReceiptRepository()
    private val images = FakeImageRepository()
    private fun viewModel(imageRepository: StoreCardImageRepository = images) =
        ReceiptDetailViewModel("R1", "PR-8/2025", receipts, imageRepository)

    @Test
    fun `row is shown before the images finish loading`() = runTest(mainRule.dispatcher) {
        val image = StoreImage("P1", byteArrayOf(1, 2, 3))
        val gate = CompletableDeferred<AppResult<List<StoreImage>>>()
        val slowImages = object : StoreCardImageRepository {
            override suspend fun getImages(storeCardId: String) = gate.await()
        }
        receipts.firstRow = AppResult.Success(TestData.row)

        val vm = viewModel(slowImages)
        runCurrent()

        assertEquals("PR-8/2025", vm.state.value.receiptNumber)
        assertEquals(ReceiptDetailContent.Loaded(TestData.row, StoreImagesUi.Loading), vm.state.value.content)

        gate.complete(AppResult.Success(listOf(image)))
        advanceUntilIdle()
        assertEquals(ReceiptDetailContent.Loaded(TestData.row, StoreImagesUi.Loaded(listOf(image))), vm.state.value.content)
    }

    @Test
    fun `image failure keeps the row and images can be retried`() = runTest(mainRule.dispatcher) {
        receipts.firstRow = AppResult.Success(TestData.row)
        images.result = AppResult.Failure(DataError.Network)

        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(ReceiptDetailContent.Loaded(TestData.row, StoreImagesUi.Failed), vm.state.value.content)

        images.result = AppResult.Success(emptyList())
        vm.onIntent(ReceiptDetailIntent.RetryImages)
        advanceUntilIdle()

        assertEquals(ReceiptDetailContent.Loaded(TestData.row, StoreImagesUi.Loaded(emptyList())), vm.state.value.content)
        assertEquals(listOf("1OF0000101", "1OF0000101"), images.requested)
    }

    @Test
    fun `row without store card has no images to load`() = runTest(mainRule.dispatcher) {
        receipts.firstRow = AppResult.Success(TestData.row.copy(storeCardId = null))

        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(StoreImagesUi.Loaded(emptyList()), (vm.state.value.content as ReceiptDetailContent.Loaded).images)
        assertTrue(images.requested.isEmpty())
    }

    @Test
    fun `receipt without rows is empty and errors are mapped`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        assertEquals(ReceiptDetailContent.Empty, vm.state.value.content)

        receipts.firstRow = AppResult.Failure(DataError.Unauthorized)
        val failing = viewModel()
        advanceUntilIdle()
        assertTrue(failing.state.value.content is ReceiptDetailContent.Error)
    }
}
