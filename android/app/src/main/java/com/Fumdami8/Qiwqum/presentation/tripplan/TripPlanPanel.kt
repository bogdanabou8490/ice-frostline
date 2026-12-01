package com.Fumdami8.Qiwqum.presentation.tripplan

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
import com.Fumdami8.Qiwqum.core.ui.ChipToggle
import com.Fumdami8.Qiwqum.core.ui.FrostCard
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.PrimaryButton
import com.Fumdami8.Qiwqum.core.ui.ScreenHeader
import com.Fumdami8.Qiwqum.data.sample.SampleData
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.SpotId

@Composable
fun TripPlanScreen(onBack: () -> Unit) {
    val tripPlanViewModel: TripPlanViewModel = viewModel(factory = ServiceLocator.factory)
    val state by tripPlanViewModel.state.collectAsStateWithLifecycle()
    TripPlanContent(
        state = state,
        onBack = onBack,
        onSpot = { tripPlanViewModel.selectSpot(it) },
        onBait = { tripPlanViewModel.selectBait(it) },
        onSave = {
            tripPlanViewModel.saveTrip()
            onBack()
        }
    )
}

@Composable
private fun TripPlanContent(
    state: TripPlanUiState,
    onBack: () -> Unit,
    onSpot: (SpotId) -> Unit,
    onBait: (BaitId) -> Unit,
    onSave: () -> Unit
) {
    AuroraBackground(
        gradient = listOf(IceCanvas, IceSurface, IceEdge),
        imageAlpha = 0.28f,
        reducedMotion = state.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.menu_trip_plan),
                subtitle = stringResource(R.string.trip_subtitle),
                onBack = onBack
            )
            Spacer(modifier = Modifier.height(8.dp))
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.trip_board),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                WeatherLine(
                    name = stringResource(Labels.tempName(state.weather.temp)),
                    read = stringResource(Labels.tempRead(state.weather.temp))
                )
                WeatherLine(
                    name = stringResource(Labels.pressureName(state.weather.pressure)),
                    read = stringResource(Labels.pressureRead(state.weather.pressure))
                )
                WeatherLine(
                    name = stringResource(Labels.skyName(state.weather.sky)),
                    read = stringResource(Labels.skyRead(state.weather.sky))
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.trip_pick_spot),
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            SampleData.spots.forEach { spot ->
                SpotRow(
                    spot = spot.id,
                    depth = spot.depthMeters,
                    difficulty = spot.difficulty,
                    selected = state.spot == spot.id,
                    onClick = { onSpot(spot.id) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.trip_pick_bait),
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SampleData.baits.forEach { bait ->
                    ChipToggle(
                        label = stringResource(Labels.baitName(bait.id)),
                        selected = state.bait == bait.id,
                        accent = baitAccent(bait.id),
                        onClick = { onBait(bait.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (state.matchScore >= 2) {
                    stringResource(R.string.trip_match_full, state.matchScore)
                } else if (state.matchScore == 1) {
                    stringResource(R.string.trip_match_partial, state.matchScore)
                } else {
                    stringResource(R.string.trip_match_none)
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (state.matchScore >= 2) AuroraMint else DeepHarbor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.weight(1f))
            if (state.unsaved) {
                Text(
                    text = stringResource(R.string.trip_unsaved),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmberLure,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            PrimaryButton(
                text = stringResource(R.string.cta_save_trip),
                onClick = onSave,
                height = 72.dp
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun WeatherLine(name: String, read: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = DeepHarbor,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = read,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
private fun SpotRow(
    spot: SpotId,
    depth: Int,
    difficulty: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    ChipToggle(
        label = stringResource(Labels.spotName(spot)),
        caption = stringResource(R.string.trip_spot_caption, depth, difficulty),
        selected = selected,
        accent = FrostCyan,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    )
}

private fun baitAccent(bait: BaitId) = when (bait) {
    BaitId.GLOW_JIG -> AuroraMint
    BaitId.MINNOW_SPOON -> IceEdge
    BaitId.WAXWORM_RIG -> EmberLure
    BaitId.DEEP_FLUTTER -> DeepHarbor
}
