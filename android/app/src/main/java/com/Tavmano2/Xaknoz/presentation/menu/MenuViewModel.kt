package com.Tavmano2.Xaknoz.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.core.config.GameConfig
import com.Tavmano2.Xaknoz.data.sample.SampleData
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState(stageCount = GameConfig.STAGE_COUNT))
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            val skin = SampleData.skinFor(progress.equippedSkin)
            _state.update {
                it.copy(
                    chips = progress.chips,
                    bestBolts = progress.totalBolts,
                    clearedStages = progress.clearedStages,
                    stageCount = GameConfig.STAGE_COUNT,
                    nextStage = (progress.unlockedStages - 1).coerceIn(0, GameConfig.STAGE_COUNT - 1),
                    equippedSkin = progress.equippedSkin,
                    skinTint = skin.tint
                )
            }
        }
    }
}
