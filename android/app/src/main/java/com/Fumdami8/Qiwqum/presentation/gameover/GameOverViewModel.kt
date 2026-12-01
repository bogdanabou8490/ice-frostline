package com.Fumdami8.Qiwqum.presentation.gameover

import androidx.lifecycle.ViewModel
import com.Fumdami8.Qiwqum.core.di.SessionHandoff
import com.Fumdami8.Qiwqum.domain.model.JournalEntry
import com.Fumdami8.Qiwqum.domain.model.Rank
import com.Fumdami8.Qiwqum.domain.model.SessionOutcome
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.repository.StatsRepository
import com.Fumdami8.Qiwqum.domain.usecase.FormatWeightUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GameOverUiState(
    val outcome: SessionOutcome = SessionOutcome.TRIP_LOGGED,
    val bestSpecies: Species? = null,
    val bestTier: Tier? = null,
    val bestWeight: String = "",
    val catches: Int = 0,
    val totalWeight: String = "",
    val perfectHooks: Int = 0,
    val xpAwarded: Int = 0,
    val unit: WeightUnit = WeightUnit.KG,
    val newEntries: List<JournalEntry> = emptyList(),
    val rank: Rank = Rank.GREENHORN,
    val nextRank: Rank? = Rank.ICE_HAND,
    val rankProgress: Float = 0f,
    val xpNow: Int = 0,
    val xpTarget: Int = Rank.ICE_HAND.threshold
)

class GameOverViewModel(
    private val handoff: SessionHandoff,
    private val stats: StatsRepository,
    private val settings: SettingsRepository,
    private val formatWeight: FormatWeightUseCase
) : ViewModel() {

    private val uiState = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = uiState.asStateFlow()

    fun load(sessionId: Long) {
        val result = handoff.read(sessionId)
        val unit = settings.settings.value.unit
        val totalXp = stats.stats.value.xp
        val rank = Rank.forXp(totalXp)
        val next = Rank.next(rank)
        val floor = rank.threshold
        val target = next?.threshold ?: rank.threshold
        val progress = if (next == null || target <= floor) {
            1f
        } else {
            ((totalXp - floor).toFloat() / (target - floor).toFloat()).coerceIn(0f, 1f)
        }
        if (result == null) {
            uiState.value = GameOverUiState(
                unit = unit,
                rank = rank,
                nextRank = next,
                rankProgress = progress,
                xpNow = totalXp,
                xpTarget = target
            )
            return
        }
        val best = result.best
        uiState.value = GameOverUiState(
            outcome = result.outcome,
            bestSpecies = best?.species,
            bestTier = best?.tier,
            bestWeight = if (best == null) "" else formatWeight(best.weightKg, unit),
            catches = result.catches.size,
            totalWeight = if (result.catches.isEmpty()) {
                ""
            } else {
                formatWeight(result.totalWeightKg, unit)
            },
            perfectHooks = result.perfectHooks,
            xpAwarded = result.xpAwarded,
            unit = unit,
            newEntries = result.newEntries,
            rank = rank,
            nextRank = next,
            rankProgress = progress,
            xpNow = totalXp,
            xpTarget = target
        )
    }
}
