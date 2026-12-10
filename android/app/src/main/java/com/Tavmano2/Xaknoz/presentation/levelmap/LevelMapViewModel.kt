package com.Tavmano2.Xaknoz.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.core.config.GameConfig
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LevelMapViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState(stageCount = GameConfig.STAGE_COUNT))
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            _state.update {
                it.copy(
                    stageCount = GameConfig.STAGE_COUNT,
                    unlockedStages = progress.unlockedStages,
                    bolts = progress.boltsByStage
                )
            }
        }
    }
}
