package eu.demo.abrastore.feature.receipt.data.mapper

import eu.demo.abrastore.feature.receipt.data.remote.ReceiptCardDto
import eu.demo.abrastore.feature.receipt.data.remote.ReceiptRowDto
import eu.demo.abrastore.feature.receipt.domain.ReceiptRow
import eu.demo.abrastore.feature.receipt.domain.ReceiptSummary
import kotlin.time.Instant

fun ReceiptCardDto.toDomain(): ReceiptSummary = ReceiptSummary(
    id = id,
    number = displayName?.takeIf { it.isNotBlank() } ?: id,
    createdAt = createdAt?.let { runCatching { Instant.parse(it) }.getOrNull() },
    firmName = firmName?.takeIf { it.isNotBlank() },
)

fun ReceiptRowDto.toDomain(): ReceiptRow = ReceiptRow(
    id = id,
    storeCode = storeCode.orNullIfBlank(),
    storeName = storeName.orNullIfBlank(),
    storeCardId = storeCardId.orNullIfBlank(),
    articleCode = storeCardCode.orNullIfBlank(),
    articleName = storeCardName.orNullIfBlank(),
    quantity = quantity,
    unit = unit.orNullIfBlank(),
)

private fun String?.orNullIfBlank(): String? = this?.takeIf { it.isNotBlank() }
