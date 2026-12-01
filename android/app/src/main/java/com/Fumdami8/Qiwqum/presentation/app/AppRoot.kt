package com.Fumdami8.Qiwqum.presentation.app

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
import com.Fumdami8.Qiwqum.core.di.ServiceLocator
import com.Fumdami8.Qiwqum.core.navigation.Screen
import com.Fumdami8.Qiwqum.core.theme.IceCanvas
import com.Fumdami8.Qiwqum.presentation.collection.CollectionScreen
import com.Fumdami8.Qiwqum.presentation.daily.DailyScreen
import com.Fumdami8.Qiwqum.presentation.game.GameScreen
import com.Fumdami8.Qiwqum.presentation.gameover.GameOverScreen
import com.Fumdami8.Qiwqum.presentation.menu.MenuScreen
import com.Fumdami8.Qiwqum.presentation.progress.ProgressScreen
import com.Fumdami8.Qiwqum.presentation.settings.SettingsScreen
import com.Fumdami8.Qiwqum.presentation.splash.SplashScreen
import com.Fumdami8.Qiwqum.presentation.tripplan.TripPlanScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) { appViewModel.back() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IceCanvas)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (fadeIn(tween(320)) + slideInVertically(tween(320)) { height -> height / 8 })
                        .togetherWith(fadeOut(tween(220)))
                } else {
                    fadeIn(tween(420)).togetherWith(fadeOut(tween(280)))
                }
            },
            label = "screenHost"
        ) { target ->
            when (target) {
                Screen.Splash -> SplashScreen(onFinished = { appViewModel.showMenu() })

                Screen.Menu -> MenuScreen(
                    onPlay = { appViewModel.startSession(daily = false) },
                    onTripPlan = { appViewModel.navigate(Screen.TripPlan) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onProgress = { appViewModel.navigate(Screen.Progress) },
                    onDaily = { appViewModel.navigate(Screen.Daily) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    daily = target.daily,
                    sessionId = target.sessionId,
                    onGameOver = { appViewModel.finishSession(target.sessionId) },
                    onMenu = { appViewModel.showMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    sessionId = target.sessionId,
                    onPlayAgain = { appViewModel.startSession(daily = false) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onMenu = { appViewModel.showMenu() }
                )

                Screen.TripPlan -> TripPlanScreen(onBack = { appViewModel.back() })

                Screen.Collection -> CollectionScreen(onBack = { appViewModel.back() })

                Screen.Progress -> ProgressScreen(onBack = { appViewModel.back() })

                Screen.Daily -> DailyScreen(
                    onBack = { appViewModel.back() },
                    onDropIn = { appViewModel.startSession(daily = true) }
                )

                Screen.Settings -> SettingsScreen(onBack = { appViewModel.back() })
            }
        }
    }
}
