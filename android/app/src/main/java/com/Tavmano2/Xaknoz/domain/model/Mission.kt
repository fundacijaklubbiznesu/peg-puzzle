package com.Tavmano2.Xaknoz.domain.model

enum class MissionId {
    CHIP_HUNTER,
    CLEAN_WIRING,
    WALL_ARTIST,
    FULL_MARKS
}

data class Mission(
    val id: MissionId,
    val target: Int,
    val reward: Int
)

data class MissionProgress(
    val mission: Mission,
    val current: Int,
    val claimed: Boolean
) {
    val complete: Boolean get() = current >= mission.target
    val fraction: Float
        get() = if (mission.target <= 0) 0f else (current.toFloat() / mission.target).coerceIn(0f, 1f)
}
