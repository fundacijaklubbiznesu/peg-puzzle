package com.Tavmano2.Xaknoz.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.core.config.GameConfig
import com.Tavmano2.Xaknoz.data.sample.SampleData
import com.Tavmano2.Xaknoz.domain.model.StageSummary
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import com.Tavmano2.Xaknoz.domain.repository.SettingsRepository
import com.Tavmano2.Xaknoz.domain.usecase.CyclePegUseCase
import com.Tavmano2.Xaknoz.domain.usecase.GenerateStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.ScoreStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.SimulateDropUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateStage: GenerateStageUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val scoreStage: ScoreStageUseCase,
    private val cyclePeg: CyclePegUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val roundChannel = Channel<StageSummary>(Channel.BUFFERED)
    val rounds: Flow<StageSummary> = roundChannel.receiveAsFlow()

    private var dropJob: Job? = null
    private var loadedKey: Int = Int.MIN_VALUE

    fun openStage(levelIndex: Int, attempt: Int) {
        val key = levelIndex * 1000 + attempt
        if (loadedKey == key && _state.value.stage != null) return
        loadedKey = key
        dropJob?.cancel()
        dropJob = null
        viewModelScope.launch {
            _state.value = GameUiState(loading = true)
            val settings = withContext(Dispatchers.IO) { settingsRepository.load() }
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            val stage = withContext(Dispatchers.Default) { generateStage(levelIndex, attempt) }
            val skin = SampleData.skinFor(progress.equippedSkin)
            val preview = simulateDrop(stage, stage.pegs)
            _state.value = GameUiState(
                loading = false,
                stage = stage,
                pegs = stage.pegs,
                switchesLeft = stage.switchBudget,
                phase = GamePhase.BUILDING,
                path = preview.steps,
                tokenStep = 0,
                showPreview = settings.pathPreview,
                highContrast = settings.highContrast,
                fastDrop = settings.fastDrop,
                skinTint = skin.tint,
                trailTint = skin.trail
            )
        }
    }

    fun onNodeTap(row: Int, col: Int) {
        val current = _state.value
        val stage = current.stage ?: return
        if (current.phase != GamePhase.BUILDING || current.paused) return
        val key = stage.cellKey(row, col)
        if (!stage.isEditable(row, col)) {
            flashShake(key)
            return
        }
        if (current.switchesLeft <= 0) {
            alertBudget()
            return
        }
        val pegs = cyclePeg(current.pegs, row, col)
        val preview = simulateDrop(stage, pegs)
        _state.update {
            it.copy(
                pegs = pegs,
                switchesLeft = (it.switchesLeft - 1).coerceAtLeast(0),
                path = preview.steps,
                flashCell = key,
                shakeCell = -1
            )
        }
        viewModelScope.launch {
            delay(170)
            _state.update { if (it.flashCell == key) it.copy(flashCell = -1) else it }
        }
    }

    fun onReset() {
        val current = _state.value
        val stage = current.stage ?: return
        if (current.phase == GamePhase.FALLING) return
        val preview = simulateDrop(stage, stage.pegs)
        _state.update {
            it.copy(
                pegs = stage.pegs,
                switchesLeft = stage.switchBudget,
                path = preview.steps,
                tokenStep = 0,
                collected = emptySet(),
                flashCell = -1,
                shakeCell = -1,
                budgetAlert = false,
                bounceRow = -1,
                paused = false,
                phase = GamePhase.BUILDING
            )
        }
    }

    fun onDrop() {
        val current = _state.value
        val stage = current.stage ?: return
        if (current.phase != GamePhase.BUILDING || current.paused) return
        val run = simulateDrop(stage, current.pegs)
        val stepMs = if (current.fastDrop) GameConfig.ROW_STEP_FAST_MS else GameConfig.ROW_STEP_NORMAL_MS
        _state.update {
            it.copy(
                phase = GamePhase.FALLING,
                path = run.steps,
                tokenStep = 0,
                collected = emptySet(),
                bounceRow = -1
            )
        }
        dropJob?.cancel()
        dropJob = viewModelScope.launch {
            for (index in 1 until run.steps.size) {
                delay(stepMs)
                val step = run.steps[index]
                val key = stage.cellKey(step.row, step.lane)
                val picked = stage.chipCells.contains(key)
                _state.update {
                    it.copy(
                        tokenStep = index,
                        flashCell = key,
                        collected = if (picked) it.collected + key else it.collected,
                        bounceRow = if (run.bounceRows.contains(step.row)) step.row else -1
                    )
                }
            }
            delay(stepMs)
            val switchesLeft = _state.value.switchesLeft
            val previewHidden = !_state.value.showPreview
            val summary = scoreStage.summarise(stage, run, switchesLeft, previewHidden)
            withContext(Dispatchers.IO) {
                val stored = progressRepository.load()
                progressRepository.save(scoreStage.apply(stored, summary))
            }
            _state.update { it.copy(phase = GamePhase.DONE, flashCell = -1) }
            roundChannel.send(summary)
        }
    }

    fun onPause() {
        if (_state.value.phase == GamePhase.FALLING) return
        _state.update { it.copy(paused = true) }
    }

    fun onResume() {
        _state.update { it.copy(paused = false) }
    }

    fun pauseDrop() {
        dropJob?.cancel()
        dropJob = null
    }

    private fun flashShake(key: Int) {
        _state.update { it.copy(shakeCell = key) }
        viewModelScope.launch {
            delay(180)
            _state.update { if (it.shakeCell == key) it.copy(shakeCell = -1) else it }
        }
    }

    private fun alertBudget() {
        _state.update { it.copy(budgetAlert = true) }
        viewModelScope.launch {
            delay(220)
            _state.update { it.copy(budgetAlert = false) }
        }
    }
}
