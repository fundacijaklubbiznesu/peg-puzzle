package com.Tavmano2.Xaknoz.presentation.app

import androidx.lifecycle.ViewModel
import com.Tavmano2.Xaknoz.core.navigation.Screen
import com.Tavmano2.Xaknoz.domain.model.StageSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()
    private var attempts = 0

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current == target) return
        if (current != Screen.Splash) backStack.addLast(current)
        _screen.value = target
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openGame(levelIndex: Int, replaceCurrent: Boolean) {
        attempts += 1
        val target = Screen.Game(levelIndex, attempts)
        if (replaceCurrent) {
            _screen.value = target
        } else {
            navigate(target)
        }
    }

    fun showResult(summary: StageSummary) {
        _screen.value = Screen.Result(summary)
    }

    fun back() {
        val previous = backStack.removeLastOrNull()
        _screen.value = previous ?: Screen.Menu
    }
}
