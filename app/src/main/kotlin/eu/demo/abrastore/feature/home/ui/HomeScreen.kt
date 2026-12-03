package eu.demo.abrastore.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.AppTopBar
import eu.demo.abrastore.core.designsystem.component.CenteredContent
import eu.demo.abrastore.core.designsystem.component.isWideWindow
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.LandscapePreview
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onOpenActivitySelection: () -> Unit,
    onOpenStoreInfo: () -> Unit,
    onOpenSettings: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    HomeEffect.LoggedOut -> onLoggedOut()
                }
            }
        }
    }
    HomeScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenActivitySelection = onOpenActivitySelection,
        onOpenStoreInfo = onOpenStoreInfo,
        onOpenSettings = onOpenSettings,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onOpenActivitySelection: () -> Unit,
    onOpenStoreInfo: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.home_title),
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                    IconButton(onClick = { onIntent(HomeIntent.RequestLogout) }) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = stringResource(R.string.home_logout))
                    }
                },
            )
        },
    ) { padding ->
        CenteredContent(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.spaceL),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
            ) {
                Text(
                    text = stringResource(R.string.home_greeting, state.username),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.home_connected_to, state.serverUrl),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HomeTiles(onOpenActivitySelection = onOpenActivitySelection, onOpenStoreInfo = onOpenStoreInfo)
            }
        }
    }

    if (state.isLogoutDialogVisible) {
        AlertDialog(
            onDismissRequest = { onIntent(HomeIntent.DismissLogout) },
            title = { Text(stringResource(R.string.home_logout_dialog_title)) },
            text = { Text(stringResource(R.string.home_logout_dialog_message)) },
            confirmButton = {
                TextButton(onClick = { onIntent(HomeIntent.ConfirmLogout) }) { Text(stringResource(R.string.home_logout)) }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(HomeIntent.DismissLogout) }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }
}

@Composable
private fun HomeTiles(onOpenActivitySelection: () -> Unit, onOpenStoreInfo: () -> Unit) {
    val wide = isWideWindow()
    val activity: @Composable (Modifier) -> Unit = {
        HomeTile(
            icon = Icons.Outlined.SwapVert,
            title = stringResource(R.string.home_tile_activity_title),
            description = stringResource(R.string.home_tile_activity_description),
            onClick = onOpenActivitySelection,
            modifier = it,
        )
    }
    val storeInfo: @Composable (Modifier) -> Unit = {
        HomeTile(
            icon = Icons.Outlined.Inventory2,
            title = stringResource(R.string.home_tile_store_info_title),
            description = stringResource(R.string.home_tile_store_info_description),
            onClick = onOpenStoreInfo,
            modifier = it,
        )
    }
    if (wide) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
            activity(Modifier.weight(1f))
            storeInfo(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
            activity(Modifier.fillMaxWidth())
            storeInfo(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun HomeTile(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = Dimens.tileMinHeight),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.spaceXl),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(Dimens.iconL))
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@AppPreviews
@Composable
private fun HomeScreenPreview() {
    PreviewWrapper {
        HomeScreen(
            state = HomeUiState(username = "hiring2", serverUrl = "http://82.202.105.112:81/DEMO"),
            onIntent = {},
            onOpenActivitySelection = {},
            onOpenStoreInfo = {},
            onOpenSettings = {},
        )
    }
}

@LandscapePreview
@Composable
private fun HomeScreenLandscapePreview() {
    PreviewWrapper {
        HomeScreen(
            state = HomeUiState(username = "hiring2", serverUrl = "http://82.202.105.112:81/DEMO"),
            onIntent = {},
            onOpenActivitySelection = {},
            onOpenStoreInfo = {},
            onOpenSettings = {},
        )
    }
}

@AppPreviews
@Composable
private fun HomeScreenLogoutDialogPreview() {
    PreviewWrapper {
        HomeScreen(
            state = HomeUiState(username = "hiring2", serverUrl = "http://82.202.105.112:81/DEMO", isLogoutDialogVisible = true),
            onIntent = {},
            onOpenActivitySelection = {},
            onOpenStoreInfo = {},
            onOpenSettings = {},
        )
    }
}
