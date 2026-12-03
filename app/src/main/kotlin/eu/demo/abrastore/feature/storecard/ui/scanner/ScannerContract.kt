package eu.demo.abrastore.feature.storecard.ui.scanner

import eu.demo.abrastore.core.ui.UiText

data class ScannerUiState(
    val isLookingUp: Boolean = false,
    val lastCode: String? = null,
    val message: UiText? = null,
)

sealed interface ScannerIntent {
    data class BarcodeDetected(val rawValue: String) : ScannerIntent
}

sealed interface ScannerEffect {
    data class OpenDetail(val storeCardId: String) : ScannerEffect

    /** The code matches more cards → show them in the search screen. */
    data class OpenSearch(val query: String) : ScannerEffect
}
