package com.Fumdami8.Qiwqum.domain.model

enum class MissReason {
    LINE_SLIPPED,
    JERKED_TOO_EARLY,
    LURE_SPAT,
    LINE_PARTED
}

enum class HookQuality {
    PERFECT,
    CLEAN,
    MISSED
}

data class CastSetup(
    val seed: Long,
    val species: Species,
    val bandCenter: Float,
    val bandHalf: Float,
    val coreHalf: Float,
    val sweepPeriodMs: Long,
    val biteWaitMs: Long,
    val fromRight: Boolean,
    val fallback: Boolean
)

data class CastOutcome(
    val quality: HookQuality,
    val missReason: MissReason? = null,
    val record: CatchRecord? = null,
    val deepRunLanded: Boolean = false
)
