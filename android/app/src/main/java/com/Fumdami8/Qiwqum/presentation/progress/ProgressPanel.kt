package com.Fumdami8.Qiwqum.presentation.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.di.ServiceLocator
import com.Fumdami8.Qiwqum.core.theme.AuroraMint
import com.Fumdami8.Qiwqum.core.theme.DeepHarbor
import com.Fumdami8.Qiwqum.core.theme.EmberLure
import com.Fumdami8.Qiwqum.core.theme.FrostCyan
import com.Fumdami8.Qiwqum.core.theme.IceCanvas
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.ui.AuroraBackground
import com.Fumdami8.Qiwqum.core.ui.EmptyNote
import com.Fumdami8.Qiwqum.core.ui.FrostCard
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.ScreenHeader
import com.Fumdami8.Qiwqum.core.ui.StatCard

@Composable
fun ProgressScreen(onBack: () -> Unit) {
    val progressViewModel: ProgressViewModel = viewModel(factory = ServiceLocator.factory)
    val state by progressViewModel.state.collectAsStateWithLifecycle()

    AuroraBackground(
        gradient = listOf(IceCanvas, IceSurface, IceEdge),
        imageAlpha = 0.26f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.menu_progress),
                subtitle = stringResource(R.string.progress_subtitle),
                onBack = onBack
            )
            Spacer(modifier = Modifier.height(8.dp))
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(Labels.rankName(state.rank)),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDeep
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.rankProgress },
                    color = FrostCyan,
                    trackColor = IceSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                val next = state.nextRank
                Text(
                    text = if (next == null) {
                        stringResource(R.string.rank_line_max, stringResource(Labels.rankName(state.rank)), state.xpNow)
                    } else {
                        stringResource(
                            R.string.progress_next_rank,
                            stringResource(Labels.rankName(next)),
                            state.xpTarget
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (state.empty) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyNote(
                        text = stringResource(R.string.progress_empty),
                        spriteRes = Labels.LURE_SPRITE
                    )
                }
            } else {
                LifetimeStats(state = state)
                Spacer(modifier = Modifier.height(12.dp))
                SpotTable(state = state)
                Spacer(modifier = Modifier.height(12.dp))
                BaitRail(state = state)
                Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LifetimeStats(state: ProgressUiState) {
    val tripsValue = if (state.trips <= 0) "" else state.trips.toString()
    val castsValue = if (state.casts <= 0) "" else state.casts.toString()
    val catchesValue = if (state.catches <= 0) "" else state.catches.toString()
    val perfectValue = if (state.perfectHooks <= 0) "" else state.perfectHooks.toString()
    val bestValue = if (state.bestWeight.isBlank()) {
        ""
    } else {
        stringResource(Labels.weightFormat(state.unit), state.bestWeight)
    }
    val rateValue = if (state.hookRate <= 0) {
        ""
    } else {
        stringResource(R.string.value_percent, state.hookRate)
    }
    val rowOne = listOf(tripsValue, castsValue, catchesValue).count { it.isNotBlank() }
    val rowTwo = listOf(perfectValue, bestValue, rateValue).count { it.isNotBlank() }
    Column(modifier = Modifier.fillMaxWidth()) {
        if (rowOne >= 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (tripsValue.isNotBlank()) {
                    StatCard(
                        label = stringResource(R.string.stat_trips),
                        value = tripsValue,
                        accent = DeepHarbor,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (castsValue.isNotBlank()) {
                    StatCard(
                        label = stringResource(R.string.stat_casts),
                        value = castsValue,
                        accent = FrostCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (catchesValue.isNotBlank()) {
                    StatCard(
                        label = stringResource(R.string.stat_catches),
                        value = catchesValue,
                        accent = AuroraMint,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (rowTwo >= 2) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (perfectValue.isNotBlank()) {
                    StatCard(
                        label = stringResource(R.string.stat_perfect_hooks),
                        value = perfectValue,
                        accent = EmberLure,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (bestValue.isNotBlank()) {
                    StatCard(
                        label = stringResource(R.string.stat_best),
                        value = bestValue,
                        accent = DeepHarbor,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rateValue.isNotBlank()) {
                    StatCard(
                        label = stringResource(R.string.stat_hook_rate),
                        value = rateValue,
                        accent = FrostCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotTable(state: ProgressUiState) {
    if (state.spotRows.isEmpty()) return
    FrostCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.progress_spots),
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        state.spotRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Labels.spotName(row.spot)),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkDeep,
                    modifier = Modifier.weight(0.42f)
                )
                Box(
                    modifier = Modifier
                        .weight(0.33f)
                        .height(8.dp)
                        .background(color = IceSurface, shape = CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(row.fraction)
                            .height(8.dp)
                            .background(color = FrostCyan, shape = CircleShape)
                    )
                }
                Text(
                    text = stringResource(
                        R.string.progress_spot_value,
                        row.catches,
                        row.bestWeight
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepHarbor,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.25f)
                )
            }
        }
    }
}

@Composable
private fun BaitRail(state: ProgressUiState) {
    if (state.baitRows.isEmpty()) return
    FrostCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.progress_baits),
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        state.baitRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Labels.baitName(row.bait)),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkDeep,
                    modifier = Modifier.weight(0.45f)
                )
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .height(8.dp)
                        .background(color = IceSurface, shape = CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(row.fraction)
                            .height(8.dp)
                            .background(color = AuroraMint, shape = CircleShape)
                    )
                }
                Text(
                    text = stringResource(R.string.value_percent, row.percent),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepHarbor,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.2f)
                )
            }
        }
    }
}
