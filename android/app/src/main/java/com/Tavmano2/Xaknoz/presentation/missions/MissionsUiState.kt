package com.Tavmano2.Xaknoz.presentation.missions

import com.Tavmano2.Xaknoz.domain.model.MissionProgress

data class MissionsUiState(
    val chips: Int = 0,
    val board: List<MissionProgress> = emptyList()
)
