package eu.demo.abrastore.feature.receipt.ui

import eu.demo.abrastore.feature.receipt.domain.ReceiptRow
import eu.demo.abrastore.feature.receipt.domain.ReceiptSummary
import kotlin.time.Instant

/** Fake data for previews only. */
internal object ReceiptPreviewData {
    val receipts = listOf(
        ReceiptSummary("6834000101", "PR-10/2025", Instant.parse("2026-11-27T11:21:24Z"), "ABRA Software a.s."),
        ReceiptSummary("5834000101", "PR-9/2025", Instant.parse("2026-11-27T11:21:15Z"), "ABRA Software a.s."),
        ReceiptSummary("4834000101", "PR-8/2025", Instant.parse("2026-11-27T11:21:04Z"), null),
    )

    val row = ReceiptRow(
        id = "B7Y3000101",
        storeCode = "01",
        storeName = "Hlavní sklad",
        storeCardId = "1OF0000101",
        articleCode = "2023VODA01",
        articleName = "Balená voda 1,5 l",
        quantity = 25.0,
        unit = "ks",
    )
}
