package com.Fumdami8.Qiwqum.domain.model

enum class Species {
    RIBBON_PERCH,
    FROSTJAW_PIKE,
    GLACIER_CHAR,
    MOONSCALE_BURBOT
}

data class SpeciesProfile(
    val species: Species,
    val baseWeightKg: Float,
    val sweepPeriodMs: Long
)
