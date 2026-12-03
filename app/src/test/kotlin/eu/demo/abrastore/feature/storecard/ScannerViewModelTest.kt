@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.storecard

import eu.demo.abrastore.R
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.ui.UiText
import eu.demo.abrastore.feature.storecard.domain.FindStoreCardByBarcodeUseCase
import eu.demo.abrastore.feature.storecard.ui.scanner.ScannerEffect
import eu.demo.abrastore.feature.storecard.ui.scanner.ScannerIntent
import eu.demo.abrastore.feature.storecard.ui.scanner.ScannerViewModel
import eu.demo.abrastore.testutil.FakeStoreCardRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import eu.demo.abrastore.testutil.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class ScannerViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeStoreCardRepository()
    private val clock = object : Clock {
        var now = Instant.parse("2026-12-03T10:00:00Z")
        override fun now(): Instant = now
    }

    private fun viewModel() = ScannerViewModel(FindStoreCardByBarcodeUseCase(repository), clock)

    @Test
    fun `single match opens the detail`() = runTest(mainRule.dispatcher) {
        repository.barcodeResult = AppResult.Success(listOf(TestData.card))
        val vm = viewModel()

        vm.onIntent(ScannerIntent.BarcodeDetected("8590000000015"))
        advanceUntilIdle()

        assertEquals(ScannerEffect.OpenDetail(TestData.card.id), vm.effects.first())
    }

    @Test
    fun `multiple matches open search`() = runTest(mainRule.dispatcher) {
        repository.barcodeResult = AppResult.Success(listOf(TestData.card, TestData.card2))
        val vm = viewModel()

        vm.onIntent(ScannerIntent.BarcodeDetected("01"))
        advanceUntilIdle()

        assertEquals(ScannerEffect.OpenSearch("01"), vm.effects.first())
    }

    @Test
    fun `unknown code shows message and repeated frames are ignored`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()

        vm.onIntent(ScannerIntent.BarcodeDetected("000"))
        advanceUntilIdle()
        vm.onIntent(ScannerIntent.BarcodeDetected("000"))
        advanceUntilIdle()

        assertEquals(UiText.StringRes(R.string.scanner_not_found, listOf("000")), vm.state.value.message)
        assertEquals(1, repository.barcodeQueries.size)

        clock.now += 5.seconds
        vm.onIntent(ScannerIntent.BarcodeDetected("000"))
        advanceUntilIdle()
        assertEquals(2, repository.barcodeQueries.size)
    }
}
