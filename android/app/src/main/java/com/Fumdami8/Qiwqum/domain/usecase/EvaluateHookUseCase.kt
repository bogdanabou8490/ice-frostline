package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.domain.model.HookQuality
import kotlin.math.abs

class EvaluateHookUseCase {
    operator fun invoke(
        marker: Float,
        bandCenter: Float,
        bandHalf: Float,
        coreHalf: Float
    ): HookQuality {
        val distance = abs(marker - bandCenter)
        return when {
            distance <= coreHalf -> HookQuality.PERFECT
            distance <= bandHalf -> HookQuality.CLEAN
            else -> HookQuality.MISSED
        }
    }
}
