package eu.demo.abrastore.feature.storecard.ui.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.ui.toErrorUi
import eu.demo.abrastore.feature.storecard.domain.BarcodeLookupResult
import eu.demo.abrastore.feature.storecard.domain.FindStoreCardByBarcodeUseCase
import eu.demo.abrastore.feature.storecard.domain.SearchStoreCardsUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(SavedStateHandleSaveableApi::class, FlowPreview::class)
class StoreCardSearchViewModel(
    initialQuery: String?,
    private val search: SearchStoreCardsUseCase,
    private val findByBarcode: FindStoreCardByBarcodeUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val query: TextFieldState by savedStateHandle.saveable(saver = TextFieldState.Saver) {
        TextFieldState(initialQuery.orEmpty())
    }

    val state: StateFlow<StoreCardSearchUiState>
        field = MutableStateFlow(StoreCardSearchUiState())

    private val _effects = Channel<StoreCardSearchEffect>(Channel.BUFFERED)
    val effects: Flow<StoreCardSearchEffect> = _effects.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        if (query.text.isNotEmpty()) runSearch(query.text.toString())
        viewModelScope.launch {
            snapshotFlow { query.text.toString() }
                .map { it.trim() }
                .distinctUntilChanged()
                .drop(1)
                .debounce(SEARCH_DEBOUNCE_MS)
                .collect(::runSearch)
        }
    }

    fun onIntent(intent: StoreCardSearchIntent) {
        when (intent) {
            StoreCardSearchIntent.Submit -> submit()
            StoreCardSearchIntent.Retry -> runSearch(query.text.toString())
            StoreCardSearchIntent.Clear -> {
                query.clearText()
                searchJob?.cancel()
                state.update { it.copy(content = StoreCardSearchContent.Idle) }
            }
        }
    }

    private fun runSearch(rawQuery: String) {
        searchJob?.cancel()
        val text = rawQuery.trim()
        if (text.length < SearchStoreCardsUseCase.MIN_QUERY_LENGTH) {
            state.update { it.copy(content = StoreCardSearchContent.Idle) }
            return
        }
        state.update { it.copy(content = StoreCardSearchContent.Loading) }
        searchJob = viewModelScope.launch {
            val content = when (val result = search(text)) {
                is AppResult.Success ->
                    if (result.data.isEmpty()) StoreCardSearchContent.Empty(text) else StoreCardSearchContent.Results(result.data)
                is AppResult.Failure -> StoreCardSearchContent.Error(result.error.toErrorUi())
            }
            state.update { it.copy(content = content) }
        }
    }

    /** Exact code/EAN match opens the detail directly (typical for keyboard-wedge scanners). */
    private fun submit() {
        val code = FindStoreCardByBarcodeUseCase.normalize(query.text.toString())
        if (code.isEmpty()) return
        searchJob?.cancel()
        state.update { it.copy(content = StoreCardSearchContent.Loading) }
        searchJob = viewModelScope.launch {
            when (val result = findByBarcode(code)) {
                is AppResult.Success -> when (val lookup = result.data) {
                    is BarcodeLookupResult.Found -> {
                        state.update { it.copy(content = StoreCardSearchContent.Results(listOf(lookup.card))) }
                        _effects.send(StoreCardSearchEffect.OpenDetail(lookup.card.id))
                    }
                    is BarcodeLookupResult.Multiple ->
                        state.update { it.copy(content = StoreCardSearchContent.Results(lookup.cards)) }
                    is BarcodeLookupResult.NotFound -> {
                        // Not a code/EAN → fall back to the full-text style search.
                        searchJob = null
                        runSearch(query.text.toString())
                    }
                }
                is AppResult.Failure -> {
                    val error = result.error.toErrorUi()
                    state.update { it.copy(content = StoreCardSearchContent.Error(error)) }
                }
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
