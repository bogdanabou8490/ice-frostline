package com.Fumdami8.Qiwqum.presentation.daily

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.AppSettings
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.DailyState
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.Weather
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.domain.repository.DailyRepository
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.usecase.FormatWeightUseCase
import com.Fumdami8.Qiwqum.domain.usecase.RollWeatherUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.random.Random

data class DailyUiState(
    val weather: Weather,
    val spot: SpotId,
    val bait: BaitId,
    val played: Boolean,
    val bestWeight: String,
    val unit: WeightUnit,
    val casts: Int
)

class DailyViewModel(
    dailyStore: DailyRepository,
    settings: SettingsRepository,
    private val rollWeather: RollWeatherUseCase,
    private val formatWeight: FormatWeightUseCase
) : ViewModel() {

    private val seed: Long =
        dailyStore.currentDayIndex().toLong() * GameConfig.SEED_TRIP_PRIME

    val state: StateFlow<DailyUiState> = combine(
        dailyStore.state,
        settings.settings
    ) { daily, appSettings ->
        build(daily, appSettings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = build(dailyStore.state.value, settings.settings.value)
    )

    private fun build(daily: DailyState, appSettings: AppSettings): DailyUiState = DailyUiState(
        weather = rollWeather(Random(seed)),
        spot = SpotId.entries[(seed % 3L).toInt()],
        bait = BaitId.entries[(seed % 4L).toInt()],
        played = daily.played,
        bestWeight = if (daily.bestWeightKg <= 0f) {
            ""
        } else {
            formatWeight(daily.bestWeightKg, appSettings.unit)
        },
        unit = appSettings.unit,
        casts = GameConfig.DAILY_CASTS
    )
}
