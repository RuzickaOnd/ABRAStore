package eu.demo.abrastore.feature.storecard.ui.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eu.demo.abrastore.R
import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.ui.toErrorUi
import eu.demo.abrastore.core.ui.uiText
import eu.demo.abrastore.feature.storecard.domain.BarcodeLookupResult
import eu.demo.abrastore.feature.storecard.domain.FindStoreCardByBarcodeUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class ScannerViewModel(
    private val findByBarcode: FindStoreCardByBarcodeUseCase,
    private val clock: Clock,
) : ViewModel() {

    val state: StateFlow<ScannerUiState>
        field = MutableStateFlow(ScannerUiState())

    private val _effects = Channel<ScannerEffect>(Channel.BUFFERED)
    val effects: Flow<ScannerEffect> = _effects.receiveAsFlow()

    private var lastAttempt: Pair<String, Instant>? = null

    fun onIntent(intent: ScannerIntent) {
        when (intent) {
            is ScannerIntent.BarcodeDetected -> onBarcode(intent.rawValue)
        }
    }

    private fun onBarcode(rawValue: String) {
        val code = FindStoreCardByBarcodeUseCase.normalize(rawValue)
        if (code.isEmpty() || state.value.isLookingUp) return
        // The analyzer reports the same code on every frame; ignore repeats for a moment.
        val now = clock.now()
        lastAttempt?.let { (lastCode, at) -> if (lastCode == code && now - at < REPEAT_WINDOW) return }
        lastAttempt = code to now

        state.update { it.copy(isLookingUp = true, lastCode = code, message = null) }
        viewModelScope.launch {
            when (val result = findByBarcode(code)) {
                is AppResult.Success -> when (val lookup = result.data) {
                    is BarcodeLookupResult.Found -> {
                        state.update { it.copy(isLookingUp = false) }
                        _effects.send(ScannerEffect.OpenDetail(lookup.card.id))
                    }
                    is BarcodeLookupResult.Multiple -> {
                        state.update { it.copy(isLookingUp = false) }
                        _effects.send(ScannerEffect.OpenSearch(code))
                    }
                    is BarcodeLookupResult.NotFound -> state.update {
                        it.copy(isLookingUp = false, message = uiText(R.string.scanner_not_found, code))
                    }
                }
                is AppResult.Failure -> state.update {
                    it.copy(isLookingUp = false, message = result.error.toErrorUi().message)
                }
            }
        }
    }

    private companion object {
        val REPEAT_WINDOW = 3.seconds
    }
}
