package com.Fumdami8.Qiwqum.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Fumdami8.Qiwqum.presentation.app.AppViewModel
import com.Fumdami8.Qiwqum.presentation.collection.CollectionViewModel
import com.Fumdami8.Qiwqum.presentation.daily.DailyViewModel
import com.Fumdami8.Qiwqum.presentation.game.GameViewModel
import com.Fumdami8.Qiwqum.presentation.gameover.GameOverViewModel
import com.Fumdami8.Qiwqum.presentation.menu.MenuViewModel
import com.Fumdami8.Qiwqum.presentation.progress.ProgressViewModel
import com.Fumdami8.Qiwqum.presentation.settings.SettingsViewModel
import com.Fumdami8.Qiwqum.presentation.splash.SplashViewModel
import com.Fumdami8.Qiwqum.presentation.tripplan.TripPlanViewModel

class AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val locator = ServiceLocator
        return when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel() as T

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel() as T

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(
                    locator.trips,
                    locator.stats,
                    locator.journal,
                    locator.settings,
                    locator.formatWeight
                ) as T

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    locator.trips,
                    locator.stats,
                    locator.journal,
                    locator.settings,
                    locator.daily,
                    locator.handoff,
                    locator.rollWeather,
                    locator.resolveBaitMatch,
                    locator.generateCast,
                    locator.evaluateHook,
                    locator.rollCatch,
                    locator.awardXp,
                    locator.updateJournal,
                    locator.formatWeight
                ) as T

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(
                    locator.handoff,
                    locator.stats,
                    locator.settings,
                    locator.formatWeight
                ) as T

            modelClass.isAssignableFrom(TripPlanViewModel::class.java) ->
                TripPlanViewModel(
                    locator.trips,
                    locator.settings,
                    locator.resolveBaitMatch,
                    locator.rollWeather
                ) as T

            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(
                    locator.journal,
                    locator.settings,
                    locator.formatWeight
                ) as T

            modelClass.isAssignableFrom(ProgressViewModel::class.java) ->
                ProgressViewModel(
                    locator.stats,
                    locator.settings,
                    locator.formatWeight
                ) as T

            modelClass.isAssignableFrom(DailyViewModel::class.java) ->
                DailyViewModel(
                    locator.daily,
                    locator.settings,
                    locator.rollWeather,
                    locator.formatWeight
                ) as T

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(
                    locator.settings,
                    locator.journal,
                    locator.stats
                ) as T

            else -> throw IllegalArgumentException(modelClass.name)
        }
    }
}
