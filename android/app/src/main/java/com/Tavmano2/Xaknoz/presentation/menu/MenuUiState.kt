package com.Tavmano2.Xaknoz.presentation.menu

import com.Tavmano2.Xaknoz.domain.model.SkinId

data class MenuUiState(
    val chips: Int = 0,
    val bestBolts: Int = 0,
    val clearedStages: Int = 0,
    val stageCount: Int = 12,
    val nextStage: Int = 0,
    val equippedSkin: SkinId = SkinId.PLASMA,
    val skinTint: Long = 0xFFFF006E
)
