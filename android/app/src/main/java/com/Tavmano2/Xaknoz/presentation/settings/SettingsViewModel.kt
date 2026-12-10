package com.Tavmano2.Xaknoz.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.domain.model.AppSettings
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import com.Tavmano2.Xaknoz.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val resetChannel = Channel<Boolean>(Channel.BUFFERED)
    val resetDone: Flow<Boolean> = resetChannel.receiveAsFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { settingsRepository.load() }
            _state.update { it.copy(settings = loaded) }
        }
    }

    fun togglePathPreview() {
        store(_state.value.settings.copy(pathPreview = !_state.value.settings.pathPreview))
    }

    fun toggleHighContrast() {
        store(_state.value.settings.copy(highContrast = !_state.value.settings.highContrast))
    }

    fun setFastDrop(fast: Boolean) {
        store(_state.value.settings.copy(fastDrop = fast))
    }

    fun askReset() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun dismissReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { progressRepository.wipe() }
            _state.update { it.copy(confirmReset = false, wiped = true) }
            resetChannel.send(true)
        }
    }

    private fun store(updated: AppSettings) {
        _state.update { it.copy(settings = updated) }
        viewModelScope.launch {
            withContext(Dispatchers.IO) { settingsRepository.save(updated) }
        }
    }
}
