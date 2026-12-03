package eu.demo.abrastore.feature.storecard.ui.detail

import eu.demo.abrastore.core.ui.ErrorUi
import eu.demo.abrastore.feature.storecard.domain.StoreCardOverview

sealed interface StoreCardDetailContent {
    data object Loading : StoreCardDetailContent
    data class Error(val error: ErrorUi) : StoreCardDetailContent
    data class Loaded(val overview: StoreCardOverview) : StoreCardDetailContent
}

data class StoreCardDetailUiState(
    val content: StoreCardDetailContent = StoreCardDetailContent.Loading,
)

sealed interface StoreCardDetailIntent {
    data object Retry : StoreCardDetailIntent
}
