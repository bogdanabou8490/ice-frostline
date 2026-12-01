package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.BaitPerk
import com.Fumdami8.Qiwqum.domain.model.BaitProfile
import com.Fumdami8.Qiwqum.domain.model.CastSetup
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.SpeciesProfile
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.SpotProfile
import kotlin.random.Random

class GenerateCastUseCase(
    private val spots: List<SpotProfile>,
    private val baits: List<BaitProfile>,
    private val speciesProfiles: List<SpeciesProfile>
) {
    operator fun invoke(
        seed: Long,
        spot: SpotId,
        bait: BaitId,
        matchScore: Int,
        strikeAssist: Boolean,
        hotHand: Boolean,
        holeHeat: Int
    ): CastSetup {
        val random = Random(seed)
        val spotProfile = spots.first { it.id == spot }
        val baitProfile = baits.first { it.id == bait }
        var half = GameConfig.BAND_BASE + GameConfig.BAND_PER_MATCH * matchScore
        if (strikeAssist) half += GameConfig.BAND_ASSIST
        if (hotHand) half += GameConfig.BAND_HOT_HAND
        half = half.coerceIn(GameConfig.BAND_MIN, GameConfig.BAND_MAX)

        var attempt = 0
        while (attempt < GameConfig.SOLVABILITY_ATTEMPTS) {
            val species = pickSpecies(random, spotProfile.speciesWeights)
            val period = speciesProfiles.first { it.species == species }.sweepPeriodMs
            val center = GameConfig.BAND_EDGE_MARGIN +
                random.nextFloat() * (1f - 2f * GameConfig.BAND_EDGE_MARGIN)
            val lowOk = center - half >= 0f
            val highOk = center + half <= 1f
            val insideBounds = center >= GameConfig.BAND_EDGE_MARGIN &&
                center <= 1f - GameConfig.BAND_EDGE_MARGIN
            if (lowOk && highOk && insideBounds &&
                half >= GameConfig.BAND_MIN && period >= GameConfig.SWEEP_PERIOD_MIN_MS
            ) {
                return CastSetup(
                    seed = seed,
                    species = species,
                    bandCenter = center,
                    bandHalf = half,
                    coreHalf = GameConfig.CORE_HALF,
                    sweepPeriodMs = period,
                    biteWaitMs = biteWait(random, baitProfile, holeHeat),
                    fromRight = random.nextBoolean(),
                    fallback = false
                )
            }
            attempt++
        }
        return CastSetup(
            seed = seed,
            species = pickSpecies(random, spotProfile.speciesWeights),
            bandCenter = 0.5f,
            bandHalf = 0.12f,
            coreHalf = GameConfig.CORE_HALF,
            sweepPeriodMs = 1200L,
            biteWaitMs = biteWait(random, baitProfile, holeHeat),
            fromRight = random.nextBoolean(),
            fallback = true
        )
    }

    private fun biteWait(random: Random, bait: BaitProfile, holeHeat: Int): Long {
        val span = GameConfig.BITE_WAIT_MAX_MS - GameConfig.BITE_WAIT_MIN_MS
        var wait = GameConfig.BITE_WAIT_MIN_MS + (random.nextFloat() * span).toLong()
        if (bait.perk == BaitPerk.FASTER_BITE) wait = (wait * 0.75f).toLong()
        if (holeHeat < GameConfig.COLD_HOLE_THRESHOLD) {
            wait = (wait * GameConfig.COLD_HOLE_FACTOR).toLong()
        }
        return wait
    }

    private fun pickSpecies(random: Random, weights: List<Pair<Species, Int>>): Species {
        val total = weights.sumOf { it.second }
        var roll = random.nextInt(if (total <= 0) 1 else total)
        weights.forEach { entry ->
            roll -= entry.second
            if (roll < 0) return entry.first
        }
        return weights.first().first
    }
}
