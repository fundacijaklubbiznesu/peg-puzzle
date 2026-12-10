package com.Tavmano2.Xaknoz.domain.model

data class Stage(
    val index: Int,
    val seed: Int,
    val cols: Int,
    val rows: Int,
    val pegs: List<List<PegType>>,
    val fixed: List<List<Boolean>>,
    val chipCells: Set<Int>,
    val dropColumn: Int,
    val goalBin: Int,
    val switchBudget: Int
) {
    fun cellKey(row: Int, col: Int): Int = row * cols + col

    fun isEditable(row: Int, col: Int): Boolean = !fixed[row][col]
}
