package com.Tavmano2.Xaknoz.domain.model

enum class PegType {
    EMPTY,
    SLIDE_LEFT,
    SLIDE_RIGHT,
    FLIP,
    BOOST,
    BLOCK
}

object PegCycle {
    val ORDER = listOf(PegType.EMPTY, PegType.SLIDE_LEFT, PegType.SLIDE_RIGHT, PegType.FLIP)

    fun next(type: PegType): PegType {
        val index = ORDER.indexOf(type)
        return if (index < 0) PegType.SLIDE_LEFT else ORDER[(index + 1) % ORDER.size]
    }

    fun stepBy(type: PegType, steps: Int): PegType {
        val index = ORDER.indexOf(type)
        return if (index < 0) type else ORDER[(index + steps) % ORDER.size]
    }

    fun cost(from: PegType, to: PegType): Int {
        val a = ORDER.indexOf(from)
        val b = ORDER.indexOf(to)
        if (a < 0 || b < 0) return Int.MAX_VALUE
        return (b - a + ORDER.size) % ORDER.size
    }
}
