package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import kotlin.math.roundToInt

class FormatWeightUseCase {
    operator fun invoke(weightKg: Float, unit: WeightUnit): String {
        val value = if (unit == WeightUnit.LB) weightKg * GameConfig.LB_PER_KG else weightKg
        val tenths = (value * 10f).roundToInt()
        return (tenths / 10).toString() + "." + (tenths % 10).toString()
    }
}
