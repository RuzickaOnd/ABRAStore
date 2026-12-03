package eu.demo.abrastore.feature.storecard.domain

import eu.demo.abrastore.core.common.AppResult

class SearchStoreCardsUseCase(private val repository: StoreCardRepository) {

    /** Returns an empty list for queries shorter than [MIN_QUERY_LENGTH] without calling the API. */
    suspend operator fun invoke(query: String): AppResult<List<StoreCardSummary>> {
        val normalized = query.trim().replace(WHITESPACE, " ")
        if (normalized.length < MIN_QUERY_LENGTH) return AppResult.Success(emptyList())
        return repository.search(normalized)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
        private val WHITESPACE = Regex("\\s+")
    }
}
