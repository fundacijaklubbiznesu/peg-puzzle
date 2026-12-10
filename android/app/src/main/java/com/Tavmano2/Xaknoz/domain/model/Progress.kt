package com.Tavmano2.Xaknoz.domain.model

data class Progress(
    val unlockedStages: Int = 1,
    val chips: Int = 0,
    val boltsByStage: Map<Int, Int> = emptyMap(),
    val ownedSkins: Set<SkinId> = setOf(SkinId.PLASMA),
    val equippedSkin: SkinId = SkinId.PLASMA,
    val chipsCollected: Int = 0,
    val cleanWirings: Int = 0,
    val wallBounces: Int = 0,
    val fullMarks: Int = 0,
    val claimedMissions: Set<MissionId> = emptySet()
) {
    val totalBolts: Int get() = boltsByStage.values.sum()
    val clearedStages: Int get() = boltsByStage.count { it.value > 0 }
    fun boltsFor(index: Int): Int = boltsByStage[index] ?: 0
}
