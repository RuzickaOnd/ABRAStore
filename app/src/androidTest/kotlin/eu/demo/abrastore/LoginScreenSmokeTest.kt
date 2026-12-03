package eu.demo.abrastore

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import eu.demo.abrastore.core.designsystem.theme.AbraStoreTheme
import eu.demo.abrastore.feature.auth.ui.LoginIntent
import eu.demo.abrastore.feature.auth.ui.LoginScreen
import eu.demo.abrastore.feature.auth.ui.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Smoke test of the stateless login screen (Compose UI test v2 APIs, StandardTestDispatcher semantics). */
@RunWith(AndroidJUnit4::class)
class LoginScreenSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

    @Test
    fun submitButtonSendsSubmitIntent() {
        val intents = mutableListOf<LoginIntent>()
        composeRule.setContent {
            AbraStoreTheme(dynamicColor = false) {
                LoginScreen(
                    state = LoginUiState(),
                    serverUrl = TextFieldState("http://82.202.105.112:81/DEMO"),
                    username = TextFieldState("hiring2"),
                    password = TextFieldState("secret"),
                    onIntent = { intents += it },
                    onOpenSettings = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(resources.getString(R.string.login_title)).assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.login_button_submit)).performClick()
        composeRule.waitForIdle()

        assertEquals(listOf<LoginIntent>(LoginIntent.Submit), intents)
    }
}
