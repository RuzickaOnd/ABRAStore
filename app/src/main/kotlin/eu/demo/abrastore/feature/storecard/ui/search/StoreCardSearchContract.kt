package eu.demo.abrastore.feature.storecard.ui.search

import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.feature.storecard.domain.StoreCardSummary

sealed interface StoreCardSearchContent {
    /** Nothing typed yet. */
    data object Idle : StoreCardSearchContent
    data object Loading : StoreCardSearchContent
    data class Empty(val query: String) : StoreCardSearchContent
    data class Error(val error: ErrorUi) : StoreCardSearchContent
    data class Results(val cards: List<StoreCardSummary>) : StoreCardSearchContent
}

data class StoreCardSearchUiState(
    val content: StoreCardSearchContent = StoreCardSearchContent.Idle,
)

sealed interface StoreCardSearchIntent {
    /** IME "search" / Enter from a hardware scanner: exact code/EAN lookup first. */
    data object Submit : StoreCardSearchIntent
    data object Retry : StoreCardSearchIntent
    data object Clear : StoreCardSearchIntent
}

sealed interface StoreCardSearchEffect {
    data class OpenDetail(val storeCardId: String) : StoreCardSearchEffect
}
