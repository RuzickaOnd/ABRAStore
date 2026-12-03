@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.home

import eu.demo.abrastore.core.session.domain.Session
import eu.demo.abrastore.feature.home.ui.HomeEffect
import eu.demo.abrastore.feature.home.ui.HomeIntent
import eu.demo.abrastore.feature.home.ui.HomeViewModel
import eu.demo.abrastore.testutil.FakeSessionRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeSessionRepository().apply { setSession(Session("http://server/DEMO", "hiring2")) }

    @Test
    fun `shows the logged in user`() = runTest(mainRule.dispatcher) {
        val vm = HomeViewModel(repository)
        advanceUntilIdle()

        assertEquals("hiring2", vm.state.value.username)
        assertEquals("http://server/DEMO", vm.state.value.serverUrl)
    }

    @Test
    fun `logout asks for confirmation, then clears the session`() = runTest(mainRule.dispatcher) {
        val vm = HomeViewModel(repository)
        advanceUntilIdle()

        vm.onIntent(HomeIntent.RequestLogout)
        assertTrue(vm.state.value.isLogoutDialogVisible)
        assertEquals(0, repository.logoutCalls)

        vm.onIntent(HomeIntent.ConfirmLogout)
        advanceUntilIdle()

        assertEquals(1, repository.logoutCalls)
        assertFalse(vm.state.value.isLogoutDialogVisible)
        assertEquals(HomeEffect.LoggedOut, vm.effects.first())
    }
}
