@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.easteregg

import eu.demo.abrastore.feature.easteregg.ui.EasterEggEffect
import eu.demo.abrastore.feature.easteregg.ui.EasterEggViewModel
import eu.demo.abrastore.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class EasterEggViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `finishes exactly after five seconds`() = runTest(mainRule.dispatcher) {
        val vm = EasterEggViewModel()
        var effect: EasterEggEffect? = null
        backgroundScope.launch { effect = vm.effects.first() }

        advanceTimeBy(4_999)
        runCurrent()
        assertNull(effect)

        advanceTimeBy(2)
        runCurrent()
        assertEquals(EasterEggEffect.Finished, effect)
    }
}
