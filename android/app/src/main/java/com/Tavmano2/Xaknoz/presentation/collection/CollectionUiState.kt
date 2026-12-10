package com.Tavmano2.Xaknoz.presentation.collection

import com.Tavmano2.Xaknoz.domain.model.Skin
import com.Tavmano2.Xaknoz.domain.model.SkinId

data class CollectionUiState(
    val chips: Int = 0,
    val catalog: List<Skin> = emptyList(),
    val owned: Set<SkinId> = emptySet(),
    val equipped: SkinId = SkinId.PLASMA
)
