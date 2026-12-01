package com.Fumdami8.Qiwqum.presentation.menu

import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.Rank
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.WeightUnit

data class MenuUiState(
    val rank: Rank = Rank.GREENHORN,
    val spot: SpotId = SpotId.REED_SHALLOWS,
    val bait: BaitId = BaitId.GLOW_JIG,
    val journalCount: Int = 0,
    val journalTotal: Int = 12,
    val catches: Int = 0,
    val bestWeight: String = "",
    val unit: WeightUnit = WeightUnit.KG,
    val perfectPercent: Int = 0,
    val reducedMotion: Boolean = false
)
