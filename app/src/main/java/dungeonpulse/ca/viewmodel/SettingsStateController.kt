package dungeonpulse.ca.viewmodel

import dungeonpulse.ca.util.DungeonSettings
import dungeonpulse.ca.util.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** State holder backing the Settings Compose screen. */
class SettingsStateController(
    private val store: SettingsStore,
) {
    private val _state = MutableStateFlow(store.read())
    val state: StateFlow<DungeonSettings> = _state.asStateFlow()

    fun update(transform: (DungeonSettings) -> DungeonSettings) {
        val next = transform(_state.value)
        store.save(next)
        _state.value = store.read()
    }
}
