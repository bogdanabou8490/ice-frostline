package com.Fumdami8.Qiwqum.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Fumdami8.Qiwqum.core.theme.DeepHarbor
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.InkFaint
import com.Fumdami8.Qiwqum.core.theme.SnowWhite

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    enabled: Boolean = true,
    accent: Color = DeepHarbor,
    height: Dp = 52.dp
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (enabled) IceEdge else IceEdge.copy(alpha = 0.4f)),
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SnowWhite.copy(alpha = if (enabled) 0.62f else 0.3f),
            contentColor = accent,
            disabledContainerColor = SnowWhite.copy(alpha = 0.28f),
            disabledContentColor = InkFaint
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .height(height)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}
