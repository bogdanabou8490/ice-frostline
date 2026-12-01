package com.Fumdami8.Qiwqum.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.Fumdami8.Qiwqum.core.theme.AuroraMint
import com.Fumdami8.Qiwqum.core.theme.EmberLure
import com.Fumdami8.Qiwqum.core.theme.FrostCyan
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.theme.InkDeep

@Composable
fun StrikeBar(
    marker: Float,
    bandCenter: Float,
    bandHalf: Float,
    coreHalf: Float,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val w = size.width
        val h = size.height
        val radius = CornerRadius(h / 2f, h / 2f)
        drawRoundRect(
            color = IceSurface,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = radius
        )
        if (active) {
            val bandLeft = ((bandCenter - bandHalf).coerceIn(0f, 1f)) * w
            val bandRight = ((bandCenter + bandHalf).coerceIn(0f, 1f)) * w
            drawRoundRect(
                color = FrostCyan.copy(alpha = 0.45f),
                topLeft = Offset(bandLeft, 0f),
                size = Size(bandRight - bandLeft, h),
                cornerRadius = radius
            )
            drawRoundRect(
                color = FrostCyan,
                topLeft = Offset(bandLeft, 0f),
                size = Size(bandRight - bandLeft, h),
                cornerRadius = radius,
                style = Stroke(width = 3f)
            )
            val coreLeft = ((bandCenter - coreHalf).coerceIn(0f, 1f)) * w
            val coreRight = ((bandCenter + coreHalf).coerceIn(0f, 1f)) * w
            drawRoundRect(
                color = AuroraMint.copy(alpha = 0.7f),
                topLeft = Offset(coreLeft, 0f),
                size = Size(coreRight - coreLeft, h),
                cornerRadius = radius
            )
            val x = marker.coerceIn(0f, 1f) * w
            drawRoundRect(
                color = InkDeep,
                topLeft = Offset(x - 3f, 0f),
                size = Size(6f, h),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawCircle(color = EmberLure, radius = h * 0.22f, center = Offset(x, h * 0.2f))
        }
    }
}
