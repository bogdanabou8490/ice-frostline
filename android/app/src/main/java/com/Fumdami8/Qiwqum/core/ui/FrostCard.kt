package com.Fumdami8.Qiwqum.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Fumdami8.Qiwqum.core.theme.FrostCyan
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.SnowWhite

@Composable
fun FrostCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    fillAlpha: Float = 0.72f,
    borderAlpha: Float = 0.55f,
    elevation: Dp = 10.dp,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Surface(
        shape = shape,
        color = SnowWhite.copy(alpha = fillAlpha),
        border = BorderStroke(1.dp, IceEdge.copy(alpha = borderAlpha)),
        modifier = modifier.shadow(
            elevation = elevation,
            shape = shape,
            spotColor = FrostCyan,
            ambientColor = FrostCyan
        )
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}
