package eu.demo.abrastore.feature.storecard.ui

import eu.demo.abrastore.feature.storecard.domain.StoreCardDetail
import eu.demo.abrastore.feature.storecard.domain.StoreCardOverview
import eu.demo.abrastore.feature.storecard.domain.StoreCardSummary
import eu.demo.abrastore.feature.storecard.domain.StoreStock
import eu.demo.abrastore.feature.storecard.domain.StoreUnit

/** Fake data for previews only. */
internal object StoreCardPreviewData {
    val summaries = listOf(
        StoreCardSummary("4100000101", "03", "DVD recordér PANASONIC NV-HD680", null, "ks"),
        StoreCardSummary("7100000101", "07", "DVD přehrávač SONY", "123456", "ks"),
        StoreCardSummary("8100000101", "08", "DVD rekordér SONY", "987654", "ks"),
    )

    val detail = StoreCardDetail(
        id = "1OF0000101",
        code = "2023VODA01",
        name = "Balená voda 1,5 l",
        shortName = "Bal. voda 1,5l",
        ean = "8590000000015",
        mainUnit = "ks",
        category = "Zboží",
        specification = null,
        note = null,
        vatRate = 21.0,
        units = listOf(
            StoreUnit("ks", "8590000000015", 1.0, "Jedna 1,5 litrová lahev", isMain = true),
            StoreUnit("bal", "8590000000022", 6.0, "Jeden pakl se šesti lahvemi", isMain = false),
            StoreUnit("pal", "8590000000039", 504.0, "Jedna paleta s 84 pakly", isMain = false),
        ),
        stock = listOf(
            StoreStock("01", "Hlavní sklad", 556.0),
            StoreStock("02", "Pomocný sklad", 20.0),
        ),
    )

    val overview = StoreCardOverview(detail = detail, images = emptyList(), imagesLoaded = true)
}
