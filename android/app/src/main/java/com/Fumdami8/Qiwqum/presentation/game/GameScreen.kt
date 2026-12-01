package com.Fumdami8.Qiwqum.presentation.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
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
import com.Fumdami8.Qiwqum.core.theme.DeepHarbor
import com.Fumdami8.Qiwqum.core.theme.EmberLure
import com.Fumdami8.Qiwqum.core.theme.FrostCyan
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurfaceAlt
import com.Fumdami8.Qiwqum.core.theme.InkDeep
import com.Fumdami8.Qiwqum.core.theme.InkFaint
import com.Fumdami8.Qiwqum.core.theme.InkMuted
import com.Fumdami8.Qiwqum.core.theme.NightIce
import com.Fumdami8.Qiwqum.core.theme.SnowWhite
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.PrimaryButton
import com.Fumdami8.Qiwqum.core.ui.SecondaryButton
import com.Fumdami8.Qiwqum.core.ui.StrikeBar
import com.Fumdami8.Qiwqum.domain.model.MissReason
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    daily: Boolean,
    sessionId: Long,
    onGameOver: () -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    var pauseVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(sessionId) {
        gameViewModel.beginSession(sessionId, daily)
    }
    LaunchedEffect(Unit) {
        gameViewModel.sessionFinished.collect { onGameOver() }
    }
    DisposableEffect(sessionId) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onAction = { gameViewModel.onAction() },
        onMoveHole = { gameViewModel.onMoveHole() },
        onPause = {
            pauseVisible = true
            gameViewModel.pause()
        }
    )

    if (pauseVisible) {
        PauseDialog(
            onResume = {
                pauseVisible = false
                gameViewModel.resume()
            },
            onMenu = {
                pauseVisible = false
                onMenu()
            }
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onAction: () -> Unit,
    onMoveHole: () -> Unit,
    onPause: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.35f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(SnowWhite, IceSurfaceAlt, DeepHarbor)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onPause = onPause)
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)) {
                IceHole(state = state)
                if (state.phase == GamePhase.IDLE && state.resultCard == null) {
                    Text(
                        text = stringResource(R.string.game_idle_note),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SnowWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 32.dp)
                    )
                }
                val card = state.resultCard
                if (card != null) {
                    val reveal by animateFloatAsState(
                        targetValue = 1f,
                        animationSpec = tween(260),
                        label = "cardReveal"
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                alpha = reveal
                                translationY = (1f - reveal) * 60f
                            }
                    ) {
                        CatchCard(card = card, unitRes = Labels.weightFormat(state.unit))
                    }
                }
            }
            GamePanel(
                state = state,
                onAction = onAction,
                onMoveHole = onMoveHole
            )
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
        color = SnowWhite.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, IceEdge.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPause, modifier = Modifier.size(48.dp)) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = stringResource(R.string.cd_pause),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(
                        R.string.game_cast_counter,
                        (state.castsResolved + 1).coerceAtMost(state.totalCasts),
                        state.totalCasts
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDeep,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                Spacer(modifier = Modifier.height(4.dp))
                val missState = stringResource(
                    R.string.a11y_misses,
                    state.misses,
                    state.maxMisses
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.semantics { stateDescription = missState }
                ) {
                    for (index in 0 until state.maxMisses) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = if (index < state.misses) AlertRust else IceEdge,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
            Text(
                text = stringResource(Labels.weightFormat(state.unit), state.sessionWeight),
                style = MaterialTheme.typography.headlineLarge,
                color = DeepHarbor,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

@Composable
private fun IceHole(state: GameUiState) {
    val transition = rememberInfiniteTransition(label = "hole")
    val shaft by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shaft"
    )
    val bob by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rim = h * 0.18f
            drawRect(color = SnowWhite, size = Size(w, rim))
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(IceSurfaceAlt, DeepHarbor, NightIce),
                    startY = rim,
                    endY = h
                ),
                topLeft = Offset(0f, rim),
                size = Size(w, h - rim)
            )
            drawOval(
                color = NightIce,
                topLeft = Offset(w * 0.3f, rim - h * 0.05f),
                size = Size(w * 0.4f, h * 0.075f)
            )
            drawOval(
                color = FrostCyan.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.29f, rim - h * 0.058f),
                size = Size(w * 0.42f, h * 0.082f),
                style = Stroke(width = 4f)
            )
            for (index in 0 until 5) {
                val x = w * (0.12f + 0.18f * index) + shaft * w * 0.04f
                drawLine(
                    color = SnowWhite.copy(alpha = 0.08f),
                    start = Offset(x, rim),
                    end = Offset(x + w * 0.08f, h),
                    strokeWidth = 26f
                )
            }
            for (index in 0 until 10) {
                val seed = index * 0.19f
                val bx = w * ((seed * 5f) % 1f)
                val by = h - ((shaft + seed) % 1f) * (h - rim)
                drawCircle(
                    color = SnowWhite.copy(alpha = 0.16f),
                    radius = 2f + (index % 3),
                    center = Offset(bx, by)
                )
            }
            drawLine(
                color = InkDeep,
                start = Offset(w * 0.08f, rim * 0.45f),
                end = Offset(w * 0.34f, rim * (if (state.rodTwitch) 0.72f else 0.62f)),
                strokeWidth = 7f
            )
            drawLine(
                color = IceEdge,
                start = Offset(w * 0.5f, rim),
                end = Offset(w * 0.5f, rim + (h - rim) * (0.12f + 0.5f * state.lureProgress)),
                strokeWidth = 3f
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .padding(start = 10.dp, top = 40.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            for (index in 1..4) {
                Text(
                    text = stringResource(R.string.game_depth_tick, index * 2),
                    style = MaterialTheme.typography.labelSmall,
                    color = IceEdge
                )
            }
        }
        HoleHeat(
            heat = state.holeHeat,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 28.dp, end = 14.dp)
        )
        Image(
            painter = painterResource(Labels.LURE_SPRITE),
            contentDescription = stringResource(R.string.cd_lure),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (70f + 250f * state.lureProgress + bob * state.lureProgress).dp)
                .size(40.dp)
        )
        val species = state.activeSpecies
        if (species != null) {
            Image(
                painter = painterResource(Labels.sprite(species)),
                contentDescription = stringResource(Labels.speciesName(species)),
                contentScale = ContentScale.Fit,
                alpha = if (state.fishRevealed) 1f else 0.45f,
                modifier = Modifier
                    .align(if (state.fishFromRight) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 26.dp)
                    .size(72.dp)
                    .graphicsLayer { scaleX = if (state.fishFromRight) -1f else 1f }
            )
        }
    }
}

@Composable
private fun HoleHeat(heat: Int, modifier: Modifier = Modifier) {
    val heatLabel = stringResource(R.string.game_hole_heat, heat)
    Column(
        modifier = modifier.semantics { stateDescription = heatLabel },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(90.dp)
                .background(color = NightIce.copy(alpha = 0.35f), shape = CircleShape),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height((90f * (heat / 100f).coerceIn(0f, 1f)).dp)
                    .background(
                        color = if (heat >= 40) AuroraMint else EmberLure,
                        shape = CircleShape
                    )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = heatLabel,
            style = MaterialTheme.typography.labelSmall,
            color = SnowWhite
        )
    }
}

@Composable
private fun GamePanel(
    state: GameUiState,
    onAction: () -> Unit,
    onMoveHole: () -> Unit
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val boardWidth = minOf(screenWidth - 32.dp, 380.dp)
    val barWidth = boardWidth - 36.dp
    Surface(
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = SnowWhite.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, IceEdge.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 250.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoChip(
                    text = stringResource(
                        R.string.game_chip_bait,
                        stringResource(Labels.baitName(state.bait))
                    ),
                    accent = FrostCyan,
                    modifier = Modifier.weight(1f)
                )
                InfoChip(
                    text = stringResource(
                        R.string.game_chip_spot,
                        stringResource(Labels.spotName(state.spot))
                    ),
                    accent = DeepHarbor,
                    modifier = Modifier.weight(1f)
                )
                if (state.streak >= 2) {
                    InfoChip(
                        text = stringResource(R.string.game_chip_hot_hand, state.streak),
                        accent = EmberLure,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            StrikeBar(
                marker = state.marker,
                bandCenter = state.bandCenter,
                bandHalf = state.bandHalf,
                coreHalf = state.coreHalf,
                active = state.barActive,
                modifier = Modifier.width(barWidth)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = if (state.phase == GamePhase.IDLE || state.phase == GamePhase.DESCENDING) {
                    stringResource(R.string.cta_drop_line)
                } else {
                    stringResource(R.string.cta_tap_to_hook)
                },
                onClick = onAction,
                enabled = state.actionEnabled,
                height = 64.dp
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (!state.daily) {
                SecondaryButton(
                    text = stringResource(R.string.cta_move_hole),
                    onClick = onMoveHole,
                    enabled = state.moveHoleEnabled,
                    height = 48.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.game_daily_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkFaint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun InfoChip(text: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.heightIn(min = 38.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun CatchCard(card: ResultCard, unitRes: Int) {
    val accent = if (!card.landed) {
        AlertRust
    } else {
        when (card.tier) {
            Tier.TROPHY -> EmberLure
            Tier.KEEPER -> FrostCyan
            else -> InkMuted
        }
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SnowWhite.copy(alpha = 0.95f),
        border = BorderStroke(2.dp, accent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val species = card.species
            if (species != null) {
                Image(
                    painter = painterResource(Labels.sprite(species)),
                    contentDescription = stringResource(Labels.speciesName(species)),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (species != null) {
                        stringResource(Labels.speciesName(species))
                    } else {
                        stringResource(Labels.missReason(card.missReason ?: MissReason.LINE_SLIPPED))
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
                if (card.landed) {
                    Text(
                        text = stringResource(unitRes, card.weight),
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepHarbor
                    )
                    Text(
                        text = if (card.perfect) {
                            stringResource(R.string.game_perfect_hook)
                        } else {
                            stringResource(Labels.tierName(card.tier ?: Tier.SMALL))
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
        }
    }
}
