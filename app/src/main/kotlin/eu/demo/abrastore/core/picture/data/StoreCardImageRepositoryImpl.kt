package eu.demo.abrastore.core.picture.data

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DispatcherProvider
import eu.demo.abrastore.core.network.safeApiCall
import eu.demo.abrastore.core.picture.domain.StoreCardImageRepository
import eu.demo.abrastore.core.picture.domain.StoreImage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64

class StoreCardImageRepositoryImpl(
    private val api: PictureApi,
    private val json: Json,
    private val dispatchers: DispatcherProvider,
) : StoreCardImageRepository {

    override suspend fun getImages(storeCardId: String): AppResult<List<StoreImage>> =
        withContext(dispatchers.io) {
            safeApiCall(json) {
                coroutineScope {
                    val main = async { api.storeCardMainPicture(storeCardId).pictureId }
                    val rows = async { api.storeCardPictures(storeCardId) }
                    val pictureIds = buildList {
                        main.await()?.let(::add)
                        rows.await().sortedBy { it.posIndex }.mapNotNullTo(this) { it.pictureId }
                    }.filter { it.isNotBlank() }.distinct().take(MAX_IMAGES)

                    pictureIds
                        .map { id -> async { api.picture(id).toStoreImage() } }
                        .awaitAll()
                        .filterNotNull()
                }
            }
        }

    private fun PictureDto.toStoreImage(): StoreImage? {
        val data = pictureData?.takeIf { it.isNotBlank() } ?: return null
        val bytes = runCatching { Base64.decode(data) }.getOrNull() ?: return null
        return StoreImage(id = id, bytes = bytes)
    }

    private companion object {
        const val MAX_IMAGES = 20
    }
}
