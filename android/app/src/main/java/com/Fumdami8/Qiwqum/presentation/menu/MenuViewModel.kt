package com.Fumdami8.Qiwqum.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fumdami8.Qiwqum.data.sample.SampleData
import com.Fumdami8.Qiwqum.domain.model.AnglerStats
import com.Fumdami8.Qiwqum.domain.model.AppSettings
import com.Fumdami8.Qiwqum.domain.model.JournalEntry
import com.Fumdami8.Qiwqum.domain.model.TripPlan
import com.Fumdami8.Qiwqum.domain.repository.JournalRepository
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.repository.StatsRepository
import com.Fumdami8.Qiwqum.domain.repository.TripRepository
import com.Fumdami8.Qiwqum.domain.usecase.FormatWeightUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.roundToInt

class MenuViewModel(
    trips: TripRepository,
    stats: StatsRepository,
    journal: JournalRepository,
    settings: SettingsRepository,
    private val formatWeight: FormatWeightUseCase
) : ViewModel() {

    val state: StateFlow<MenuUiState> = combine(
        trips.plan,
        stats.stats,
        journal.entries,
        settings.settings
    ) { plan, anglerStats, entries, appSettings ->
        build(plan, anglerStats, entries, appSettings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = build(
            trips.plan.value,
            stats.stats.value,
            journal.entries.value,
            settings.settings.value
        )
    )

    private fun build(
        plan: TripPlan,
        anglerStats: AnglerStats,
        entries: List<JournalEntry>,
        appSettings: AppSettings
    ): MenuUiState {
        val perfect = if (anglerStats.casts == 0) {
            0
        } else {
            (anglerStats.perfectHooks.toFloat() / anglerStats.casts.toFloat() * 100f).roundToInt()
        }
        return MenuUiState(
            rank = anglerStats.rank,
            spot = plan.spot,
            bait = plan.bait,
            journalCount = entries.size,
            journalTotal = SampleData.journalSlots.size,
            catches = anglerStats.catches,
            bestWeight = if (anglerStats.bestWeightKg <= 0f) {
                ""
            } else {
                formatWeight(anglerStats.bestWeightKg, appSettings.unit)
            },
            unit = appSettings.unit,
            perfectPercent = perfect,
            reducedMotion = appSettings.reducedMotion
        )
    }
}
