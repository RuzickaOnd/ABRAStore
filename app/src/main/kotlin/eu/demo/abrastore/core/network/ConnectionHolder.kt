package eu.demo.abrastore.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** In-memory active connection used by [AbraInterceptor]. Filled on login / session restore, cleared on logout. */
class ConnectionHolder {
    val current: StateFlow<ConnectionConfig?>
        field = MutableStateFlow<ConnectionConfig?>(null)

    fun set(config: ConnectionConfig?) {
        current.value = config
    }
}
