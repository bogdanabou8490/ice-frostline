package com.Fumdami8.Qiwqum.presentation.app

import androidx.lifecycle.ViewModel
import com.Fumdami8.Qiwqum.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = mutableListOf<Screen>()

    private val current = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = current.asStateFlow()

    private val backAvailable = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = backAvailable.asStateFlow()

    private var sessionCounter = 0L

    fun navigate(target: Screen) {
        backStack.add(current.value)
        current.value = target
        backAvailable.value = backStack.isNotEmpty()
    }

    fun showMenu() {
        backStack.clear()
        current.value = Screen.Menu
        backAvailable.value = false
    }

    fun startSession(daily: Boolean) {
        sessionCounter += 1L
        navigate(Screen.Game(daily, sessionCounter))
    }

    fun finishSession(sessionId: Long) {
        backStack.clear()
        backStack.add(Screen.Menu)
        current.value = Screen.GameOver(sessionId)
        backAvailable.value = true
    }

    fun back() {
        val previous = backStack.removeLastOrNull() ?: return
        current.value = previous
        backAvailable.value = backStack.isNotEmpty()
    }
}
