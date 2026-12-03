@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.receipt

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.feature.receipt.ui.list.ReceiptListContent
import eu.demo.abrastore.feature.receipt.ui.list.ReceiptListEffect
import eu.demo.abrastore.feature.receipt.ui.list.ReceiptListIntent
import eu.demo.abrastore.feature.receipt.ui.list.ReceiptListViewModel
import eu.demo.abrastore.testutil.FakeReceiptRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import eu.demo.abrastore.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReceiptListViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeReceiptRepository()

    @Test
    fun `starts loading and shows receipts`() = runTest(mainRule.dispatcher) {
        repository.receipts = AppResult.Success(listOf(TestData.receipt))
        val vm = ReceiptListViewModel(repository)
        assertEquals(ReceiptListContent.Loading, vm.state.value.content)

        advanceUntilIdle()

        assertEquals(ReceiptListContent.Loaded(listOf(TestData.receipt)), vm.state.value.content)
    }

    @Test
    fun `empty result shows empty state`() = runTest(mainRule.dispatcher) {
        val vm = ReceiptListViewModel(repository)
        advanceUntilIdle()

        assertEquals(ReceiptListContent.Empty, vm.state.value.content)
    }

    @Test
    fun `network error shows offline error and retry reloads`() = runTest(mainRule.dispatcher) {
        repository.receipts = AppResult.Failure(DataError.Network)
        val vm = ReceiptListViewModel(repository)
        advanceUntilIdle()

        val error = vm.state.value.content as ReceiptListContent.Error
        assertTrue(error.error.isOffline)

        repository.receipts = AppResult.Success(listOf(TestData.receipt))
        vm.onIntent(ReceiptListIntent.Retry)
        advanceUntilIdle()

        assertEquals(ReceiptListContent.Loaded(listOf(TestData.receipt)), vm.state.value.content)
        assertEquals(2, repository.listCalls)
    }

    @Test
    fun `failed refresh keeps data and emits a message`() = runTest(mainRule.dispatcher) {
        repository.receipts = AppResult.Success(listOf(TestData.receipt))
        val vm = ReceiptListViewModel(repository)
        advanceUntilIdle()

        repository.receipts = AppResult.Failure(DataError.Timeout)
        vm.onIntent(ReceiptListIntent.Refresh)
        advanceUntilIdle()

        assertEquals(ReceiptListContent.Loaded(listOf(TestData.receipt)), vm.state.value.content)
        assertFalse(vm.state.value.isRefreshing)
        assertTrue(vm.effects.first() is ReceiptListEffect.ShowMessage)
    }
}
