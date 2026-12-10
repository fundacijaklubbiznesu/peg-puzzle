package com.Tavmano2.Xaknoz.domain.model

data class StageSummary(
    val levelIndex: Int,
    val cleared: Boolean,
    val jammed: Boolean,
    val bolts: Int,
    val chips: Int,
    val switchesLeft: Int,
    val bounces: Int,
    val binIndex: Int,
    val goalBin: Int,
    val cols: Int,
    val rows: Int,
    val lanes: List<Int>,
    val hasNextStage: Boolean
)
