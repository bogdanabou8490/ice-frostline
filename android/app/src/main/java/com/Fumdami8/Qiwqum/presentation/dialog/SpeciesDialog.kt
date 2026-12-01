package com.Fumdami8.Qiwqum.presentation.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.theme.DeepHarbor
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.theme.SnowWhite
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.domain.model.Species

@Composable
fun SpeciesDialog(
    species: Species,
    recordLine: String,
    timesLine: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = SnowWhite,
        title = {
            Text(
                text = stringResource(Labels.speciesName(species)),
                style = MaterialTheme.typography.headlineMedium,
                color = DeepHarbor
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(Labels.sprite(species)),
                    contentDescription = stringResource(Labels.speciesName(species)),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(120.dp)
                )
                Text(
                    text = stringResource(Labels.speciesBlurb(species)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = recordLine,
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepHarbor
                )
                Text(
                    text = timesLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.cta_close),
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepHarbor
                )
            }
        }
    )
}
