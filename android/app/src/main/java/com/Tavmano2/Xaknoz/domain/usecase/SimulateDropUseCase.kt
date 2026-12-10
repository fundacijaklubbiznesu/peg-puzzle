package com.Tavmano2.Xaknoz.domain.usecase

import com.Tavmano2.Xaknoz.domain.model.DropResult
import com.Tavmano2.Xaknoz.domain.model.DropStep
import com.Tavmano2.Xaknoz.domain.model.PegType
import com.Tavmano2.Xaknoz.domain.model.Stage

class SimulateDropUseCase {

    operator fun invoke(stage: Stage, pegs: List<List<PegType>>): DropResult {
        val cols = stage.cols
        val rows = stage.rows
        val steps = ArrayList<DropStep>(rows + 2)
        val bounceRows = LinkedHashSet<Int>()
        val flipUsed = HashMap<Int, Boolean>()
        var lane = stage.dropColumn
        var row = 0
        var chips = 0
        var bounces = 0
        var jammed = false
        steps.add(DropStep(-1, lane))
        while (row in 0 until rows) {
            val type = pegs[row][lane]
            steps.add(DropStep(row, lane))
            if (type == PegType.BLOCK) {
                jammed = true
                break
            }
            if (stage.chipCells.contains(stage.cellKey(row, lane))) chips++
            var nextLane = lane
            var nextRow = row + 1
            when (type) {
                PegType.EMPTY -> nextLane = lane
                PegType.SLIDE_LEFT -> nextLane = lane - 1
                PegType.SLIDE_RIGHT -> nextLane = lane + 1
                PegType.FLIP -> {
                    val key = stage.cellKey(row, lane)
                    val goLeft = flipUsed[key] ?: true
                    nextLane = if (goLeft) lane - 1 else lane + 1
                    flipUsed[key] = !goLeft
                }
                PegType.BOOST -> nextRow = row + 2
                PegType.BLOCK -> nextLane = lane
            }
            if (nextLane < 0) {
                nextLane = -nextLane
                bounces++
                bounceRows.add(row)
            } else if (nextLane > cols - 1) {
                nextLane = 2 * (cols - 1) - nextLane
                bounces++
                bounceRows.add(row)
            }
            lane = nextLane.coerceIn(0, cols - 1)
            row = nextRow
        }
        val bin = lane.coerceIn(0, cols - 1)
        return DropResult(
            steps = steps,
            binIndex = bin,
            cleared = !jammed && bin == stage.goalBin,
            jammed = jammed,
            chips = chips,
            bounces = bounces,
            bounceRows = bounceRows
        )
    }
}
