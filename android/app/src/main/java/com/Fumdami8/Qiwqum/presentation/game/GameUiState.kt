package com.Fumdami8.Qiwqum.presentation.game

import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.MissReason
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.domain.model.WeightUnit

enum class GamePhase {
    IDLE,
    DESCENDING,
    WAITING,
    STRIKE,
    DEEP_RUN,
    RESOLVE
}

data class ResultCard(
    val landed: Boolean,
    val species: Species? = null,
    val tier: Tier? = null,
    val weight: String = "",
    val perfect: Boolean = false,
    val missReason: MissReason? = null
)

data class GameUiState(
    val daily: Boolean = false,
    val phase: GamePhase = GamePhase.IDLE,
    val paused: Boolean = false,
    val castsResolved: Int = 0,
    val totalCasts: Int = GameConfig.CASTS_PER_SESSION,
    val misses: Int = 0,
    val maxMisses: Int = GameConfig.MAX_MISSES,
    val sessionWeight: String = "",
    val unit: WeightUnit = WeightUnit.KG,
    val holeHeat: Int = GameConfig.HEAT_START,
    val streak: Int = 0,
    val spot: SpotId = SpotId.REED_SHALLOWS,
    val bait: BaitId = BaitId.GLOW_JIG,
    val depthMeters: Int = 3,
    val lureProgress: Float = 0f,
    val marker: Float = 0f,
    val bandCenter: Float = 0.5f,
    val bandHalf: Float = GameConfig.BAND_BASE,
    val coreHalf: Float = GameConfig.CORE_HALF,
    val activeSpecies: Species? = null,
    val fishFromRight: Boolean = false,
    val fishRevealed: Boolean = false,
    val rodTwitch: Boolean = false,
    val deepRunStep: Int = 0,
    val resultCard: ResultCard? = null
) {
    val barActive: Boolean
        get() = phase == GamePhase.STRIKE || phase == GamePhase.DEEP_RUN

    val actionEnabled: Boolean
        get() = !paused && (phase == GamePhase.IDLE || phase == GamePhase.WAITING || barActive)

    val moveHoleEnabled: Boolean
        get() = !paused && !daily && phase == GamePhase.IDLE && castsResolved < totalCasts - 1
}
