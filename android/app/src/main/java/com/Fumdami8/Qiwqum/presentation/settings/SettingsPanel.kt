package com.Fumdami8.Qiwqum.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.di.ServiceLocator
import com.Fumdami8.Qiwqum.core.theme.AlertRust
import com.Fumdami8.Qiwqum.core.theme.AuroraMint
import com.Fumdami8.Qiwqum.core.theme.FrostCyan
import com.Fumdami8.Qiwqum.core.theme.IceCanvas
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkFaint
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.theme.SnowWhite
import com.Fumdami8.Qiwqum.core.ui.AuroraBackground
import com.Fumdami8.Qiwqum.core.ui.ChipToggle
import com.Fumdami8.Qiwqum.core.ui.FrostCard
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.ScreenHeader
import com.Fumdami8.Qiwqum.core.ui.SecondaryButton
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.presentation.dialog.ConfirmDialog

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onBack = onBack,
        onAssist = { settingsViewModel.toggleStrikeAssist() },
        onMotion = { settingsViewModel.toggleReducedMotion() },
        onUnit = { settingsViewModel.setUnit(it) },
        onAskReset = { settingsViewModel.askReset() }
    )
    if (state.confirmVisible) {
        ConfirmDialog(
            title = stringResource(R.string.settings_reset),
            message = stringResource(R.string.settings_reset_confirm),
            onConfirm = { settingsViewModel.confirmReset() },
            onCancel = { settingsViewModel.cancelReset() }
        )
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onAssist: () -> Unit,
    onMotion: () -> Unit,
    onUnit: (WeightUnit) -> Unit,
    onAskReset: () -> Unit
) {
    AuroraBackground(
        gradient = listOf(IceCanvas, IceSurface, IceEdge),
        imageAlpha = 0.24f,
        reducedMotion = state.reducedMotion
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.menu_settings),
                subtitle = stringResource(R.string.settings_subtitle),
                onBack = onBack
            )
            Spacer(modifier = Modifier.height(10.dp))
            SwitchRow(
                title = stringResource(R.string.settings_assist),
                body = stringResource(R.string.settings_assist_body),
                checked = state.strikeAssist,
                onToggle = onAssist
            )
            Spacer(modifier = Modifier.height(10.dp))
            SwitchRow(
                title = stringResource(R.string.settings_motion),
                body = stringResource(R.string.settings_motion_body),
                checked = state.reducedMotion,
                onToggle = onMotion
            )
            Spacer(modifier = Modifier.height(10.dp))
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_units),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_units_body),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChipToggle(
                        label = stringResource(Labels.unitSuffix(WeightUnit.KG)),
                        selected = state.unit == WeightUnit.KG,
                        accent = FrostCyan,
                        onClick = { onUnit(WeightUnit.KG) },
                        modifier = Modifier.width(96.dp)
                    )
                    ChipToggle(
                        label = stringResource(Labels.unitSuffix(WeightUnit.LB)),
                        selected = state.unit == WeightUnit.LB,
                        accent = AuroraMint,
                        onClick = { onUnit(WeightUnit.LB) },
                        modifier = Modifier.width(96.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FrostCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_reset),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.resetDone) {
                        stringResource(R.string.settings_reset_done)
                    } else {
                        stringResource(R.string.settings_reset_body)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.resetDone) AuroraMint else InkMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.cta_reset_book),
                    onClick = onAskReset,
                    accent = AlertRust,
                    height = 50.dp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.settings_footer),
                style = MaterialTheme.typography.labelSmall,
                color = InkFaint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    body: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val stateLabel = stringResource(if (checked) R.string.state_on else R.string.state_off)
    FrostCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SnowWhite,
                    checkedTrackColor = FrostCyan,
                    uncheckedThumbColor = SnowWhite,
                    uncheckedTrackColor = IceEdge,
                    uncheckedBorderColor = IceEdge
                ),
                modifier = Modifier.semantics { stateDescription = stateLabel }
            )
        }
    }
}
