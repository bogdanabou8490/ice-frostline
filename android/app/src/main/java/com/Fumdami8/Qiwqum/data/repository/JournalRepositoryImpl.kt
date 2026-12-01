package com.Fumdami8.Qiwqum.data.repository

import com.Fumdami8.Qiwqum.data.local.FrostlinePreferences
import com.Fumdami8.Qiwqum.domain.model.JournalEntry
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.domain.repository.JournalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class JournalRepositoryImpl(
    private val prefs: FrostlinePreferences
) : JournalRepository {

    private val state = MutableStateFlow(decode(prefs.readString(FrostlinePreferences.KEY_JOURNAL, "")))

    override val entries: StateFlow<List<JournalEntry>> = state.asStateFlow()

    override fun save(entries: List<JournalEntry>) {
        state.value = entries
        prefs.writeString(FrostlinePreferences.KEY_JOURNAL, encode(entries))
    }

    override fun clear() {
        state.value = emptyList()
        prefs.writeString(FrostlinePreferences.KEY_JOURNAL, "")
    }

    private fun encode(entries: List<JournalEntry>): String = entries.joinToString(";") {
        it.species.name + "|" + it.tier.name + "|" + it.recordWeightKg + "|" + it.timesLanded
    }

    private fun decode(raw: String): List<JournalEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { chunk ->
            val parts = chunk.split("|")
            if (parts.size != 4) return@mapNotNull null
            val species = Species.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            val tier = Tier.entries.firstOrNull { it.name == parts[1] } ?: return@mapNotNull null
            val weight = parts[2].toFloatOrNull() ?: return@mapNotNull null
            val times = parts[3].toIntOrNull() ?: return@mapNotNull null
            JournalEntry(species, tier, weight, times)
        }
    }
}
