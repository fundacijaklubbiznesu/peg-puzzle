package com.Tavmano2.Xaknoz.domain.model

data class DropStep(val row: Int, val lane: Int)

data class DropResult(
    val steps: List<DropStep>,
    val binIndex: Int,
    val cleared: Boolean,
    val jammed: Boolean,
    val chips: Int,
    val bounces: Int,
    val bounceRows: Set<Int>
)
