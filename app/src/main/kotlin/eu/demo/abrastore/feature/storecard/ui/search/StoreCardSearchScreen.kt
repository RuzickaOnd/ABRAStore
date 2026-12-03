package eu.demo.abrastore.feature.storecard.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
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
import eu.demo.abrastore.core.designsystem.component.MessageContent
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.core.ui.asString
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.feature.storecard.domain.StoreCardSummary
import eu.demo.abrastore.feature.storecard.ui.StoreCardPreviewData
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun StoreCardSearchRoute(
    initialQuery: String?,
    onOpenDetail: (String) -> Unit,
    onOpenScanner: () -> Unit,
    onBack: () -> Unit,
    viewModel: StoreCardSearchViewModel = koinViewModel(key = "search-$initialQuery") { parametersOf(initialQuery) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is StoreCardSearchEffect.OpenDetail -> onOpenDetail(effect.storeCardId)
                }
            }
        }
    }
    StoreCardSearchScreen(
        state = state,
        query = viewModel.query,
        onIntent = viewModel::onIntent,
        onOpenDetail = onOpenDetail,
        onOpenScanner = onOpenScanner,
        onBack = onBack,
    )
}

@Composable
fun StoreCardSearchScreen(
    state: StoreCardSearchUiState,
    query: TextFieldState,
    onIntent: (StoreCardSearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenScanner: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.storecard_search_title), onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenScanner,
                icon = { Icon(Icons.Outlined.QrCodeScanner, contentDescription = null) },
                text = { Text(stringResource(R.string.storecard_search_scan)) },
            )
        },
    ) { padding ->
        CenteredContent(modifier = Modifier.padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    state = query,
                    label = { Text(stringResource(R.string.storecard_search_field_label)) },
                    placeholder = { Text(stringResource(R.string.storecard_search_field_placeholder)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.text.isNotEmpty()) {
                            IconButton(onClick = { onIntent(StoreCardSearchIntent.Clear) }) {
                                Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.common_clear))
                            }
                        }
                    },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
                    onKeyboardAction = { onIntent(StoreCardSearchIntent.Submit) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.spaceL, vertical = Dimens.spaceS),
                )
                SearchContent(state.content, onIntent, onOpenDetail)
            }
        }
    }
}

@Composable
private fun SearchContent(
    content: StoreCardSearchContent,
    onIntent: (StoreCardSearchIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    when (content) {
        StoreCardSearchContent.Idle -> MessageContent(
            icon = Icons.Outlined.Inventory2,
            title = stringResource(R.string.storecard_search_idle_title),
            message = stringResource(R.string.storecard_search_idle_message),
        )
        StoreCardSearchContent.Loading -> LoadingContent()
        is StoreCardSearchContent.Empty -> EmptyContent(
            title = stringResource(R.string.storecard_search_empty_title),
            message = stringResource(R.string.storecard_search_empty_message, content.query),
        )
        is StoreCardSearchContent.Error -> ErrorContent(
            message = content.error.message.asString(),
            isOffline = content.error.isOffline,
            onRetry = { onIntent(StoreCardSearchIntent.Retry) },
        )
        is StoreCardSearchContent.Results -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Dimens.spaceL,
                end = Dimens.spaceL,
                top = Dimens.spaceS,
                bottom = Dimens.spaceXxl * 3,
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
        ) {
            items(items = content.cards, key = { it.id }, contentType = { "storecard" }) { card ->
                StoreCardItem(card = card, onClick = { onOpenDetail(card.id) })
            }
        }
    }
}

@Composable
private fun StoreCardItem(card: StoreCardSummary, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            overlineContent = { Text(card.code) },
            supportingContent = card.ean?.let { ean -> { Text(stringResource(R.string.storecard_ean_value, ean)) } },
            trailingContent = card.unit?.let { unit -> { Text(unit) } },
        ) {
            Text(card.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@AppPreviews
@Composable
private fun StoreCardSearchScreenPreview() {
    PreviewWrapper {
        StoreCardSearchScreen(
            state = StoreCardSearchUiState(StoreCardSearchContent.Results(StoreCardPreviewData.summaries)),
            query = TextFieldState("dvd"),
            onIntent = {},
            onOpenDetail = {},
            onOpenScanner = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun StoreCardSearchScreenIdlePreview() {
    PreviewWrapper {
        StoreCardSearchScreen(
            state = StoreCardSearchUiState(),
            query = TextFieldState(),
            onIntent = {},
            onOpenDetail = {},
            onOpenScanner = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun StoreCardSearchScreenLoadingPreview() {
    PreviewWrapper {
        StoreCardSearchScreen(
            state = StoreCardSearchUiState(StoreCardSearchContent.Loading),
            query = TextFieldState("voda"),
            onIntent = {},
            onOpenDetail = {},
            onOpenScanner = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun StoreCardSearchScreenEmptyPreview() {
    PreviewWrapper {
        StoreCardSearchScreen(
            state = StoreCardSearchUiState(StoreCardSearchContent.Empty("xyz")),
            query = TextFieldState("xyz"),
            onIntent = {},
            onOpenDetail = {},
            onOpenScanner = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun StoreCardSearchScreenErrorPreview() {
    PreviewWrapper {
        StoreCardSearchScreen(
            state = StoreCardSearchUiState(
                StoreCardSearchContent.Error(ErrorUi(uiText(R.string.error_network), isOffline = true)),
            ),
            query = TextFieldState("voda"),
            onIntent = {},
            onOpenDetail = {},
            onOpenScanner = {},
            onBack = {},
        )
    }
}
