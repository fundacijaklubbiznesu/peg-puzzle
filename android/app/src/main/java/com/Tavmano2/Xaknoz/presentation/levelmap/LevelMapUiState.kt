package com.Tavmano2.Xaknoz.presentation.levelmap

data class LevelMapUiState(
    val stageCount: Int = 12,
    val unlockedStages: Int = 1,
    val bolts: Map<Int, Int> = emptyMap()
)
