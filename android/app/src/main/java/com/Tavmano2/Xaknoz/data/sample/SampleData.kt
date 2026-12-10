package com.Tavmano2.Xaknoz.data.sample

import com.Tavmano2.Xaknoz.domain.model.Mission
import com.Tavmano2.Xaknoz.domain.model.MissionId
import com.Tavmano2.Xaknoz.domain.model.PegType
import com.Tavmano2.Xaknoz.domain.model.Skin
import com.Tavmano2.Xaknoz.domain.model.SkinId
import com.Tavmano2.Xaknoz.domain.model.Stage

object SampleData {

    val SKIN_CATALOG: List<Skin> = listOf(
        Skin(SkinId.PLASMA, 0, 0xFFFF006E, 0xFFFF6FB5),
        Skin(SkinId.AMBER, 40, 0xFFFFC14D, 0xFFFFE2A3),
        Skin(SkinId.FROST, 80, 0xFF00F5FF, 0xFFB7FBFF),
        Skin(SkinId.VOLT, 140, 0xFF7CFF6B, 0xFFD2FFCC),
        Skin(SkinId.EMBER, 220, 0xFFFF7A45, 0xFFFFC2A6),
        Skin(SkinId.VOID, 320, 0xFFB388FF, 0xFFE2D4FF)
    )

    val MISSION_POOL: List<Mission> = listOf(
        Mission(MissionId.CHIP_HUNTER, 25, 30),
        Mission(MissionId.CLEAN_WIRING, 3, 50),
        Mission(MissionId.WALL_ARTIST, 8, 40),
        Mission(MissionId.FULL_MARKS, 2, 60)
    )

    fun skinFor(id: SkinId): Skin = SKIN_CATALOG.firstOrNull { it.id == id } ?: SKIN_CATALOG.first()

    val FALLBACK_STAGES: List<Stage> = listOf(
        buildFallback(
            index = 0,
            seed = 101,
            dropColumn = 1,
            goalBin = 5,
            budget = 4,
            rows = listOf(
                "...r...",
                ".l.....",
                "..r..b.",
                ".....l.",
                "..r....",
                "....L..",
                "..b...r",
                "...l...",
                "....r.."
            ),
            chips = listOf(18, 31)
        ),
        buildFallback(
            index = 1,
            seed = 202,
            dropColumn = 5,
            goalBin = 1,
            budget = 5,
            rows = listOf(
                "....l..",
                "...R...",
                "..l..L.",
                ".b.....",
                "...l...",
                "..r.b..",
                ".l.....",
                "...R...",
                "..l...."
            ),
            chips = listOf(16, 37)
        ),
        buildFallback(
            index = 2,
            seed = 303,
            dropColumn = 3,
            goalBin = 6,
            budget = 5,
            rows = listOf(
                "...r...",
                "..L.r..",
                ".....r.",
                "..b...l",
                "....r..",
                "...l.R.",
                ".....r.",
                "..b....",
                "......r"
            ),
            chips = listOf(23, 45)
        )
    )

    private fun buildFallback(
        index: Int,
        seed: Int,
        dropColumn: Int,
        goalBin: Int,
        budget: Int,
        rows: List<String>,
        chips: List<Int>
    ): Stage {
        val cols = rows.first().length
        val pegs = rows.map { line -> line.map { typeOf(it) } }
        val fixed = rows.map { line -> line.map { fixedOf(it) } }
        return Stage(
            index = index,
            seed = seed,
            cols = cols,
            rows = rows.size,
            pegs = pegs,
            fixed = fixed,
            chipCells = chips.toSet(),
            dropColumn = dropColumn,
            goalBin = goalBin,
            switchBudget = budget
        )
    }

    private fun typeOf(symbol: Char): PegType = when (symbol) {
        'l' -> PegType.SLIDE_LEFT
        'r' -> PegType.SLIDE_RIGHT
        'L' -> PegType.SLIDE_LEFT
        'R' -> PegType.SLIDE_RIGHT
        'b' -> PegType.BLOCK
        'o' -> PegType.BOOST
        else -> PegType.EMPTY
    }

    private fun fixedOf(symbol: Char): Boolean = symbol == 'L' || symbol == 'R' ||
        symbol == 'b' || symbol == 'o'
}
