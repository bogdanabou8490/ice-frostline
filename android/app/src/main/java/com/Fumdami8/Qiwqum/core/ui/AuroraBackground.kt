package com.Fumdami8.Qiwqum.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.theme.AuroraMint
import com.Fumdami8.Qiwqum.core.theme.FrostCyan

@Composable
fun AuroraBackground(
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    imageAlpha: Float = 0.3f,
    reducedMotion: Boolean = false,
    blobTop: Color = AuroraMint,
    blobBottom: Color = FrostCyan,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraDrift"
    )
    val shift = if (reducedMotion) 0.5f else drift
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = imageAlpha,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = Brush.verticalGradient(gradient))
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobTop.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(w * (0.62f + 0.16f * shift), h * 0.16f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * (0.62f + 0.16f * shift), h * 0.16f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobBottom.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * (0.28f - 0.14f * shift), h * 0.84f),
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = Offset(w * (0.28f - 0.14f * shift), h * 0.84f)
            )
        }
        content()
    }
}
