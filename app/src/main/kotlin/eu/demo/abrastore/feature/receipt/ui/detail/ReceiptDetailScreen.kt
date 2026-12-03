package eu.demo.abrastore.feature.receipt.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.demo.abrastore.R
import eu.demo.abrastore.core.designsystem.component.AppTopBar
import eu.demo.abrastore.core.designsystem.component.CenteredContent
import eu.demo.abrastore.core.designsystem.component.isWideWindow
import eu.demo.abrastore.core.designsystem.component.EmptyContent
import eu.demo.abrastore.core.designsystem.component.ErrorContent
import eu.demo.abrastore.core.designsystem.component.InfoRow
import eu.demo.abrastore.core.designsystem.component.LoadingContent
import eu.demo.abrastore.core.designsystem.component.SectionCard
import eu.demo.abrastore.core.designsystem.component.StoreImagesContent
import eu.demo.abrastore.core.designsystem.component.StoreImagesUi
import eu.demo.abrastore.core.designsystem.preview.AppPreviews
import eu.demo.abrastore.core.designsystem.preview.LandscapePreview
import eu.demo.abrastore.core.designsystem.preview.PreviewWrapper
import eu.demo.abrastore.core.designsystem.theme.Dimens
import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.core.ui.asString
import eu.demo.abrastore.core.ui.formatQuantity
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.feature.receipt.ui.ReceiptPreviewData
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ReceiptDetailRoute(
    receiptId: String,
    receiptNumber: String,
    onBack: () -> Unit,
    viewModel: ReceiptDetailViewModel = koinViewModel(key = receiptId) { parametersOf(receiptId, receiptNumber) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReceiptDetailScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun ReceiptDetailScreen(
    state: ReceiptDetailUiState,
    onIntent: (ReceiptDetailIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(title = stringResource(R.string.receipt_detail_title, state.receiptNumber), onBack = onBack)
        },
    ) { padding ->
        CenteredContent(modifier = Modifier.padding(padding)) {
            when (val content = state.content) {
                ReceiptDetailContent.Loading -> LoadingContent()
                ReceiptDetailContent.Empty -> EmptyContent(
                    title = stringResource(R.string.receipt_detail_empty_title),
                    message = stringResource(R.string.receipt_detail_empty_message),
                )
                is ReceiptDetailContent.Error -> ErrorContent(
                    message = content.error.message.asString(),
                    isOffline = content.error.isOffline,
                    onRetry = { onIntent(ReceiptDetailIntent.Retry) },
                )
                is ReceiptDetailContent.Loaded -> ReceiptRowContent(
                    content = content,
                    onRetryImages = { onIntent(ReceiptDetailIntent.RetryImages) },
                )
            }
        }
    }
}

@Composable
private fun ReceiptRowContent(content: ReceiptDetailContent.Loaded, onRetryImages: () -> Unit) {
    val row = content.row
    val unknown = stringResource(R.string.common_unknown)
    val wide = isWideWindow()

    val info: @Composable (Modifier) -> Unit = { modifier ->
        SectionCard(title = stringResource(R.string.receipt_detail_first_row), modifier = modifier) {
            InfoRow(
                label = stringResource(R.string.receipt_detail_store),
                value = listOfNotNull(row.storeCode, row.storeName).joinToString(" – ").ifEmpty { unknown },
            )
            InfoRow(
                label = stringResource(R.string.receipt_detail_article),
                value = listOfNotNull(row.articleCode, row.articleName).joinToString(" – ").ifEmpty { unknown },
            )
            InfoRow(
                label = stringResource(R.string.receipt_detail_quantity),
                value = listOfNotNull(formatQuantity(row.quantity), row.unit).joinToString(" "),
                emphasized = true,
            )
        }
    }
    val images: @Composable (Modifier) -> Unit = { modifier ->
        SectionCard(title = stringResource(R.string.receipt_detail_images), modifier = modifier) {
            StoreImagesContent(
                state = content.images,
                articleName = row.articleName ?: unknown,
                onRetry = onRetryImages,
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.spaceL),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceL),
    ) {
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceL)) {
                info(Modifier.weight(1f))
                images(Modifier.weight(1f))
            }
        } else {
            info(Modifier)
            images(Modifier)
        }
    }
}

@AppPreviews
@Composable
private fun ReceiptDetailScreenPreview() {
    PreviewWrapper {
        ReceiptDetailScreen(
            state = ReceiptDetailUiState(
                "PR-8/2025",
                ReceiptDetailContent.Loaded(ReceiptPreviewData.row, StoreImagesUi.Loaded(emptyList())),
            ),
            onIntent = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ReceiptDetailScreenImagesLoadingPreview() {
    PreviewWrapper {
        ReceiptDetailScreen(
            state = ReceiptDetailUiState("PR-8/2025", ReceiptDetailContent.Loaded(ReceiptPreviewData.row, StoreImagesUi.Loading)),
            onIntent = {},
            onBack = {},
        )
    }
}

@LandscapePreview
@Composable
private fun ReceiptDetailScreenLandscapePreview() {
    PreviewWrapper {
        ReceiptDetailScreen(
            state = ReceiptDetailUiState(
                "PR-8/2025",
                ReceiptDetailContent.Loaded(ReceiptPreviewData.row, StoreImagesUi.Failed),
            ),
            onIntent = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ReceiptDetailScreenLoadingPreview() {
    PreviewWrapper {
        ReceiptDetailScreen(state = ReceiptDetailUiState("PR-8/2025"), onIntent = {}, onBack = {})
    }
}

@AppPreviews
@Composable
private fun ReceiptDetailScreenEmptyPreview() {
    PreviewWrapper {
        ReceiptDetailScreen(
            state = ReceiptDetailUiState("PR-8/2025", ReceiptDetailContent.Empty),
            onIntent = {},
            onBack = {},
        )
    }
}

@AppPreviews
@Composable
private fun ReceiptDetailScreenErrorPreview() {
    PreviewWrapper {
        ReceiptDetailScreen(
            state = ReceiptDetailUiState(
                "PR-8/2025",
                ReceiptDetailContent.Error(ErrorUi(uiText(R.string.error_timeout), isOffline = true)),
            ),
            onIntent = {},
            onBack = {},
        )
    }
}
