package com.Fumdami8.Qiwqum.data.repository

import com.Fumdami8.Qiwqum.data.local.FrostlinePreferences
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.TripPlan
import com.Fumdami8.Qiwqum.domain.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TripRepositoryImpl(
    private val prefs: FrostlinePreferences
) : TripRepository {

    private val state = MutableStateFlow(
        TripPlan(
            spot = SpotId.entries.firstOrNull {
                it.name == prefs.readString(FrostlinePreferences.KEY_SPOT, SpotId.REED_SHALLOWS.name)
            } ?: SpotId.REED_SHALLOWS,
            bait = BaitId.entries.firstOrNull {
                it.name == prefs.readString(FrostlinePreferences.KEY_BAIT, BaitId.GLOW_JIG.name)
            } ?: BaitId.GLOW_JIG,
            tripIndex = prefs.readInt(FrostlinePreferences.KEY_TRIP_INDEX, 0)
        )
    )

    override val plan: StateFlow<TripPlan> = state.asStateFlow()

    override fun save(plan: TripPlan) {
        state.value = plan
        prefs.writeString(FrostlinePreferences.KEY_SPOT, plan.spot.name)
        prefs.writeString(FrostlinePreferences.KEY_BAIT, plan.bait.name)
        prefs.writeInt(FrostlinePreferences.KEY_TRIP_INDEX, plan.tripIndex)
    }

    override fun advanceTrip() {
        save(state.value.copy(tripIndex = state.value.tripIndex + 1))
    }
}
