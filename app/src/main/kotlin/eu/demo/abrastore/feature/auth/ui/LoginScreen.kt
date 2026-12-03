package eu.demo.abrastore.feature.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.LandscapePreview
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.ui.UiText
import eu.demo.abrastore.core.ui.asString
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.feature.auth.domain.LoginField
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginRoute(
    onLoggedIn: () -> Unit,
    onShowEasterEgg: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val autofillManager = LocalAutofillManager.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    LoginEffect.LoggedIn -> onLoggedIn()
                    LoginEffect.ShowEasterEgg -> {
                        // The hidden credentials are not a real account: never offer to save them.
                        autofillManager?.cancel()
                        onShowEasterEgg()
                    }
                }
            }
        }
    }
    LoginScreen(
        state = state,
        serverUrl = viewModel.serverUrl,
        username = viewModel.username,
        password = viewModel.password,
        onIntent = viewModel::onIntent,
        onOpenSettings = onOpenSettings,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    serverUrl: TextFieldState,
    username: TextFieldState,
    password: TextFieldState,
    onIntent: (LoginIntent) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = Dimens.formMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.spaceXl),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                }
                LoginHeader()
                LoginForm(state, serverUrl, username, password, onIntent)
            }
        }
    }
}

@Composable
private fun LoginHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
    ) {
        Icon(
            imageVector = Icons.Outlined.Warehouse,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(Dimens.iconXl),
        )
        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LoginForm(
    state: LoginUiState,
    serverUrl: TextFieldState,
    username: TextFieldState,
    password: TextFieldState,
    onIntent: (LoginIntent) -> Unit,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isLoading

    OutlinedTextField(
        state = serverUrl,
        enabled = enabled,
        label = { Text(stringResource(R.string.login_field_server_url)) },
        supportingText = {
            Text(
                stringResource(
                    if (LoginField.ServerUrl in state.invalidFields) R.string.login_error_server_url else R.string.login_hint_server_url,
                ),
            )
        },
        isError = LoginField.ServerUrl in state.invalidFields,
        trailingIcon = {
            IconButton(onClick = { onIntent(LoginIntent.ResetServerUrl) }, enabled = enabled) {
                Icon(Icons.Outlined.Restore, contentDescription = stringResource(R.string.login_reset_server_url))
            }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next, autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        state = username,
        enabled = enabled,
        label = { Text(stringResource(R.string.login_field_username)) },
        isError = LoginField.Username in state.invalidFields,
        supportingText = if (LoginField.Username in state.invalidFields) {
            { Text(stringResource(R.string.login_error_username_required)) }
        } else {
            null
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, autoCorrectEnabled = false),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.Username },
    )
    OutlinedSecureTextField(
        state = password,
        enabled = enabled,
        label = { Text(stringResource(R.string.login_field_password)) },
        isError = LoginField.Password in state.invalidFields,
        supportingText = if (LoginField.Password in state.invalidFields) {
            { Text(stringResource(R.string.login_error_password_required)) }
        } else {
            null
        },
        textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = stringResource(
                        if (passwordVisible) R.string.login_hide_password else R.string.login_show_password,
                    ),
                )
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction = { onIntent(LoginIntent.Submit) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.Password },
    )

    state.error?.let { LoginErrorCard(it) }

    Button(
        onClick = { onIntent(LoginIntent.Submit) },
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.minTouchTarget),
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimens.spaceXl),
                strokeWidth = Dimens.spaceXs / 2,
            )
        } else {
            Text(stringResource(R.string.login_button_submit))
        }
    }
}

@Composable
private fun LoginErrorCard(error: UiText) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        Row(
            modifier = Modifier.padding(Dimens.spaceL),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceM),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
            Text(text = error.asString(), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@AppPreviews
@Composable
private fun LoginScreenPreview() {
    PreviewWrapper {
        LoginScreen(
            state = LoginUiState(),
            serverUrl = TextFieldState(LoginPreviewData.SERVER_URL),
            username = TextFieldState(LoginPreviewData.USERNAME),
            password = TextFieldState(),
            onIntent = {},
            onOpenSettings = {},
        )
    }
}

@AppPreviews
@Composable
private fun LoginScreenErrorPreview() {
    PreviewWrapper {
        LoginScreen(
            state = LoginUiState(
                invalidFields = setOf(LoginField.Password),
                error = uiText(R.string.login_error_invalid_credentials),
            ),
            serverUrl = TextFieldState(LoginPreviewData.SERVER_URL),
            username = TextFieldState(LoginPreviewData.USERNAME),
            password = TextFieldState(),
            onIntent = {},
            onOpenSettings = {},
        )
    }
}

@LandscapePreview
@Composable
private fun LoginScreenLoadingPreview() {
    PreviewWrapper {
        LoginScreen(
            state = LoginUiState(isLoading = true),
            serverUrl = TextFieldState(LoginPreviewData.SERVER_URL),
            username = TextFieldState(LoginPreviewData.USERNAME),
            password = TextFieldState("secret"),
            onIntent = {},
            onOpenSettings = {},
        )
    }
}

private object LoginPreviewData {
    const val SERVER_URL = "http://82.202.105.112:81/DEMO"
    const val USERNAME = "warehouse"
}
