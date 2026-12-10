package com.Tavmano2.Xaknoz.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.navigation.Screen
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.presentation.collection.CollectionPanel
import com.Tavmano2.Xaknoz.presentation.game.GameScreen
import com.Tavmano2.Xaknoz.presentation.levelmap.LevelMapPanel
import com.Tavmano2.Xaknoz.presentation.menu.MenuScreen
import com.Tavmano2.Xaknoz.presentation.missions.MissionsPanel
import com.Tavmano2.Xaknoz.presentation.result.ResultScreen
import com.Tavmano2.Xaknoz.presentation.settings.SettingsPanel
import com.Tavmano2.Xaknoz.presentation.splash.SplashScreen
import com.Tavmano2.Xaknoz.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen != Screen.Menu && screen != Screen.Splash) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInVertically { height -> height / 12 }) togetherWith
                    fadeOut(tween(200))
            },
            label = "screenTransition"
        ) { current ->
            when (current) {
                Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                Screen.Menu -> MenuScreen(
                    onPlay = { index -> appViewModel.openGame(index, false) },
                    onLevels = { appViewModel.navigate(Screen.LevelMap) },
                    onTutorial = { appViewModel.navigate(Screen.Tutorial) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onMissions = { appViewModel.navigate(Screen.Missions) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    levelIndex = current.levelIndex,
                    attempt = current.attempt,
                    onRoundEnd = { summary -> appViewModel.showResult(summary) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Result -> ResultScreen(
                    summary = current.summary,
                    onNextStage = {
                        appViewModel.openGame(current.summary.levelIndex + 1, true)
                    },
                    onDropAgain = {
                        appViewModel.openGame(current.summary.levelIndex, true)
                    },
                    onLevels = { appViewModel.navigate(Screen.LevelMap) },
                    onMenu = { appViewModel.openMenu() }
                )

                Screen.LevelMap -> LevelMapPanel(
                    onStage = { index -> appViewModel.openGame(index, false) },
                    onMenu = { appViewModel.openMenu() }
                )

                Screen.Tutorial -> TutorialPanel(
                    onDone = { appViewModel.openMenu() },
                    onMenu = { appViewModel.openMenu() }
                )

                Screen.Collection -> CollectionPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                Screen.Missions -> MissionsPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
