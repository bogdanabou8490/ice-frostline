package com.Fumdami8.Qiwqum.domain.repository

import com.Fumdami8.Qiwqum.domain.model.JournalEntry
import kotlinx.coroutines.flow.StateFlow

interface JournalRepository {
    val entries: StateFlow<List<JournalEntry>>

    fun save(entries: List<JournalEntry>)

    fun clear()
}
