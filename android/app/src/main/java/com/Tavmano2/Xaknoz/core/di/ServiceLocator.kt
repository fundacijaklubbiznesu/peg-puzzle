package com.Tavmano2.Xaknoz.core.di

import android.content.Context
import com.Tavmano2.Xaknoz.core.config.GameConfig
import com.Tavmano2.Xaknoz.data.local.PreferencesStore
import com.Tavmano2.Xaknoz.data.repository.ProgressRepositoryImpl
import com.Tavmano2.Xaknoz.data.repository.SettingsRepositoryImpl
import com.Tavmano2.Xaknoz.data.sample.SampleData
import com.Tavmano2.Xaknoz.domain.usecase.CyclePegUseCase
import com.Tavmano2.Xaknoz.domain.usecase.GenerateStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.ScoreStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.SimulateDropUseCase
import com.Tavmano2.Xaknoz.domain.usecase.SolveStageUseCase
import com.Tavmano2.Xaknoz.domain.usecase.UpdateMissionsUseCase

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory != null) return
        val store = PreferencesStore(context.applicationContext)
        val progress = ProgressRepositoryImpl(store)
        val settings = SettingsRepositoryImpl(store)
        val simulate = SimulateDropUseCase()
        val solve = SolveStageUseCase(simulate, GameConfig.SOLVER_STATE_CAP)
        val generate = GenerateStageUseCase(
            simulate = simulate,
            solve = solve,
            fallbacks = SampleData.FALLBACK_STAGES,
            cols = GameConfig.COLS,
            rows = GameConfig.ROWS,
            attempts = GameConfig.GENERATION_ATTEMPTS
        )
        val score = ScoreStageUseCase(GameConfig.STAGE_COUNT, GameConfig.CHIPS_PER_BOLT)
        factory = AppViewModelFactory(
            progressRepository = progress,
            settingsRepository = settings,
            generateStage = generate,
            simulateDrop = simulate,
            scoreStage = score,
            cyclePeg = CyclePegUseCase(),
            missions = UpdateMissionsUseCase(SampleData.MISSION_POOL)
        )
    }

    val viewModelFactory: AppViewModelFactory
        get() = requireNotNull(factory)
}
