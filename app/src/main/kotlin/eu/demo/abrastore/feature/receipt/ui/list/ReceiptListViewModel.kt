package eu.demo.abrastore.feature.receipt.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.ui.toErrorUi
import eu.demo.abrastore.feature.receipt.domain.ReceiptRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReceiptListViewModel(
    private val repository: ReceiptRepository,
) : ViewModel() {

    val state: StateFlow<ReceiptListUiState>
        field = MutableStateFlow(ReceiptListUiState())

    private val _effects = Channel<ReceiptListEffect>(Channel.BUFFERED)
    val effects: Flow<ReceiptListEffect> = _effects.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        load(refresh = false)
    }

    fun onIntent(intent: ReceiptListIntent) {
        when (intent) {
            ReceiptListIntent.Retry -> load(refresh = false)
            ReceiptListIntent.Refresh -> load(refresh = true)
        }
    }

    private fun load(refresh: Boolean) {
        if (loadJob?.isActive == true) return
        val hasData = state.value.content is ReceiptListContent.Loaded
        state.update {
            if (refresh && hasData) it.copy(isRefreshing = true) else it.copy(content = ReceiptListContent.Loading)
        }
        loadJob = viewModelScope.launch {
            when (val result = repository.getReceiptsToBeStocked()) {
                is AppResult.Success -> state.update {
                    it.copy(
                        isRefreshing = false,
                        content = if (result.data.isEmpty()) ReceiptListContent.Empty else ReceiptListContent.Loaded(result.data),
                    )
                }
                is AppResult.Failure -> {
                    val error = result.error.toErrorUi()
                    if (refresh && hasData) {
                        state.update { it.copy(isRefreshing = false) }
                        _effects.send(ReceiptListEffect.ShowMessage(error.message))
                    } else {
                        state.update { it.copy(isRefreshing = false, content = ReceiptListContent.Error(error)) }
                    }
                }
            }
        }
    }
}
