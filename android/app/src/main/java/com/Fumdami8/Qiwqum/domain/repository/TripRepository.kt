package com.Fumdami8.Qiwqum.domain.repository

import com.Fumdami8.Qiwqum.domain.model.TripPlan
import kotlinx.coroutines.flow.StateFlow

interface TripRepository {
    val plan: StateFlow<TripPlan>

    fun save(plan: TripPlan)

    fun advanceTrip()
}
