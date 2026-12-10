package com.Tavmano2.Xaknoz.domain.usecase

import com.Tavmano2.Xaknoz.domain.model.DropResult
import com.Tavmano2.Xaknoz.domain.model.Progress
import com.Tavmano2.Xaknoz.domain.model.Stage
import com.Tavmano2.Xaknoz.domain.model.StageSummary

class ScoreStageUseCase(
    private val stageCount: Int,
    private val chipsPerBolt: Int
) {

    fun summarise(
        stage: Stage,
        run: DropResult,
        switchesLeft: Int,
        previewHidden: Boolean
    ): StageSummary {
        val allChips = stage.chipCells.isNotEmpty() && run.chips >= stage.chipCells.size
        var bolts = 0
        if (run.cleared) {
            bolts = 1
            if (allChips) bolts++
            if (switchesLeft > 0 || previewHidden) bolts++
        }
        val lanes = run.steps.filter { it.row >= 0 }.map { it.lane }
        return StageSummary(
            levelIndex = stage.index,
            cleared = run.cleared,
            jammed = run.jammed,
            bolts = bolts,
            chips = run.chips,
            switchesLeft = switchesLeft,
            bounces = run.bounces,
            binIndex = run.binIndex,
            goalBin = stage.goalBin,
            cols = stage.cols,
            rows = stage.rows,
            lanes = lanes,
            hasNextStage = stage.index + 1 < stageCount
        )
    }

    fun apply(progress: Progress, summary: StageSummary): Progress {
        val previousBolts = progress.boltsFor(summary.levelIndex)
        val bestBolts = maxOf(previousBolts, summary.bolts)
        val gainedBolts = (bestBolts - previousBolts).coerceAtLeast(0)
        val unlocked = if (summary.cleared) {
            maxOf(progress.unlockedStages, minOf(summary.levelIndex + 2, stageCount))
        } else {
            progress.unlockedStages
        }
        val boltMap = if (summary.bolts > previousBolts) {
            progress.boltsByStage + (summary.levelIndex to summary.bolts)
        } else {
            progress.boltsByStage
        }
        return progress.copy(
            unlockedStages = unlocked,
            chips = progress.chips + summary.chips + gainedBolts * chipsPerBolt,
            boltsByStage = boltMap,
            chipsCollected = progress.chipsCollected + summary.chips,
            cleanWirings = progress.cleanWirings + if (summary.cleared && summary.switchesLeft > 0) 1 else 0,
            wallBounces = progress.wallBounces + summary.bounces,
            fullMarks = progress.fullMarks + if (summary.bolts >= 3 && previousBolts < 3) 1 else 0
        )
    }
}
