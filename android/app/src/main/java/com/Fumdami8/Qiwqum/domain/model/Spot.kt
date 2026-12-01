package com.Fumdami8.Qiwqum.domain.model

enum class SpotId {
    REED_SHALLOWS,
    DEEP_CHANNEL,
    ICE_SHELF_DROP
}

data class SpotProfile(
    val id: SpotId,
    val depthMeters: Int,
    val difficulty: Int,
    val speciesWeights: List<Pair<Species, Int>>
)
