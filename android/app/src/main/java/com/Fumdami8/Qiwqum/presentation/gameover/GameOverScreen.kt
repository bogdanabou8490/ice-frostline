package com.Fumdami8.Qiwqum.presentation.gameover

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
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
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.ui.AuroraBackground
import com.Fumdami8.Qiwqum.core.ui.FrostCard
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.PrimaryButton
import com.Fumdami8.Qiwqum.core.ui.SecondaryButton
import com.Fumdami8.Qiwqum.core.ui.StatCard

@Composable
fun GameOverScreen(
    sessionId: Long,
    onPlayAgain: () -> Unit,
    onCollection: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(sessionId) {
        gameOverViewModel.load(sessionId)
    }

    GameOverContent(
        state = state,
        onPlayAgain = onPlayAgain,
        onCollection = onCollection,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onCollection: () -> Unit,
    onMenu: () -> Unit
) {
    AuroraBackground(
        gradient = listOf(IceSurface, IceEdge, DeepHarbor),
        imageAlpha = 0.34f,
        reducedMotion = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(Labels.outcome(state.outcome)),
                style = MaterialTheme.typography.displaySmall,
                color = InkDeep,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(14.dp))
            HeroCard(state = state)
            Spacer(modifier = Modifier.height(12.dp))
            ReportStats(state = state)
            Spacer(modifier = Modifier.height(12.dp))
            NewEntries(state = state)
            Spacer(modifier = Modifier.weight(1f))
            RankBar(state = state)
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_fish_again),
                onClick = onPlayAgain,
                height = 76.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.menu_collection),
                    onClick = onCollection,
                    height = 64.dp,
                    modifier = Modifier.weight(1f)
                )
                MenuButton(onMenu = onMenu, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuButton(onMenu: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        SecondaryButton(
            text = stringResource(R.string.cta_menu),
            onClick = onMenu,
            height = 64.dp
        )
        Image(
            painter = painterResource(R.drawable.icon_home),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .size(22.dp)
        )
    }
}

@Composable
private fun HeroCard(state: GameOverUiState) {
    FrostCard(modifier = Modifier.fillMaxWidth(), corner = 26.dp, elevation = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val species = state.bestSpecies
            Image(
                painter = painterResource(
                    if (species != null) Labels.sprite(species) else Labels.LURE_SPRITE
                ),
                contentDescription = if (species != null) {
                    stringResource(Labels.speciesName(species))
                } else {
                    null
                },
                contentScale = ContentScale.Fit,
                alpha = if (species != null) 1f else 0.55f,
                modifier = Modifier.size(110.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (species != null) {
                        stringResource(Labels.speciesName(species))
                    } else {
                        stringResource(R.string.result_empty_title)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.bestWeight.isBlank()) {
                        stringResource(R.string.result_empty_body)
                    } else {
                        stringResource(Labels.weightFormat(state.unit), state.bestWeight)
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = DeepHarbor
                )
                val tier = state.bestTier
                if (tier != null) {
                    Text(
                        text = stringResource(Labels.tierName(tier)),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmberLure
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportStats(state: GameOverUiState) {
    val catchesValue = if (state.catches <= 0) "" else state.catches.toString()
    val weightValue = if (state.totalWeight.isBlank()) {
        ""
    } else {
        stringResource(Labels.weightFormat(state.unit), state.totalWeight)
    }
    val perfectValue = if (state.perfectHooks <= 0) "" else state.perfectHooks.toString()
    val xpValue = if (state.xpAwarded <= 0) {
        ""
    } else {
        stringResource(R.string.value_xp, state.xpAwarded)
    }
    val visible = listOf(catchesValue, weightValue, perfectValue, xpValue).count { it.isNotBlank() }
    if (visible < 2) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (catchesValue.isNotBlank()) {
            StatCard(
                label = stringResource(R.string.stat_catches),
                value = catchesValue,
                accent = AuroraMint,
                modifier = Modifier.weight(1f)
            )
        }
        if (weightValue.isNotBlank()) {
            StatCard(
                label = stringResource(R.string.stat_total_weight),
                value = weightValue,
                accent = DeepHarbor,
                modifier = Modifier.weight(1f)
            )
        }
        if (perfectValue.isNotBlank()) {
            StatCard(
                label = stringResource(R.string.stat_perfect_hooks),
                value = perfectValue,
                accent = FrostCyan,
                modifier = Modifier.weight(1f)
            )
        }
        if (xpValue.isNotBlank()) {
            StatCard(
                label = stringResource(R.string.stat_xp),
                value = xpValue,
                accent = EmberLure,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NewEntries(state: GameOverUiState) {
    if (state.newEntries.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.result_new_entries),
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            state.newEntries.take(3).forEach { entry ->
                FrostCard(corner = 18.dp, contentPadding = 8.dp, elevation = 6.dp) {
                    Image(
                        painter = painterResource(Labels.sprite(entry.species)),
                        contentDescription = stringResource(Labels.speciesName(entry.species)),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = stringResource(R.string.result_badge_new),
                        style = MaterialTheme.typography.labelSmall,
                        color = AuroraMint
                    )
                }
            }
        }
    }
}

@Composable
private fun RankBar(state: GameOverUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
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
                stringResource(
                    R.string.rank_line_max,
                    stringResource(Labels.rankName(state.rank)),
                    state.xpNow
                )
            } else {
                stringResource(
                    R.string.rank_line,
                    stringResource(Labels.rankName(state.rank)),
                    stringResource(Labels.rankName(next)),
                    state.xpNow,
                    state.xpTarget
                )
            },
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
