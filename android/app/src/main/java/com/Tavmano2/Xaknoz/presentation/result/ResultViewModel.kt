package com.Tavmano2.Xaknoz.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResultViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(ResultUiState())
    val state: StateFlow<ResultUiState> = _state.asStateFlow()

    fun bind(levelIndex: Int) {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            _state.update {
                it.copy(
                    chips = progress.chips,
                    bestBolts = progress.boltsFor(levelIndex),
                    unlockedStages = progress.unlockedStages
                )
            }
        }
    }
}
