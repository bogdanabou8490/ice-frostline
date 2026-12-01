package com.Fumdami8.Qiwqum.domain.model

enum class SessionOutcome {
    TRIP_LOGGED,
    LINE_RUN_COLD,
    DAYLIGHT_GONE
}

data class SessionResult(
    val sessionId: Long,
    val daily: Boolean,
    val outcome: SessionOutcome,
    val spot: SpotId,
    val bait: BaitId,
    val catches: List<CatchRecord>,
    val perfectHooks: Int,
    val misses: Int,
    val castsResolved: Int,
    val xpAwarded: Int,
    val xpBefore: Int,
    val newEntries: List<JournalEntry>
) {
    val totalWeightKg: Float
        get() = catches.fold(0f) { acc, item -> acc + item.weightKg }

    val best: CatchRecord?
        get() = catches.maxByOrNull { it.weightKg }
}
