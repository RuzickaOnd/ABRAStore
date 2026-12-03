package eu.demo.abrastore.feature.receipt.domain

import kotlin.time.Instant

/** Receipt document ("příjemka") ready to be stocked. */
data class ReceiptSummary(
    val id: String,
    val number: String,
    val createdAt: Instant?,
    val firmName: String?,
)

/** One row of a receipt. */
data class ReceiptRow(
    val id: String,
    val storeCode: String?,
    val storeName: String?,
    val storeCardId: String?,
    val articleCode: String?,
    val articleName: String?,
    val quantity: Double,
    val unit: String?,
)

object ReceiptStates {
    /** PM state "K naskladnění" (to be stocked), see `GET /pmstates`. */
    const val TO_BE_STOCKED_ID = "1200000101"
}
