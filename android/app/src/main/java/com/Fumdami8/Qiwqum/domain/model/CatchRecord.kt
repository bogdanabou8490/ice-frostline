package com.Fumdami8.Qiwqum.domain.model

data class CatchRecord(
    val species: Species,
    val tier: Tier,
    val weightKg: Float,
    val perfect: Boolean
)

data class JournalEntry(
    val species: Species,
    val tier: Tier,
    val recordWeightKg: Float,
    val timesLanded: Int
)
