package eu.demo.abrastore.feature.receipt.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.designsystem.component.StoreImagesUi
import eu.demo.abrastore.core.picture.domain.StoreCardImageRepository
import eu.demo.abrastore.core.ui.toErrorUi
import eu.demo.abrastore.feature.receipt.domain.ReceiptRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Loads the first receipt row and shows it immediately; the (possibly large) store card images
 * load afterwards and can be retried on their own.
 *
 * [receiptId] and [receiptNumber] come from the NavKey, so they survive process death with the back stack.
 */
class ReceiptDetailViewModel(
    private val receiptId: String,
    receiptNumber: String,
    private val receiptRepository: ReceiptRepository,
    private val imageRepository: StoreCardImageRepository,
) : ViewModel() {

    val state: StateFlow<ReceiptDetailUiState>
        field = MutableStateFlow(ReceiptDetailUiState(receiptNumber = receiptNumber))

    private var rowJob: Job? = null
    private var imagesJob: Job? = null

    init {
        loadRow()
    }

    fun onIntent(intent: ReceiptDetailIntent) {
        when (intent) {
            ReceiptDetailIntent.Retry -> loadRow()
            ReceiptDetailIntent.RetryImages -> retryImages()
        }
    }

    private fun loadRow() {
        if (rowJob?.isActive == true) return
        imagesJob?.cancel()
        state.update { it.copy(content = ReceiptDetailContent.Loading) }
        rowJob = viewModelScope.launch {
            when (val result = receiptRepository.getFirstRow(receiptId)) {
                is AppResult.Failure -> state.update {
                    it.copy(content = ReceiptDetailContent.Error(result.error.toErrorUi()))
                }
                is AppResult.Success -> {
                    val row = result.data
                    if (row == null) {
                        state.update { it.copy(content = ReceiptDetailContent.Empty) }
                        return@launch
                    }
                    val storeCardId = row.storeCardId
                    val images = if (storeCardId == null) StoreImagesUi.Loaded(emptyList()) else StoreImagesUi.Loading
                    state.update { it.copy(content = ReceiptDetailContent.Loaded(row, images)) }
                    if (storeCardId != null) loadImages(storeCardId)
                }
            }
        }
    }

    private fun retryImages() {
        val content = state.value.content as? ReceiptDetailContent.Loaded ?: return
        if (content.images != StoreImagesUi.Failed) return
        content.row.storeCardId?.let(::loadImages)
    }

    private fun loadImages(storeCardId: String) {
        if (imagesJob?.isActive == true) return
        setImages(StoreImagesUi.Loading)
        imagesJob = viewModelScope.launch {
            val images = when (val result = imageRepository.getImages(storeCardId)) {
                is AppResult.Success -> StoreImagesUi.Loaded(result.data)
                is AppResult.Failure -> StoreImagesUi.Failed
            }
            setImages(images)
        }
    }

    private fun setImages(images: StoreImagesUi) = state.update { current ->
        val content = current.content as? ReceiptDetailContent.Loaded ?: return@update current
        current.copy(content = content.copy(images = images))
    }
}
