package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.domain.model.CatchRecord
import com.Fumdami8.Qiwqum.domain.model.Tier

class AwardXpUseCase {
    operator fun invoke(catches: List<CatchRecord>, deepRunsLanded: Int): Int {
        var total = 0
        catches.forEach { record ->
            total += when (record.tier) {
                Tier.SMALL -> GameConfig.XP_SMALL
                Tier.KEEPER -> GameConfig.XP_KEEPER
                Tier.TROPHY -> GameConfig.XP_TROPHY
            }
            if (record.perfect) total += GameConfig.XP_PERFECT
        }
        return total + deepRunsLanded * GameConfig.XP_DEEP_RUN
    }
}
