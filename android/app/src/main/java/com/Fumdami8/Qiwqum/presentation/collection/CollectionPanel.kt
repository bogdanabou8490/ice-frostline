package com.Fumdami8.Qiwqum.presentation.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.core.di.ServiceLocator
import com.Fumdami8.Qiwqum.core.theme.AuroraMint
import com.Fumdami8.Qiwqum.core.theme.IceCanvas
import com.Fumdami8.Qiwqum.core.theme.IceEdge
import com.Fumdami8.Qiwqum.core.theme.IceSurface
import com.Fumdami8.Qiwqum.core.ui.AuroraBackground
import com.Fumdami8.Qiwqum.core.ui.EmptyNote
import com.Fumdami8.Qiwqum.core.ui.Labels
import com.Fumdami8.Qiwqum.core.ui.ScreenHeader
import com.Fumdami8.Qiwqum.core.ui.SpeciesTile
import com.Fumdami8.Qiwqum.presentation.dialog.SpeciesDialog

@Composable
fun CollectionScreen(onBack: () -> Unit) {
    val collectionViewModel: CollectionViewModel = viewModel(factory = ServiceLocator.factory)
    val state by collectionViewModel.state.collectAsStateWithLifecycle()
    val selected by collectionViewModel.selected.collectAsStateWithLifecycle()

    AuroraBackground(
        gradient = listOf(IceCanvas, IceSurface, IceEdge),
        imageAlpha = 0.26f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.menu_collection),
                subtitle = stringResource(R.string.collection_subtitle),
                trailing = stringResource(
                    R.string.menu_journal_count,
                    state.unlockedCount,
                    state.total
                ),
                onBack = onBack
            )
            if (state.unlockedCount == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyNote(
                        text = stringResource(R.string.collection_empty),
                        spriteRes = Labels.LURE_SPRITE
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(state.slots) { slot ->
                        SpeciesTile(
                            species = slot.species,
                            tier = slot.tier,
                            unlocked = slot.unlocked,
                            accent = AuroraMint,
                            caption = if (slot.unlocked) {
                                stringResource(Labels.weightFormat(state.unit), slot.weight)
                            } else {
                                stringResource(R.string.collection_locked_caption)
                            },
                            stateLabel = stringResource(
                                if (slot.unlocked) {
                                    R.string.a11y_slot_unlocked
                                } else {
                                    R.string.a11y_slot_locked
                                }
                            ),
                            onClick = { collectionViewModel.select(slot) }
                        )
                    }
                }
            }
            Box(modifier = Modifier.height(16.dp))
        }
    }

    val current = selected
    if (current != null) {
        SpeciesDialog(
            species = current.species,
            recordLine = stringResource(Labels.weightFormat(state.unit), current.weight),
            timesLine = stringResource(R.string.collection_times, current.times),
            onDismiss = { collectionViewModel.dismiss() }
        )
    }
}
