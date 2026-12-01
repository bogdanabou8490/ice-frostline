package com.Fumdami8.Qiwqum.domain.model

enum class BaitId {
    GLOW_JIG,
    MINNOW_SPOON,
    WAXWORM_RIG,
    DEEP_FLUTTER
}

enum class BaitPerk {
    RARE_WEIGHT,
    PIKE_WEIGHT,
    FASTER_BITE,
    COLD_WATER_WEIGHT
}

data class BaitProfile(
    val id: BaitId,
    val perk: BaitPerk,
    val temps: List<TempCondition>,
    val pressures: List<PressureCondition>,
    val skies: List<SkyCondition>
)
