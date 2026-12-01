package com.Fumdami8.Qiwqum.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fumdami8.Qiwqum.data.sample.SampleData
import com.Fumdami8.Qiwqum.domain.model.AppSettings
import com.Fumdami8.Qiwqum.domain.model.JournalEntry
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.domain.repository.JournalRepository
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.usecase.FormatWeightUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class JournalSlot(
    val species: Species,
    val tier: Tier,
    val unlocked: Boolean,
    val weight: String,
    val times: Int
)

data class CollectionUiState(
    val slots: List<JournalSlot> = emptyList(),
    val unlockedCount: Int = 0,
    val total: Int = 0,
    val unit: WeightUnit = WeightUnit.KG
)

class CollectionViewModel(
    journal: JournalRepository,
    settings: SettingsRepository,
    private val formatWeight: FormatWeightUseCase
) : ViewModel() {

    val state: StateFlow<CollectionUiState> = combine(
        journal.entries,
        settings.settings
    ) { entries, appSettings ->
        build(entries, appSettings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = build(journal.entries.value, settings.settings.value)
    )

    private val selection = MutableStateFlow<JournalSlot?>(null)
    val selected: StateFlow<JournalSlot?> = selection

    fun select(slot: JournalSlot) {
        if (slot.unlocked) selection.value = slot
    }

    fun dismiss() {
        selection.value = null
    }

    private fun build(entries: List<JournalEntry>, appSettings: AppSettings): CollectionUiState {
        val slots = SampleData.journalSlots.map { pair ->
            val entry = entries.firstOrNull { it.species == pair.first && it.tier == pair.second }
            JournalSlot(
                species = pair.first,
                tier = pair.second,
                unlocked = entry != null,
                weight = if (entry == null) "" else formatWeight(entry.recordWeightKg, appSettings.unit),
                times = entry?.timesLanded ?: 0
            )
        }
        return CollectionUiState(
            slots = slots,
            unlockedCount = slots.count { it.unlocked },
            total = slots.size,
            unit = appSettings.unit
        )
    }
}
