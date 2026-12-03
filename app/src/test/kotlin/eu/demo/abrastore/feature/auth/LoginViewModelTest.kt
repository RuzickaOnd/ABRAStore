@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package eu.demo.abrastore.feature.auth

import androidx.lifecycle.SavedStateHandle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.session.domain.LoginDefaults
import eu.demo.abrastore.core.ui.UiText
import eu.demo.abrastore.feature.auth.domain.LoginField
import eu.demo.abrastore.feature.auth.domain.LoginUseCase
import eu.demo.abrastore.feature.auth.ui.LoginEffect
import eu.demo.abrastore.feature.auth.ui.LoginIntent
import eu.demo.abrastore.feature.auth.ui.LoginViewModel
import eu.demo.abrastore.testutil.FakeSessionRepository
import eu.demo.abrastore.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeSessionRepository(defaults = LoginDefaults("http://server:81/DEMO", "hiring2", ""))

    private fun viewModel() = LoginViewModel(
        login = LoginUseCase(repository),
        sessionRepository = repository,
        defaultServerUrl = "http://default/DEMO",
        savedStateHandle = SavedStateHandle(),
    )

    @Test
    fun `prefills the form from login defaults`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals("http://server:81/DEMO", vm.serverUrl.text.toString())
        assertEquals("hiring2", vm.username.text.toString())
    }

    @Test
    fun `successful login emits LoggedIn and clears the password`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        vm.password.edit { append("secret") }

        vm.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        assertEquals(LoginEffect.LoggedIn, vm.effects.first())
        assertEquals("", vm.password.text.toString())
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `missing password marks the field invalid`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        assertEquals(setOf(LoginField.Password), vm.state.value.invalidFields)
    }

    @Test
    fun `wrong credentials show a specific message`() = runTest(mainRule.dispatcher) {
        repository.loginResult = AppResult.Failure(DataError.Unauthorized)
        val vm = viewModel()
        advanceUntilIdle()
        vm.password.edit { append("bad") }

        vm.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        assertEquals(UiText.StringRes(R.string.login_error_invalid_credentials), vm.state.value.error)

        vm.onIntent(LoginIntent.DismissError)
        assertNull(vm.state.value.error)
    }

    @Test
    fun `reset restores the default server url`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onIntent(LoginIntent.ResetServerUrl)

        assertEquals("http://default/DEMO", vm.serverUrl.text.toString())
    }

    @Test
    fun `easter egg credentials emit ShowEasterEgg and clear the password`() = runTest(mainRule.dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        vm.username.edit { replace(0, length, "abra") }
        vm.password.edit { append("abra") }

        vm.onIntent(LoginIntent.Submit)
        advanceUntilIdle()

        assertEquals(LoginEffect.ShowEasterEgg, vm.effects.first())
        assertEquals("", vm.password.text.toString())
        assertFalse(vm.state.value.isLoading)
        assertEquals(emptyList<Any>(), repository.loginCalls)
    }
}
