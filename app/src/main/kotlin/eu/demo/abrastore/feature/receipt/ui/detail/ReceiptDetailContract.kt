package eu.demo.abrastore.feature.receipt.ui.detail

import eu.demo.abrastore.core.designsystem.component.StoreImagesUi
import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.feature.receipt.domain.ReceiptRow

sealed interface ReceiptDetailContent {
    data object Loading : ReceiptDetailContent
    data object Empty : ReceiptDetailContent
    data class Error(val error: ErrorUi) : ReceiptDetailContent

    /** The row is shown as soon as it arrives; its store card images load independently. */
    data class Loaded(val row: ReceiptRow, val images: StoreImagesUi) : ReceiptDetailContent
}

data class ReceiptDetailUiState(
    val receiptNumber: String,
    val content: ReceiptDetailContent = ReceiptDetailContent.Loading,
)

sealed interface ReceiptDetailIntent {
    data object Retry : ReceiptDetailIntent
    data object RetryImages : ReceiptDetailIntent
}
