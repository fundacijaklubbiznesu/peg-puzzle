package com.Tavmano2.Xaknoz.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import com.Tavmano2.Xaknoz.domain.repository.SettingsRepository
import com.Tavmano2.Xaknoz.domain.usecase.CyclePegUseCase
import com.Tavmano2.Xaknoz.domain.usecase.GenerateStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.ScoreStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.SimulateDropUseCase
import com.Tavmano2.Xaknoz.domain.usecase.UpdateMissionsUseCase
import com.Tavmano2.Xaknoz.presentation.app.AppViewModel
import com.Tavmano2.Xaknoz.presentation.collection.CollectionViewModel
import com.Tavmano2.Xaknoz.presentation.game.GameViewModel
import com.Tavmano2.Xaknoz.presentation.levelmap.LevelMapViewModel
import com.Tavmano2.Xaknoz.presentation.menu.MenuViewModel
import com.Tavmano2.Xaknoz.presentation.missions.MissionsViewModel
import com.Tavmano2.Xaknoz.presentation.result.ResultViewModel
import com.Tavmano2.Xaknoz.presentation.settings.SettingsViewModel
import com.Tavmano2.Xaknoz.presentation.splash.SplashViewModel
import com.Tavmano2.Xaknoz.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateStage: GenerateStageUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val scoreStage: ScoreStageUseCase,
    private val cyclePeg: CyclePegUseCase,
    private val missions: UpdateMissionsUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(TutorialViewModel::class.java) -> TutorialViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progressRepository)
            modelClass.isAssignableFrom(LevelMapViewModel::class.java) ->
                LevelMapViewModel(progressRepository)
            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(progressRepository)
            modelClass.isAssignableFrom(MissionsViewModel::class.java) ->
                MissionsViewModel(progressRepository, missions)
            modelClass.isAssignableFrom(ResultViewModel::class.java) ->
                ResultViewModel(progressRepository)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(progressRepository, settingsRepository)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progressRepository,
                settingsRepository,
                generateStage,
                simulateDrop,
                scoreStage,
                cyclePeg
            )
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
