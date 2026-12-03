package eu.demo.abrastore.feature.storecard.domain

import eu.demo.abrastore.core.common.AppResult

interface StoreCardRepository {
    /** Case-insensitive search in name and code, exact match on EAN. */
    suspend fun search(query: String): AppResult<List<StoreCardSummary>>

    /** Exact match on the main EAN or on the store card code. */
    suspend fun findByBarcode(code: String): AppResult<List<StoreCardSummary>>

    /** Card detail with its packaging units and stock per store. */
    suspend fun getDetail(storeCardId: String): AppResult<StoreCardDetail>
}
