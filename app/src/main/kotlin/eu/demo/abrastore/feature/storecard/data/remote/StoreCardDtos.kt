package eu.demo.abrastore.feature.storecard.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StoreCardSummaryDto(
    val id: String,
    val code: String? = null,
    val name: String? = null,
    val ean: String? = null,
    @SerialName("mainunitcode") val mainUnitCode: String? = null,
)

@Serializable
data class StoreCardDetailDto(
    val id: String,
    val code: String? = null,
    val name: String? = null,
    @SerialName("shortname") val shortName: String? = null,
    val ean: String? = null,
    @SerialName("mainunitcode") val mainUnitCode: String? = null,
    @SerialName("storecardcategory_id.name") val categoryName: String? = null,
    val specification: String? = null,
    val note: String? = null,
    @SerialName("vatrate") val vatRate: Double? = null,
)

@Serializable
data class StoreUnitDto(
    val id: String,
    val code: String? = null,
    val ean: String? = null,
    @SerialName("unitrate") val unitRate: Double = 1.0,
    @SerialName("ismain") val isMain: Boolean = false,
    val description: String? = null,
)

@Serializable
data class StoreSubCardDto(
    val id: String,
    @SerialName("store_id.code") val storeCode: String? = null,
    @SerialName("store_id.name") val storeName: String? = null,
    val quantity: Double = 0.0,
)
