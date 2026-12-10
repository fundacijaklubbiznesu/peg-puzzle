package com.Tavmano2.Xaknoz.domain.usecase

import com.Tavmano2.Xaknoz.domain.model.PegCycle
import com.Tavmano2.Xaknoz.domain.model.PegType
import com.Tavmano2.Xaknoz.domain.model.Stage
import kotlin.math.abs
import kotlin.random.Random

class GenerateStageUseCase(
    private val simulate: SimulateDropUseCase,
    private val solve: SolveStageUseCase,
    private val fallbacks: List<Stage>,
    private val cols: Int,
    private val rows: Int,
    private val attempts: Int
) {

    operator fun invoke(levelIndex: Int, attempt: Int): Stage {
        for (tries in 0 until attempts) {
            val seed = levelIndex * 7919 xor ((attempt + tries + 1) * 104729)
            val stage = build(levelIndex, seed)
            if (solve(stage)) return stage
        }
        val fallback = fallbacks[levelIndex % fallbacks.size]
        return fallback.copy(index = levelIndex, switchBudget = budgetFor(levelIndex))
    }

    fun budgetFor(levelIndex: Int): Int = when {
        levelIndex < 4 -> 3 + levelIndex % 2
        levelIndex < 8 -> 5
        else -> 6 + levelIndex % 2
    }

    private fun build(levelIndex: Int, seed: Int): Stage {
        val random = Random(seed)
        val budget = budgetFor(levelIndex)
        val dropColumn = random.nextInt(cols)
        var goalBin = random.nextInt(cols)
        var guard = 0
        while (abs(goalBin - dropColumn) < 2 && guard < 24) {
            goalBin = random.nextInt(cols)
            guard++
        }
        if (abs(goalBin - dropColumn) < 2) {
            goalBin = if (dropColumn < cols / 2) cols - 1 else 0
        }

        val pegs = MutableList(rows) { MutableList(cols) { PegType.EMPTY } }
        val fixed = MutableList(rows) { MutableList(cols) { false } }
        val routeCells = ArrayList<Int>()
        var lane = dropColumn
        for (row in 0 until rows) {
            val remaining = rows - row - 1
            val options = ArrayList<Pair<PegType, Int>>(3)
            for (candidate in ROUTE_TYPES) {
                val target = reflect(lane + shiftOf(candidate))
                if (abs(target - goalBin) <= remaining) options.add(candidate to target)
            }
            val pick = if (options.isEmpty()) PegType.EMPTY to reflect(lane) else options[random.nextInt(options.size)]
            pegs[row][lane] = pick.first
            routeCells.add(row * cols + lane)
            lane = pick.second
        }

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                if (routeCells.contains(row * cols + col)) continue
                val roll = random.nextInt(100)
                when {
                    roll < 16 -> {
                        pegs[row][col] = if (random.nextBoolean()) PegType.SLIDE_LEFT else PegType.SLIDE_RIGHT
                        fixed[row][col] = true
                    }
                    roll < 22 && row in 1 until rows - 1 -> {
                        pegs[row][col] = PegType.BOOST
                        fixed[row][col] = true
                    }
                    roll < 28 && row in 2 until rows - 1 -> {
                        pegs[row][col] = PegType.BLOCK
                        fixed[row][col] = true
                    }
                }
            }
        }

        val chipSlots = routeCells.filterIndexed { index, _ -> index in 2 until rows - 1 }
        val chipCount = 1 + random.nextInt(3)
        val chipCells = LinkedHashSet<Int>()
        if (chipSlots.isNotEmpty()) {
            repeat(chipCount) { chipCells.add(chipSlots[random.nextInt(chipSlots.size)]) }
        }

        val scrambleSlots = routeCells.filterIndexed { index, _ -> index >= 1 }.toMutableList()
        var spend = budget
        var changes = 0
        val wanted = 1 + random.nextInt(3)
        while (changes < wanted && spend > 0 && scrambleSlots.isNotEmpty()) {
            val key = scrambleSlots.removeAt(random.nextInt(scrambleSlots.size))
            val row = key / cols
            val col = key % cols
            val maxShift = minOf(3, spend)
            val shift = 1 + random.nextInt(maxShift)
            val replacement = PegCycle.stepBy(pegs[row][col], shift)
            if (replacement == pegs[row][col]) continue
            pegs[row][col] = replacement
            spend -= shift
            changes++
        }

        val stage = Stage(
            index = levelIndex,
            seed = seed,
            cols = cols,
            rows = rows,
            pegs = pegs.map { it.toList() },
            fixed = fixed.map { it.toList() },
            chipCells = chipCells,
            dropColumn = dropColumn,
            goalBin = goalBin,
            switchBudget = budget
        )
        if (changes == 0 || simulate(stage, stage.pegs).cleared) {
            val midKey = routeCells[rows / 2]
            val row = midKey / cols
            val col = midKey % cols
            val mutated = stage.pegs.mapIndexed { r, line ->
                if (r != row) line else line.mapIndexed { c, type ->
                    if (c != col) type else PegCycle.stepBy(type, 1)
                }
            }
            return stage.copy(pegs = mutated)
        }
        return stage
    }

    private fun shiftOf(type: PegType): Int = when (type) {
        PegType.SLIDE_LEFT -> -1
        PegType.SLIDE_RIGHT -> 1
        else -> 0
    }

    private fun reflect(lane: Int): Int {
        var value = lane
        if (value < 0) value = -value
        if (value > cols - 1) value = 2 * (cols - 1) - value
        return value.coerceIn(0, cols - 1)
    }

    private companion object {
        val ROUTE_TYPES = listOf(PegType.EMPTY, PegType.SLIDE_LEFT, PegType.SLIDE_RIGHT)
    }
}
