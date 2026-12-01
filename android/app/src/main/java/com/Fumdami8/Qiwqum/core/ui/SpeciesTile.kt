package com.Fumdami8.Qiwqum.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkFaint
import com.Fumdami8.Qiwqum.core.theme.SnowWhite
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.Tier

@Composable
fun SpeciesTile(
    species: Species,
    tier: Tier,
    unlocked: Boolean,
    accent: Color,
    caption: String,
    stateLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spriteSize: Dp = 56.dp
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = SnowWhite.copy(alpha = if (unlocked) 0.78f else 0.42f),
        border = BorderStroke(1.dp, if (unlocked) accent.copy(alpha = 0.6f) else IceEdge.copy(alpha = 0.45f)),
        modifier = modifier
            .heightIn(min = 112.dp)
            .semantics { stateDescription = stateLabel }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Labels.sprite(species)),
                contentDescription = stringResource(Labels.speciesName(species)),
                contentScale = ContentScale.Fit,
                alpha = if (unlocked) 1f else 0.12f,
                colorFilter = if (unlocked) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                modifier = Modifier.size(spriteSize)
            )
            Text(
                text = stringResource(Labels.tierName(tier)),
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) accent else InkFaint,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) InkDeep else InkFaint,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            if (!unlocked) {
                Text(
                    text = stringResource(R.string.locked_slot),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkFaint,
                    maxLines = 1
                )
            }
        }
    }
}
