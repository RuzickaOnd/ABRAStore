package eu.demo.abrastore.feature.receipt.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.AppTopBar
import eu.demo.abrastore.core.designsystem.component.CenteredContent
import eu.demo.abrastore.core.designsystem.component.EmptyContent
import eu.demo.abrastore.core.designsystem.component.ErrorContent
import eu.demo.abrastore.core.designsystem.component.LoadingContent
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.ui.asString
import eu.demo.abrastore.core.ui.formatDateTime
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.feature.receipt.domain.ReceiptSummary
import eu.demo.abrastore.feature.receipt.ui.ReceiptPreviewData
import org.koin.androidx.compose.koinViewModel

@Composable
fun ReceiptListRoute(
    onOpenReceipt: (ReceiptSummary) -> Unit,
    onBack: () -> Unit,
    viewModel: ReceiptListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is ReceiptListEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
                }
            }
        }
    }
    ReceiptListScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenReceipt = onOpenReceipt,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptListScreen(
    state: ReceiptListUiState,
    onIntent: (ReceiptListIntent) -> Unit,
    onOpenReceipt: (ReceiptSummary) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.receipt_list_title),
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onIntent(ReceiptListIntent.Refresh) }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.common_refresh))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        CenteredContent(modifier = Modifier.padding(padding)) {
            when (val content = state.content) {
                ReceiptListContent.Loading -> LoadingContent()
                is ReceiptListContent.Error -> ErrorContent(
                    message = content.error.message.asString(),
                    isOffline = content.error.isOffline,
                    onRetry = { onIntent(ReceiptListIntent.Retry) },
                )
                ReceiptListContent.Empty -> EmptyContent(
                    title = stringResource(R.string.receipt_list_empty_title),
                    message = stringResource(R.string.receipt_list_empty_message),
                    actionLabel = stringResource(R.string.common_refresh),
                    onAction = { onIntent(ReceiptListIntent.Retry) },
                )
                is ReceiptListContent.Loaded -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(ReceiptListIntent.Refresh) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    ReceiptList(receipts = content.receipts, onOpenReceipt = onOpenReceipt)
                }
            }
        }
    }
}

@Composable
private fun ReceiptList(receipts: List<ReceiptSummary>, onOpenReceipt: (ReceiptSummary) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Dimens.spaceL),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
    ) {
        item(key = "header", contentType = "header") {
            Text(
                text = pluralStringResource(R.plurals.receipt_list_count, receipts.size, receipts.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = Dimens.spaceS),
            )
        }
        items(items = receipts, key = { it.id }, contentType = { "receipt" }) { receipt ->
            ReceiptItem(receipt = receipt, onClick = { onOpenReceipt(receipt) })
        }
    }
}

@Composable
private fun ReceiptItem(receipt: ReceiptSummary, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            leadingContent = { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null) },
            supportingContent = {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
                    Text(receipt.firmName ?: stringResource(R.string.receipt_list_no_firm))
                    Text(
                        text = receipt.createdAt?.let { stringResource(R.string.receipt_list_created_at, formatDateTime(it)) }
                            ?: stringResource(R.string.receipt_list_no_date),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
        ) {
            Text(receipt.number, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@AppPreviews
@Composable
private fun ReceiptListScreenPreview() {
    PreviewWrapper {
        ReceiptListScreen(
            state = ReceiptListUiState(content = ReceiptListContent.Loaded(ReceiptPreviewData.receipts)),
            onIntent = {},
            onOpenReceipt = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ReceiptListScreenLoadingPreview() {
    PreviewWrapper {
        ReceiptListScreen(state = ReceiptListUiState(), onIntent = {}, onOpenReceipt = {}, onBack = {})
    }
}

@AppPreviews
@Composable
private fun ReceiptListScreenEmptyPreview() {
    PreviewWrapper {
        ReceiptListScreen(
            state = ReceiptListUiState(content = ReceiptListContent.Empty),
            onIntent = {},
            onOpenReceipt = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ReceiptListScreenErrorPreview() {
    PreviewWrapper {
        ReceiptListScreen(
            state = ReceiptListUiState(
                content = ReceiptListContent.Error(ErrorUi(uiText(R.string.error_network), isOffline = true)),
            ),
            onIntent = {},
            onOpenReceipt = {},
            onBack = {},
        )
    }
}
