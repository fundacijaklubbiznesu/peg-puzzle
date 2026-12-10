package com.Tavmano2.Xaknoz.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.domain.model.MissionId
import com.Tavmano2.Xaknoz.domain.model.Progress
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import com.Tavmano2.Xaknoz.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MissionsViewModel(
    private val progressRepository: ProgressRepository,
    private val missions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            publish(progress)
        }
    }

    fun claim(id: MissionId) {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            val updated = missions.claim(progress, id)
            if (updated == progress) return@launch
            withContext(Dispatchers.IO) { progressRepository.save(updated) }
            publish(updated)
        }
    }

    private fun publish(progress: Progress) {
        _state.value = MissionsUiState(
            chips = progress.chips,
            board = missions.board(progress)
        )
    }
}
