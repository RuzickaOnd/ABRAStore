package eu.demo.abrastore.feature.storecard.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.ui.toErrorUi
import eu.demo.abrastore.feature.storecard.domain.GetStoreCardDetailUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StoreCardDetailViewModel(
    private val storeCardId: String,
    private val getDetail: GetStoreCardDetailUseCase,
) : ViewModel() {

    val state: StateFlow<StoreCardDetailUiState>
        field = MutableStateFlow(StoreCardDetailUiState())

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onIntent(intent: StoreCardDetailIntent) {
        when (intent) {
            StoreCardDetailIntent.Retry -> load()
        }
    }

    private fun load() {
        if (loadJob?.isActive == true) return
        state.update { it.copy(content = StoreCardDetailContent.Loading) }
        loadJob = viewModelScope.launch {
            val content = when (val result = getDetail(storeCardId)) {
                is AppResult.Success -> StoreCardDetailContent.Loaded(result.data)
                is AppResult.Failure -> StoreCardDetailContent.Error(result.error.toErrorUi())
            }
            state.update { it.copy(content = content) }
        }
    }
}
