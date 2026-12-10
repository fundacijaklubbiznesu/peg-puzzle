package com.Tavmano2.Xaknoz.domain.usecase

import com.Tavmano2.Xaknoz.domain.model.Mission
import com.Tavmano2.Xaknoz.domain.model.MissionId
import com.Tavmano2.Xaknoz.domain.model.MissionProgress
import com.Tavmano2.Xaknoz.domain.model.Progress

class UpdateMissionsUseCase(private val pool: List<Mission>) {

    fun board(progress: Progress): List<MissionProgress> = pool.map { mission ->
        MissionProgress(
            mission = mission,
            current = valueOf(mission.id, progress).coerceAtMost(mission.target),
            claimed = progress.claimedMissions.contains(mission.id)
        )
    }

    fun claim(progress: Progress, id: MissionId): Progress {
        val mission = pool.firstOrNull { it.id == id } ?: return progress
        if (progress.claimedMissions.contains(id)) return progress
        if (valueOf(id, progress) < mission.target) return progress
        return progress.copy(
            chips = progress.chips + mission.reward,
            claimedMissions = progress.claimedMissions + id
        )
    }

    private fun valueOf(id: MissionId, progress: Progress): Int = when (id) {
        MissionId.CHIP_HUNTER -> progress.chipsCollected
        MissionId.CLEAN_WIRING -> progress.cleanWirings
        MissionId.WALL_ARTIST -> progress.wallBounces
        MissionId.FULL_MARKS -> progress.fullMarks
    }
}
