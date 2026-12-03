package eu.demo.abrastore.feature.receipt.domain

import eu.demo.abrastore.core.common.AppResult

interface ReceiptRepository {
    /** Receipts in state [ReceiptStates.TO_BE_STOCKED_ID], newest first. */
    suspend fun getReceiptsToBeStocked(): AppResult<List<ReceiptSummary>>

    /** First row (lowest position) of the receipt, or null when it has no rows. */
    suspend fun getFirstRow(receiptId: String): AppResult<ReceiptRow?>
}
