package eu.demo.abrastore.core.picture.domain

import eu.demo.abrastore.core.common.AppResult

/** Images attached to a store card ("skladová karta"); shared by the receipt and store card features. */
interface StoreCardImageRepository {
    /** All images of the store card (main picture first, then the picture collection), deduplicated. */
    suspend fun getImages(storeCardId: String): AppResult<List<StoreImage>>
}
