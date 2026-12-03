package eu.demo.abrastore.feature.easteregg.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

sealed interface EasterEggEffect {
    data object Finished : EasterEggEffect
}

/**
 * Hidden ABRA celebration screen. It has no state, only a timer: after [DURATION] it asks to
 * return to the login screen. The timer lives in the ViewModel so rotation does not restart it.
 */
class EasterEggViewModel : ViewModel() {

    private val _effects = Channel<EasterEggEffect>(Channel.BUFFERED)
    val effects: Flow<EasterEggEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            delay(DURATION)
            _effects.send(EasterEggEffect.Finished)
        }
    }

    companion object {
        val DURATION = 5.seconds
    }
}
