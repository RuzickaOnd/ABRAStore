package eu.demo.abrastore.feature.storecard.domain

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.picture.domain.StoreCardImageRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Loads the card detail and its images in parallel; images are best effort. */
class GetStoreCardDetailUseCase(
    private val repository: StoreCardRepository,
    private val imageRepository: StoreCardImageRepository,
) {
    suspend operator fun invoke(storeCardId: String): AppResult<StoreCardOverview> = coroutineScope {
        val images = async { imageRepository.getImages(storeCardId) }
        when (val detail = repository.getDetail(storeCardId)) {
            is AppResult.Failure -> {
                images.cancel()
                detail
            }
            is AppResult.Success -> {
                val overview = when (val loaded = images.await()) {
                    is AppResult.Success -> StoreCardOverview(detail.data, loaded.data, imagesLoaded = true)
                    is AppResult.Failure -> StoreCardOverview(detail.data, emptyList(), imagesLoaded = false)
                }
                AppResult.Success(overview)
            }
        }
    }
}
