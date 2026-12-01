package com.Fumdami8.Qiwqum.domain.model

enum class TempCondition {
    FROSTBITE,
    CRISP,
    MILD_THAW
}

enum class PressureCondition {
    RISING,
    STEADY,
    FALLING
}

enum class SkyCondition {
    CLEAR,
    OVERCAST,
    SNOWFALL
}

data class Weather(
    val temp: TempCondition,
    val pressure: PressureCondition,
    val sky: SkyCondition
)
