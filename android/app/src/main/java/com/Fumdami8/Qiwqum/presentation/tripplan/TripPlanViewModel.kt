package com.Fumdami8.Qiwqum.presentation.tripplan

import androidx.lifecycle.ViewModel
import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.Weather
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.repository.TripRepository
import com.Fumdami8.Qiwqum.domain.usecase.ResolveBaitMatchUseCase
import com.Fumdami8.Qiwqum.domain.usecase.RollWeatherUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class TripPlanUiState(
    val weather: Weather,
    val spot: SpotId,
    val bait: BaitId,
    val matchScore: Int,
    val unsaved: Boolean,
    val reducedMotion: Boolean
)

class TripPlanViewModel(
    private val trips: TripRepository,
    settings: SettingsRepository,
    private val resolveBaitMatch: ResolveBaitMatchUseCase,
    rollWeather: RollWeatherUseCase
) : ViewModel() {

    private val weather: Weather = rollWeather(
        Random((trips.plan.value.tripIndex + 1).toLong() * GameConfig.SEED_TRIP_PRIME)
    )

    private val uiState = MutableStateFlow(
        TripPlanUiState(
            weather = weather,
            spot = trips.plan.value.spot,
            bait = trips.plan.value.bait,
            matchScore = resolveBaitMatch(trips.plan.value.bait, weather),
            unsaved = false,
            reducedMotion = settings.settings.value.reducedMotion
        )
    )
    val state: StateFlow<TripPlanUiState> = uiState.asStateFlow()

    fun selectSpot(spot: SpotId) {
        uiState.value = uiState.value.copy(spot = spot, unsaved = true)
    }

    fun selectBait(bait: BaitId) {
        uiState.value = uiState.value.copy(
            bait = bait,
            matchScore = resolveBaitMatch(bait, weather),
            unsaved = true
        )
    }

    fun saveTrip() {
        val current = uiState.value
        trips.save(trips.plan.value.copy(spot = current.spot, bait = current.bait))
        uiState.value = current.copy(unsaved = false)
    }
}
