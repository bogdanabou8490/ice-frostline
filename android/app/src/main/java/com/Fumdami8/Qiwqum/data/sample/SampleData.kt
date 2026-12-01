package com.Fumdami8.Qiwqum.data.sample

import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.BaitPerk
import com.Fumdami8.Qiwqum.domain.model.BaitProfile
import com.Fumdami8.Qiwqum.domain.model.PressureCondition
import com.Fumdami8.Qiwqum.domain.model.SkyCondition
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.SpeciesProfile
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.SpotProfile
import com.Fumdami8.Qiwqum.domain.model.TempCondition
import com.Fumdami8.Qiwqum.domain.model.Tier

object SampleData {

    val speciesProfiles: List<SpeciesProfile> = listOf(
        SpeciesProfile(Species.RIBBON_PERCH, 0.45f, 1300L),
        SpeciesProfile(Species.FROSTJAW_PIKE, 2.80f, 900L),
        SpeciesProfile(Species.GLACIER_CHAR, 1.20f, 1100L),
        SpeciesProfile(Species.MOONSCALE_BURBOT, 1.60f, 1500L)
    )

    val spots: List<SpotProfile> = listOf(
        SpotProfile(
            id = SpotId.REED_SHALLOWS,
            depthMeters = 3,
            difficulty = 1,
            speciesWeights = listOf(
                Species.RIBBON_PERCH to 60,
                Species.FROSTJAW_PIKE to 5,
                Species.GLACIER_CHAR to 10,
                Species.MOONSCALE_BURBOT to 25
            )
        ),
        SpotProfile(
            id = SpotId.DEEP_CHANNEL,
            depthMeters = 6,
            difficulty = 2,
            speciesWeights = listOf(
                Species.RIBBON_PERCH to 10,
                Species.FROSTJAW_PIKE to 30,
                Species.GLACIER_CHAR to 35,
                Species.MOONSCALE_BURBOT to 25
            )
        ),
        SpotProfile(
            id = SpotId.ICE_SHELF_DROP,
            depthMeters = 8,
            difficulty = 3,
            speciesWeights = listOf(
                Species.RIBBON_PERCH to 10,
                Species.FROSTJAW_PIKE to 40,
                Species.GLACIER_CHAR to 30,
                Species.MOONSCALE_BURBOT to 20
            )
        )
    )

    val baits: List<BaitProfile> = listOf(
        BaitProfile(
            id = BaitId.GLOW_JIG,
            perk = BaitPerk.RARE_WEIGHT,
            temps = listOf(TempCondition.FROSTBITE),
            pressures = emptyList(),
            skies = listOf(SkyCondition.OVERCAST, SkyCondition.SNOWFALL)
        ),
        BaitProfile(
            id = BaitId.MINNOW_SPOON,
            perk = BaitPerk.PIKE_WEIGHT,
            temps = emptyList(),
            pressures = listOf(PressureCondition.FALLING),
            skies = listOf(SkyCondition.OVERCAST)
        ),
        BaitProfile(
            id = BaitId.WAXWORM_RIG,
            perk = BaitPerk.FASTER_BITE,
            temps = listOf(TempCondition.FROSTBITE),
            pressures = listOf(PressureCondition.STEADY),
            skies = emptyList()
        ),
        BaitProfile(
            id = BaitId.DEEP_FLUTTER,
            perk = BaitPerk.COLD_WATER_WEIGHT,
            temps = emptyList(),
            pressures = listOf(PressureCondition.RISING),
            skies = listOf(SkyCondition.CLEAR)
        )
    )

    val journalSlots: List<Pair<Species, Tier>> =
        Species.entries.flatMap { species -> Tier.entries.map { tier -> species to tier } }
}
