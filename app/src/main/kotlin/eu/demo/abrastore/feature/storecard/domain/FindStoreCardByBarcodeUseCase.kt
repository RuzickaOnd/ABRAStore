package eu.demo.abrastore.feature.storecard.domain

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.map

/** Resolves a scanned (camera or hardware wedge scanner) or typed code to a store card. */
class FindStoreCardByBarcodeUseCase(private val repository: StoreCardRepository) {

    suspend operator fun invoke(rawCode: String): AppResult<BarcodeLookupResult> {
        val code = normalize(rawCode)
        if (code.isEmpty()) return AppResult.Success(BarcodeLookupResult.NotFound(rawCode))
        return repository.findByBarcode(code).map { cards ->
            when (cards.size) {
                0 -> BarcodeLookupResult.NotFound(code)
                1 -> BarcodeLookupResult.Found(cards.single())
                else -> BarcodeLookupResult.Multiple(cards)
            }
        }
    }

    companion object {
        /** Removes whitespace and control characters that scanners commonly append (CR/LF, GS). */
        fun normalize(raw: String): String = raw.filterNot { it.isWhitespace() || it.isISOControl() }
    }
}
