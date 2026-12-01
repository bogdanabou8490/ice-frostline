package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.BaitPerk
import com.Fumdami8.Qiwqum.domain.model.BaitProfile
import com.Fumdami8.Qiwqum.domain.model.CatchRecord
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.SpeciesProfile
import com.Fumdami8.Qiwqum.domain.model.Tier
import kotlin.random.Random

class RollCatchUseCase(
    private val speciesProfiles: List<SpeciesProfile>,
    private val baits: List<BaitProfile>
) {
    operator fun invoke(
        random: Random,
        species: Species,
        bait: BaitId,
        matchScore: Int,
        perfect: Boolean,
        hotHand: Boolean,
        holeHeat: Int
    ): CatchRecord {
        val profile = speciesProfiles.first { it.species == species }
        val baitProfile = baits.first { it.id == bait }
        var weight = profile.baseWeightKg * (0.7f + random.nextFloat() * 0.6f)
        if (perfect) weight *= GameConfig.PERFECT_WEIGHT_BONUS
        if (hotHand) weight *= GameConfig.HOT_HAND_WEIGHT_BONUS
        if (matchScore >= 2) weight *= perkBonus(baitProfile.perk, species)
        if (holeHeat < GameConfig.COLD_HOLE_THRESHOLD) weight *= 0.8f
        val tier = when {
            weight >= profile.baseWeightKg * GameConfig.TROPHY_RATIO -> Tier.TROPHY
            weight >= profile.baseWeightKg * GameConfig.KEEPER_RATIO -> Tier.KEEPER
            else -> Tier.SMALL
        }
        return CatchRecord(species, tier, weight, perfect)
    }

    private fun perkBonus(perk: BaitPerk, species: Species): Float = when (perk) {
        BaitPerk.PIKE_WEIGHT -> if (species == Species.FROSTJAW_PIKE) 1.25f else 1f
        BaitPerk.RARE_WEIGHT -> if (species != Species.RIBBON_PERCH) 1.2f else 1f
        BaitPerk.COLD_WATER_WEIGHT ->
            if (species == Species.GLACIER_CHAR || species == Species.MOONSCALE_BURBOT) 1.2f else 1f
        BaitPerk.FASTER_BITE -> 1f
    }
}
