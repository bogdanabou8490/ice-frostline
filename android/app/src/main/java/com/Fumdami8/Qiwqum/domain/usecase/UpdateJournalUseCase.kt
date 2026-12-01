package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.domain.model.CatchRecord
import com.Fumdami8.Qiwqum.domain.model.JournalEntry

class UpdateJournalUseCase {
    operator fun invoke(
        entries: List<JournalEntry>,
        record: CatchRecord
    ): Pair<List<JournalEntry>, JournalEntry?> {
        val existing = entries.firstOrNull {
            it.species == record.species && it.tier == record.tier
        }
        if (existing == null) {
            val fresh = JournalEntry(record.species, record.tier, record.weightKg, 1)
            return Pair(entries + fresh, fresh)
        }
        val updated = existing.copy(
            recordWeightKg = maxOf(existing.recordWeightKg, record.weightKg),
            timesLanded = existing.timesLanded + 1
        )
        return Pair(entries.map { if (it === existing) updated else it }, null)
    }
}
