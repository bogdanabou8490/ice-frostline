package com.Fumdami8.Qiwqum.domain.model

data class TripPlan(
    val spot: SpotId = SpotId.REED_SHALLOWS,
    val bait: BaitId = BaitId.GLOW_JIG,
    val tripIndex: Int = 0
)

data class DailyState(
    val dayIndex: Int = 0,
    val played: Boolean = false,
    val bestWeightKg: Float = 0f
)
