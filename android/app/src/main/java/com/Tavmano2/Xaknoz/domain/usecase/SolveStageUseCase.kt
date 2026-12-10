package com.Tavmano2.Xaknoz.domain.usecase

import com.Tavmano2.Xaknoz.domain.model.PegCycle
import com.Tavmano2.Xaknoz.domain.model.PegType
import com.Tavmano2.Xaknoz.domain.model.Stage

class SolveStageUseCase(
    private val simulate: SimulateDropUseCase,
    private val stateCap: Int,
    private val maxEdits: Int = 3
) {

    operator fun invoke(stage: Stage): Boolean {
        if (simulate(stage, stage.pegs).cleared) return false
        var explored = 0
        var frontier = listOf(Candidate(stage.pegs, stage.switchBudget))
        var depth = 0
        while (depth < maxEdits && frontier.isNotEmpty()) {
            val next = ArrayList<Candidate>()
            for (candidate in frontier) {
                val run = simulate(stage, candidate.pegs)
                explored++
                if (explored > stateCap) return false
                if (run.cleared) return true
                if (candidate.remaining <= 0) continue
                for (step in run.steps) {
                    if (step.row < 0) continue
                    if (!stage.isEditable(step.row, step.lane)) continue
                    val current = candidate.pegs[step.row][step.lane]
                    for (shift in 1..3) {
                        if (shift > candidate.remaining) break
                        val replacement = PegCycle.stepBy(current, shift)
                        if (replacement == current) continue
                        next.add(
                            Candidate(
                                withPeg(candidate.pegs, step.row, step.lane, replacement),
                                candidate.remaining - shift
                            )
                        )
                    }
                }
            }
            frontier = if (next.size > stateCap) next.subList(0, stateCap) else next
            depth++
        }
        for (candidate in frontier) {
            explored++
            if (explored > stateCap) return false
            if (simulate(stage, candidate.pegs).cleared) return true
        }
        return false
    }

    private fun withPeg(
        pegs: List<List<PegType>>,
        row: Int,
        col: Int,
        value: PegType
    ): List<List<PegType>> = pegs.mapIndexed { r, line ->
        if (r != row) line else line.mapIndexed { c, type -> if (c != col) type else value }
    }

    private data class Candidate(val pegs: List<List<PegType>>, val remaining: Int)
}
