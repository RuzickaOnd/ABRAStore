package eu.demo.abrastore.feature.auth

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.feature.auth.domain.LoginField
import eu.demo.abrastore.feature.auth.domain.LoginResult
import eu.demo.abrastore.feature.auth.domain.LoginUseCase
import eu.demo.abrastore.testutil.FakeSessionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    private val repository = FakeSessionRepository()
    private val useCase = LoginUseCase(repository)

    @Test
    fun `normalizes url without scheme and trailing slash`() {
        assertEquals("http://82.202.105.112:81/DEMO", LoginUseCase.normalizeServerUrl(" 82.202.105.112:81/DEMO/ "))
        assertEquals("https://abra.example/API", LoginUseCase.normalizeServerUrl("https://abra.example/API"))
    }

    @Test
    fun `rejects invalid urls`() {
        assertFalse(LoginUseCase.isValidServerUrl("ftp://server"))
        assertFalse(LoginUseCase.isValidServerUrl("http://"))
        assertFalse(LoginUseCase.isValidServerUrl("http://ser ver"))
        assertTrue(LoginUseCase.isValidServerUrl("http://82.202.105.112:81/DEMO"))
    }

    @Test
    fun `empty fields are reported without calling the API`() = runTest {
        val result = useCase(serverUrl = "", username = " ", password = "")

        assertEquals(LoginResult.InvalidInput(setOf(LoginField.ServerUrl, LoginField.Username, LoginField.Password)), result)
        assertTrue(repository.loginCalls.isEmpty())
    }

    @Test
    fun `valid input is passed normalized to the repository`() = runTest {
        val result = useCase(serverUrl = "server:81/DEMO", username = " hiring2 ", password = "secret")

        assertTrue(result is LoginResult.Success)
        assertEquals(Triple("http://server:81/DEMO", "hiring2", "secret"), repository.loginCalls.single())
    }

    @Test
    fun `repository failure is propagated`() = runTest {
        repository.loginResult = AppResult.Failure(DataError.Unauthorized)

        val result = useCase(serverUrl = "http://server/DEMO", username = "u", password = "p")

        assertEquals(LoginResult.Failure(DataError.Unauthorized), result)
    }

    @Test
    fun `hidden abra credentials trigger the easter egg without calling the API`() = runTest {
        assertEquals(LoginResult.EasterEgg, useCase(serverUrl = "", username = " ABRA ", password = "abra"))
        assertTrue(repository.loginCalls.isEmpty())

        assertFalse(LoginUseCase.isEasterEgg("abra", "ABRA"))
        assertFalse(LoginUseCase.isEasterEgg("abrax", "abra"))
    }
}
