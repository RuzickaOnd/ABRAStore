package eu.demo.abrastore.feature.storecard.data

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DispatcherProvider
import eu.demo.abrastore.core.network.AbraQuery
import eu.demo.abrastore.core.network.safeApiCall
import eu.demo.abrastore.feature.storecard.data.mapper.toDomain
import eu.demo.abrastore.feature.storecard.data.remote.StoreCardApi
import eu.demo.abrastore.feature.storecard.domain.StoreCardDetail
import eu.demo.abrastore.feature.storecard.domain.StoreCardRepository
import eu.demo.abrastore.feature.storecard.domain.StoreCardSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class StoreCardRepositoryImpl(
    private val api: StoreCardApi,
    private val json: Json,
    private val dispatchers: DispatcherProvider,
) : StoreCardRepository {

    override suspend fun search(query: String): AppResult<List<StoreCardSummary>> = withContext(dispatchers.io) {
        val pattern = AbraQuery.containsPattern(query)
        val where = "(name like $pattern or code like $pattern or ean eq ${AbraQuery.literal(query)}) and hidden eq false"
        safeApiCall(json) { api.storeCards(where = where).map { it.toDomain() } }
    }

    override suspend fun findByBarcode(code: String): AppResult<List<StoreCardSummary>> = withContext(dispatchers.io) {
        val literal = AbraQuery.literal(code)
        safeApiCall(json) { api.storeCards(where = "ean eq $literal or code eq $literal").map { it.toDomain() } }
    }

    override suspend fun getDetail(storeCardId: String): AppResult<StoreCardDetail> = withContext(dispatchers.io) {
        safeApiCall(json) {
            coroutineScope {
                val card = async { api.storeCard(storeCardId) }
                val units = async { api.storeUnits(storeCardId) }
                val stock = async { api.storeSubCards(where = "storecard_id eq ${AbraQuery.literal(storeCardId)}") }
                card.await().toDomain(units.await(), stock.await())
            }
        }
    }
}
