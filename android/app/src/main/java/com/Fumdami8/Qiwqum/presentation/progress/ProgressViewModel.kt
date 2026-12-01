package com.Fumdami8.Qiwqum.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fumdami8.Qiwqum.domain.model.AnglerStats
import com.Fumdami8.Qiwqum.domain.model.AppSettings
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.Rank
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.repository.StatsRepository
import com.Fumdami8.Qiwqum.domain.usecase.FormatWeightUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.roundToInt

data class SpotRowState(
    val spot: SpotId,
    val catches: Int,
    val bestWeight: String,
    val fraction: Float
)

data class BaitRowState(
    val bait: BaitId,
    val percent: Int,
    val fraction: Float
)

data class ProgressUiState(
    val empty: Boolean = true,
    val rank: Rank = Rank.GREENHORN,
    val nextRank: Rank? = Rank.ICE_HAND,
    val rankProgress: Float = 0f,
    val xpNow: Int = 0,
    val xpTarget: Int = Rank.ICE_HAND.threshold,
    val trips: Int = 0,
    val casts: Int = 0,
    val catches: Int = 0,
    val perfectHooks: Int = 0,
    val bestWeight: String = "",
    val hookRate: Int = 0,
    val unit: WeightUnit = WeightUnit.KG,
    val spotRows: List<SpotRowState> = emptyList(),
    val baitRows: List<BaitRowState> = emptyList()
)

class ProgressViewModel(
    stats: StatsRepository,
    settings: SettingsRepository,
    private val formatWeight: FormatWeightUseCase
) : ViewModel() {

    val state: StateFlow<ProgressUiState> = combine(
        stats.stats,
        settings.settings
    ) { anglerStats, appSettings ->
        build(anglerStats, appSettings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = build(stats.stats.value, settings.settings.value)
    )

    private fun build(stats: AnglerStats, appSettings: AppSettings): ProgressUiState {
        val rank = stats.rank
        val next = Rank.next(rank)
        val floor = rank.threshold
        val target = next?.threshold ?: rank.threshold
        val progress = if (next == null || target <= floor) {
            1f
        } else {
            ((stats.xp - floor).toFloat() / (target - floor).toFloat()).coerceIn(0f, 1f)
        }
        val bestSpot = stats.spotStats.maxOfOrNull { it.bestWeightKg } ?: 0f
        val spotRows = stats.spotStats.map {
            SpotRowState(
                spot = it.spot,
                catches = it.catches,
                bestWeight = formatWeight(it.bestWeightKg, appSettings.unit),
                fraction = if (bestSpot <= 0f) 0f else (it.bestWeightKg / bestSpot).coerceIn(0f, 1f)
            )
        }
        val baitRows = stats.baitStats.map {
            BaitRowState(
                bait = it.bait,
                percent = (it.hookRate * 100f).roundToInt(),
                fraction = it.hookRate.coerceIn(0f, 1f)
            )
        }
        return ProgressUiState(
            empty = stats.trips == 0,
            rank = rank,
            nextRank = next,
            rankProgress = progress,
            xpNow = stats.xp,
            xpTarget = target,
            trips = stats.trips,
            casts = stats.casts,
            catches = stats.catches,
            perfectHooks = stats.perfectHooks,
            bestWeight = if (stats.bestWeightKg <= 0f) {
                ""
            } else {
                formatWeight(stats.bestWeightKg, appSettings.unit)
            },
            hookRate = (stats.hookRate * 100f).roundToInt(),
            unit = appSettings.unit,
            spotRows = spotRows,
            baitRows = baitRows
        )
    }
}
