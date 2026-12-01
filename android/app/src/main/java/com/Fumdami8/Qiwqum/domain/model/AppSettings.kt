package com.Fumdami8.Qiwqum.domain.model

enum class WeightUnit {
    KG,
    LB
}

data class AppSettings(
    val strikeAssist: Boolean = false,
    val reducedMotion: Boolean = false,
    val unit: WeightUnit = WeightUnit.KG
)
