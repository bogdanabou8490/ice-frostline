package com.Fumdami8.Qiwqum.domain.model

data class SpotStat(
    val spot: SpotId,
    val catches: Int,
    val bestWeightKg: Float
)

data class BaitStat(
    val bait: BaitId,
    val hooks: Int,
    val attempts: Int
) {
    val hookRate: Float
        get() = if (attempts == 0) 0f else hooks.toFloat() / attempts.toFloat()
}

data class AnglerStats(
    val trips: Int = 0,
    val casts: Int = 0,
    val catches: Int = 0,
    val perfectHooks: Int = 0,
    val bestWeightKg: Float = 0f,
    val xp: Int = 0,
    val spotStats: List<SpotStat> = emptyList(),
    val baitStats: List<BaitStat> = emptyList()
) {
    val rank: Rank
        get() = Rank.forXp(xp)

    val hookRate: Float
        get() = if (casts == 0) 0f else catches.toFloat() / casts.toFloat()
}
