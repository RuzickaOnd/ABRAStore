package eu.demo.abrastore.feature.receipt.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReceiptCardDto(
    val id: String,
    @SerialName("displayname") val displayName: String? = null,
    @SerialName("createdat\$date") val createdAt: String? = null,
    @SerialName("firm_id.name") val firmName: String? = null,
)

@Serializable
data class ReceiptRowDto(
    val id: String,
    @SerialName("posindex") val posIndex: Int = 0,
    val quantity: Double = 0.0,
    @SerialName("qunit") val unit: String? = null,
    @SerialName("store_id.code") val storeCode: String? = null,
    @SerialName("store_id.name") val storeName: String? = null,
    @SerialName("storecard_id") val storeCardId: String? = null,
    @SerialName("storecard_id.code") val storeCardCode: String? = null,
    @SerialName("storecard_id.name") val storeCardName: String? = null,
)
