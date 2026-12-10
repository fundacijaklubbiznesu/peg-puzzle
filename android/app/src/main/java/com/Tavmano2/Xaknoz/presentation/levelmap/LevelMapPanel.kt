package com.Tavmano2.Xaknoz.presentation.levelmap

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentClear
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextMuted
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.HudPanel
import com.Tavmano2.Xaknoz.core.ui.ScreenHeader
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton

@Composable
fun LevelMapPanel(
    onStage: (Int) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: LevelMapViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.78f),
            SurfaceAlt.copy(alpha = 0.60f),
            BgDeep.copy(alpha = 0.88f)
        ),
        grainCount = 2000,
        grainSeed = 9123,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.level_map_title),
                subtitle = stringResource(R.string.fraction, state.unlockedStages, state.stageCount),
                backDescription = stringResource(R.string.cd_home),
                onBack = onMenu
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items((0 until state.stageCount).toList()) { index ->
                    val unlocked = index < state.unlockedStages
                    val bolts = state.bolts[index] ?: 0
                    HudPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .graphicsLayer { alpha = if (unlocked) 1f else 0.45f }
                            .semantics {
                                stateDescription = if (unlocked) {
                                    UNLOCKED_TAG
                                } else {
                                    LOCKED_TAG
                                }
                            }
                            .clickable(enabled = unlocked) { onStage(index) },
                        accent = if (bolts >= 3) AccentClear else AccentSecondary,
                        container = SurfaceGlass.copy(alpha = if (unlocked) 0.68f else 0.4f),
                        corner = 18.dp,
                        borderAlpha = if (unlocked) 0.45f else 0.2f,
                        bracketLength = 12.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (unlocked) TextPrimary else TextMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(3) { slot ->
                                    Image(
                                        painter = painterResource(R.drawable.sprite_5),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .graphicsLayer {
                                                alpha = if (slot < bolts) 1f else 0.18f
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.level_map_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 18.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth(),
                    accent = AccentChip
                )
            }
        }
    }
}

private const val UNLOCKED_TAG = "open"
private const val LOCKED_TAG = "locked"
