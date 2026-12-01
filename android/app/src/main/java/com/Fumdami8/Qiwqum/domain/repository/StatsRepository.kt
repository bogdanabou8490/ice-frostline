package com.Fumdami8.Qiwqum.domain.repository

import com.Fumdami8.Qiwqum.domain.model.AnglerStats
import kotlinx.coroutines.flow.StateFlow

interface StatsRepository {
    val stats: StateFlow<AnglerStats>

    fun save(stats: AnglerStats)

    fun clear()
}
