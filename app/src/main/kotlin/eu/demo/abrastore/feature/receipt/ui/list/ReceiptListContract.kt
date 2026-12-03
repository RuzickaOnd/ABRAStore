package eu.demo.abrastore.feature.receipt.ui.list

import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.core.ui.UiText
import eu.demo.abrastore.feature.receipt.domain.ReceiptSummary

sealed interface ReceiptListContent {
    data object Loading : ReceiptListContent
    data object Empty : ReceiptListContent
    data class Error(val error: ErrorUi) : ReceiptListContent
    data class Loaded(val receipts: List<ReceiptSummary>) : ReceiptListContent
}

data class ReceiptListUiState(
    val content: ReceiptListContent = ReceiptListContent.Loading,
    val isRefreshing: Boolean = false,
)

sealed interface ReceiptListIntent {
    data object Retry : ReceiptListIntent
    data object Refresh : ReceiptListIntent
}

sealed interface ReceiptListEffect {
    /** Refresh failed while data is already shown → transient message. */
    data class ShowMessage(val message: UiText) : ReceiptListEffect
}
