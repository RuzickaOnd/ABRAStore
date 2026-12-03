@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.storecard

import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.feature.storecard.domain.FindStoreCardByBarcodeUseCase
import eu.demo.abrastore.feature.storecard.domain.SearchStoreCardsUseCase
import eu.demo.abrastore.feature.storecard.ui.search.StoreCardSearchContent
import eu.demo.abrastore.feature.storecard.ui.search.StoreCardSearchEffect
import eu.demo.abrastore.feature.storecard.ui.search.StoreCardSearchIntent
import eu.demo.abrastore.feature.storecard.ui.search.StoreCardSearchViewModel
import eu.demo.abrastore.testutil.FakeStoreCardRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import eu.demo.abrastore.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StoreCardSearchViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeStoreCardRepository()

    private fun viewModel(initialQuery: String? = null) = StoreCardSearchViewModel(
        initialQuery = initialQuery,
        search = SearchStoreCardsUseCase(repository),
        findByBarcode = FindStoreCardByBarcodeUseCase(repository),
        savedStateHandle = SavedStateHandle(),
    )

    private fun StoreCardSearchViewModel.type(text: String) {
        query.edit { replace(0, length, text) }
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun `typing searches after debounce`() = runTest(mainRule.dispatcher) {
        repository.searchResult = AppResult.Success(listOf(TestData.card))
        val vm = viewModel()
        runCurrent()

        vm.type("voda")
        runCurrent()
        advanceTimeBy(200)
        assertTrue(repository.searchQueries.isEmpty())

        advanceUntilIdle()

        assertEquals(listOf("voda"), repository.searchQueries)
        assertEquals(StoreCardSearchContent.Results(listOf(TestData.card)), vm.state.value.content)
    }

    @Test
    fun `short query stays idle and empty result shows empty state`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        runCurrent()

        vm.type("v")
        advanceUntilIdle()
        assertEquals(StoreCardSearchContent.Idle, vm.state.value.content)

        vm.type("xyz")
        advanceUntilIdle()
        assertEquals(StoreCardSearchContent.Empty("xyz"), vm.state.value.content)
    }

    @Test
    fun `initial query from scanner is searched immediately`() = runTest(mainRule.dispatcher) {
        repository.searchResult = AppResult.Success(listOf(TestData.card, TestData.card2))
        val vm = viewModel(initialQuery = "8590000000015")
        advanceUntilIdle()

        assertEquals(listOf("8590000000015"), repository.searchQueries)
        assertTrue(vm.state.value.content is StoreCardSearchContent.Results)
    }

    @Test
    fun `submit with exact EAN opens detail`() = runTest(mainRule.dispatcher) {
        repository.barcodeResult = AppResult.Success(listOf(TestData.card))
        val vm = viewModel()
        runCurrent()
        vm.type("8590000000015\n")

        vm.onIntent(StoreCardSearchIntent.Submit)
        advanceUntilIdle()

        assertEquals(listOf("8590000000015"), repository.barcodeQueries)
        assertEquals(StoreCardSearchEffect.OpenDetail(TestData.card.id), vm.effects.first())
    }

    @Test
    fun `search error is shown and retry repeats the query`() = runTest(mainRule.dispatcher) {
        repository.searchResult = AppResult.Failure(DataError.Network)
        val vm = viewModel()
        runCurrent()
        vm.type("voda")
        advanceUntilIdle()
        assertTrue(vm.state.value.content is StoreCardSearchContent.Error)

        repository.searchResult = AppResult.Success(listOf(TestData.card))
        vm.onIntent(StoreCardSearchIntent.Retry)
        advanceUntilIdle()

        assertEquals(StoreCardSearchContent.Results(listOf(TestData.card)), vm.state.value.content)
    }
}
