package com.Fumdami8.Qiwqum.domain.repository

import com.Fumdami8.Qiwqum.domain.model.DailyState
import kotlinx.coroutines.flow.StateFlow

interface DailyRepository {
    val state: StateFlow<DailyState>

    fun currentDayIndex(): Int

    fun record(weightKg: Float)
}
