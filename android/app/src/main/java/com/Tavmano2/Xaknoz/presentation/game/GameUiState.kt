package com.Tavmano2.Xaknoz.presentation.game

import com.Tavmano2.Xaknoz.domain.model.DropStep
import com.Tavmano2.Xaknoz.domain.model.PegType
import com.Tavmano2.Xaknoz.domain.model.Stage

enum class GamePhase { BUILDING, FALLING, DONE }

data class GameUiState(
    val loading: Boolean = true,
    val stage: Stage? = null,
    val pegs: List<List<PegType>> = emptyList(),
    val switchesLeft: Int = 0,
    val phase: GamePhase = GamePhase.BUILDING,
    val path: List<DropStep> = emptyList(),
    val tokenStep: Int = 0,
    val flashCell: Int = -1,
    val shakeCell: Int = -1,
    val collected: Set<Int> = emptySet(),
    val bounceRow: Int = -1,
    val budgetAlert: Boolean = false,
    val showPreview: Boolean = true,
    val highContrast: Boolean = false,
    val fastDrop: Boolean = false,
    val paused: Boolean = false,
    val skinTint: Long = 0xFFFF006E,
    val trailTint: Long = 0xFFFF6FB5
)
