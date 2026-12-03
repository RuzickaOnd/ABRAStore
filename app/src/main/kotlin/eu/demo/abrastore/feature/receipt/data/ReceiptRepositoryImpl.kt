package eu.demo.abrastore.feature.receipt.data

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DispatcherProvider
import eu.demo.abrastore.core.network.AbraQuery
import eu.demo.abrastore.core.network.safeApiCall
import eu.demo.abrastore.feature.receipt.data.mapper.toDomain
import eu.demo.abrastore.feature.receipt.data.remote.ReceiptApi
import eu.demo.abrastore.feature.receipt.domain.ReceiptRepository
import eu.demo.abrastore.feature.receipt.domain.ReceiptRow
import eu.demo.abrastore.feature.receipt.domain.ReceiptStates
import eu.demo.abrastore.feature.receipt.domain.ReceiptSummary
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class ReceiptRepositoryImpl(
    private val api: ReceiptApi,
    private val json: Json,
    private val dispatchers: DispatcherProvider,
) : ReceiptRepository {

    override suspend fun getReceiptsToBeStocked(): AppResult<List<ReceiptSummary>> = withContext(dispatchers.io) {
        safeApiCall(json) {
            api.receipts(where = "pmstate_id eq ${AbraQuery.literal(ReceiptStates.TO_BE_STOCKED_ID)}")
                .map { it.toDomain() }
        }
    }

    override suspend fun getFirstRow(receiptId: String): AppResult<ReceiptRow?> = withContext(dispatchers.io) {
        safeApiCall(json) { api.rows(receiptId).firstOrNull()?.toDomain() }
    }
}
