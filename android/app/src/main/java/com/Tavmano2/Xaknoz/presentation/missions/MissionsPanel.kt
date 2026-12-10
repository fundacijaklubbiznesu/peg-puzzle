package com.Tavmano2.Xaknoz.presentation.missions

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentClear
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.core.theme.BgRaise
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.core.theme.TextSecondary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.EmptyNote
import com.Tavmano2.Xaknoz.core.ui.HudPanel
import com.Tavmano2.Xaknoz.core.ui.ScreenHeader
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton
import com.Tavmano2.Xaknoz.domain.model.MissionId

@Composable
fun MissionsPanel(
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: MissionsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.80f),
            SurfaceAlt.copy(alpha = 0.58f),
            BgDeep.copy(alpha = 0.90f)
        ),
        grainCount = 2000,
        grainSeed = 8821,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.missions_title),
                subtitle = stringResource(R.string.wallet_total, state.chips),
                backDescription = stringResource(R.string.cd_home),
                onBack = onMenu
            )

            if (state.board.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyNote(text = stringResource(R.string.missions_empty))
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.board) { entry ->
                        val accent = when {
                            entry.claimed -> AccentClear
                            entry.complete -> AccentChip
                            else -> AccentSecondary
                        }
                        HudPanel(
                            modifier = Modifier.fillMaxWidth(),
                            accent = accent,
                            container = SurfaceGlass.copy(alpha = 0.6f),
                            corner = 18.dp,
                            borderAlpha = 0.36f,
                            bracketLength = 14.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = missionName(entry.mission.id),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = missionBrief(entry.mission.id),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary
                                )
                                LinearProgressIndicator(
                                    progress = { entry.fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = accent,
                                    trackColor = BgRaise
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.fraction,
                                            entry.current,
                                            entry.mission.target
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Image(
                                        painter = painterResource(R.drawable.sprite_4),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = entry.mission.reward.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AccentChip
                                    )
                                    Box(modifier = Modifier.weight(1f))
                                    SecondaryButton(
                                        text = if (entry.claimed) {
                                            stringResource(R.string.cta_claimed)
                                        } else {
                                            stringResource(R.string.cta_claim)
                                        },
                                        onClick = { viewModel.claim(entry.mission.id) },
                                        enabled = entry.complete && !entry.claimed,
                                        accent = accent,
                                        height = 44.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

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
                    accent = AccentSecondary
                )
            }
        }
    }
}

@Composable
private fun missionName(id: MissionId): String = when (id) {
    MissionId.CHIP_HUNTER -> stringResource(R.string.mission_chip_hunter)
    MissionId.CLEAN_WIRING -> stringResource(R.string.mission_clean_wiring)
    MissionId.WALL_ARTIST -> stringResource(R.string.mission_wall_artist)
    MissionId.FULL_MARKS -> stringResource(R.string.mission_full_marks)
}

@Composable
private fun missionBrief(id: MissionId): String = when (id) {
    MissionId.CHIP_HUNTER -> stringResource(R.string.mission_chip_hunter_brief)
    MissionId.CLEAN_WIRING -> stringResource(R.string.mission_clean_wiring_brief)
    MissionId.WALL_ARTIST -> stringResource(R.string.mission_wall_artist_brief)
    MissionId.FULL_MARKS -> stringResource(R.string.mission_full_marks_brief)
}
