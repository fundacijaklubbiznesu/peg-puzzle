package com.Tavmano2.Xaknoz.core.navigation

import com.Tavmano2.Xaknoz.domain.model.StageSummary

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val levelIndex: Int, val attempt: Int) : Screen
    data class Result(val summary: StageSummary) : Screen
    data object LevelMap : Screen
    data object Tutorial : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
}
