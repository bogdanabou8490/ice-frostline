package com.Fumdami8.Qiwqum.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.domain.repository.JournalRepository
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.repository.StatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val strikeAssist: Boolean = false,
    val reducedMotion: Boolean = false,
    val unit: WeightUnit = WeightUnit.KG,
    val confirmVisible: Boolean = false,
    val resetDone: Boolean = false
)

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val journal: JournalRepository,
    private val stats: StatsRepository
) : ViewModel() {

    private val localFlags = MutableStateFlow(Pair(false, false))

    val state: StateFlow<SettingsUiState> = combine(
        settings.settings,
        localFlags
    ) { appSettings, flags ->
        SettingsUiState(
            strikeAssist = appSettings.strikeAssist,
            reducedMotion = appSettings.reducedMotion,
            unit = appSettings.unit,
            confirmVisible = flags.first,
            resetDone = flags.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SettingsUiState(
            strikeAssist = settings.settings.value.strikeAssist,
            reducedMotion = settings.settings.value.reducedMotion,
            unit = settings.settings.value.unit
        )
    )

    fun toggleStrikeAssist() {
        val current = settings.settings.value
        settings.save(current.copy(strikeAssist = !current.strikeAssist))
    }

    fun toggleReducedMotion() {
        val current = settings.settings.value
        settings.save(current.copy(reducedMotion = !current.reducedMotion))
    }

    fun setUnit(unit: WeightUnit) {
        val current = settings.settings.value
        if (current.unit == unit) return
        settings.save(current.copy(unit = unit))
    }

    fun askReset() {
        localFlags.value = Pair(true, localFlags.value.second)
    }

    fun cancelReset() {
        localFlags.value = Pair(false, localFlags.value.second)
    }

    fun confirmReset() {
        journal.clear()
        stats.clear()
        localFlags.value = Pair(false, true)
    }
}
