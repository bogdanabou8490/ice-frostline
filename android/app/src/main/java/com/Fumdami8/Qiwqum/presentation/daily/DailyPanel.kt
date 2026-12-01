package com.Fumdami8.Qiwqum.presentation.daily

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.Fumdami8.Qiwqum.core.theme.IceCanvas
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkFaint
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.ui.AuroraBackground
import com.Fumdami8.Qiwqum.core.ui.FrostCard
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.PrimaryButton
import com.Fumdami8.Qiwqum.core.ui.ScreenHeader

@Composable
fun DailyScreen(onBack: () -> Unit, onDropIn: () -> Unit) {
    val dailyViewModel: DailyViewModel = viewModel(factory = ServiceLocator.factory)
    val state by dailyViewModel.state.collectAsStateWithLifecycle()

    AuroraBackground(
        gradient = listOf(IceCanvas, IceSurface, IceEdge),
        imageAlpha = 0.3f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.menu_daily),
                subtitle = stringResource(R.string.daily_subtitle),
                onBack = onBack
            )
            Spacer(modifier = Modifier.height(10.dp))
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.daily_conditions),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Labels.spotName(state.spot)),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(Labels.tempName(state.weather.temp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepHarbor
                    )
                    Text(
                        text = stringResource(Labels.pressureName(state.weather.pressure)),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepHarbor
                    )
                    Text(
                        text = stringResource(Labels.skyName(state.weather.sky)),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepHarbor
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        R.string.daily_bait,
                        stringResource(Labels.baitName(state.bait))
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = AuroraMint
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.daily_rules, state.casts),
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.daily_best_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (state.bestWeight.isBlank()) {
                        stringResource(R.string.daily_no_run)
                    } else {
                        stringResource(Labels.weightFormat(state.unit), state.bestWeight)
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = DeepHarbor
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (state.played) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = IceSurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, IceEdge),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.daily_logged),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkFaint,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                PrimaryButton(
                    text = stringResource(R.string.cta_drop_in),
                    onClick = onDropIn,
                    height = 72.dp
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
