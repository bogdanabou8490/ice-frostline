package com.Fumdami8.Qiwqum.presentation.menu

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.Fumdami8.Qiwqum.core.theme.IceCanvas
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.theme.IceSurfaceAlt
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkFaint
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.theme.SnowWhite
import com.Fumdami8.Qiwqum.core.ui.AuroraBackground
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.PrimaryButton
import com.Fumdami8.Qiwqum.core.ui.SecondaryButton
import com.Fumdami8.Qiwqum.core.ui.StatCard

@Composable
fun MenuScreen(
    onPlay: () -> Unit,
    onTripPlan: () -> Unit,
    onCollection: () -> Unit,
    onProgress: () -> Unit,
    onDaily: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    MenuContent(
        state = state,
        onPlay = onPlay,
        onTripPlan = onTripPlan,
        onCollection = onCollection,
        onProgress = onProgress,
        onDaily = onDaily,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onTripPlan: () -> Unit,
    onCollection: () -> Unit,
    onProgress: () -> Unit,
    onDaily: () -> Unit,
    onSettings: () -> Unit
) {
    AuroraBackground(
        gradient = listOf(IceCanvas, IceSurface, IceSurfaceAlt),
        imageAlpha = 0.3f,
        reducedMotion = state.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DeepHarbor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, FrostCyan.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = EmberLure,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(Labels.rankName(state.rank)),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepHarbor
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.brand_wordmark),
                style = MaterialTheme.typography.displaySmall,
                color = InkDeep
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.labelLarge,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoTile(
                    modifier = Modifier.weight(1.6f),
                    spriteRes = Labels.LURE_SPRITE,
                    title = stringResource(R.string.menu_trip_plan),
                    caption = stringResource(
                        R.string.menu_trip_caption,
                        stringResource(Labels.spotName(state.spot)),
                        stringResource(Labels.baitName(state.bait))
                    ),
                    accent = FrostCyan,
                    onClick = onTripPlan
                )
                BentoTile(
                    modifier = Modifier.weight(1f),
                    spriteRes = R.drawable.sprite_1,
                    title = stringResource(R.string.menu_collection),
                    caption = if (state.journalCount == 0) {
                        stringResource(R.string.menu_journal_empty)
                    } else {
                        stringResource(
                            R.string.menu_journal_count,
                            state.journalCount,
                            state.journalTotal
                        )
                    },
                    accent = AuroraMint,
                    onClick = onCollection
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            MenuStats(state = state)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                color = InkFaint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.cta_play),
                onClick = onPlay,
                iconRes = R.drawable.ic_play,
                height = 76.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.menu_progress),
                    onClick = onProgress,
                    iconRes = R.drawable.ic_chart,
                    height = 64.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.menu_daily),
                    onClick = onDaily,
                    iconRes = R.drawable.ic_calendar,
                    height = 64.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.menu_settings),
                    onClick = onSettings,
                    iconRes = R.drawable.ic_gear,
                    height = 64.dp,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuStats(state: MenuUiState) {
    val catchesValue = if (state.catches <= 0) "" else state.catches.toString()
    val bestValue = if (state.bestWeight.isBlank()) {
        ""
    } else {
        stringResource(Labels.weightFormat(state.unit), state.bestWeight)
    }
    val perfectValue = if (state.perfectPercent <= 0) {
        ""
    } else {
        stringResource(R.string.value_percent, state.perfectPercent)
    }
    val visible = listOf(catchesValue, bestValue, perfectValue).count { it.isNotBlank() }
    if (visible < 2) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (catchesValue.isNotBlank()) {
            StatCard(
                label = stringResource(R.string.stat_catches),
                value = catchesValue,
                accent = AuroraMint,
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
        if (perfectValue.isNotBlank()) {
            StatCard(
                label = stringResource(R.string.stat_perfect),
                value = perfectValue,
                accent = EmberLure,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BentoTile(
    spriteRes: Int,
    title: String,
    caption: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(24.dp),
            color = SnowWhite.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, IceEdge.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(spriteRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDeep,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
