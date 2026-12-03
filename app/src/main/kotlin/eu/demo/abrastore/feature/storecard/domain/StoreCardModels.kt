package eu.demo.abrastore.feature.storecard.domain

import eu.demo.abrastore.core.picture.domain.StoreImage

/** Store card ("skladová karta") in search results. */
data class StoreCardSummary(
    val id: String,
    val code: String,
    val name: String,
    val ean: String?,
    val unit: String?,
)

data class StoreUnit(
    val code: String,
    val ean: String?,
    val rate: Double,
    val description: String?,
    val isMain: Boolean,
)

data class StoreStock(
    val storeCode: String?,
    val storeName: String?,
    val quantity: Double,
)

data class StoreCardDetail(
    val id: String,
    val code: String,
    val name: String,
    val shortName: String?,
    val ean: String?,
    val mainUnit: String?,
    val category: String?,
    val specification: String?,
    val note: String?,
    val vatRate: Double?,
    val units: List<StoreUnit>,
    val stock: List<StoreStock>,
) {
    val totalQuantity: Double get() = stock.sumOf { it.quantity }
}

/** Detail + images, assembled by [GetStoreCardDetailUseCase]. */
data class StoreCardOverview(
    val detail: StoreCardDetail,
    val images: List<StoreImage>,
    val imagesLoaded: Boolean,
)

sealed interface BarcodeLookupResult {
    data class Found(val card: StoreCardSummary) : BarcodeLookupResult
    data class Multiple(val cards: List<StoreCardSummary>) : BarcodeLookupResult
    data class NotFound(val code: String) : BarcodeLookupResult
}
