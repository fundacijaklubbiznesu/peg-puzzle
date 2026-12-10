package com.Tavmano2.Xaknoz.presentation.result

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.Image
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentClear
import com.Tavmano2.Xaknoz.core.theme.AccentPrimary
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextMuted
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.BoltRow
import com.Tavmano2.Xaknoz.core.ui.HudPanel
import com.Tavmano2.Xaknoz.core.ui.PrimaryButton
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton
import com.Tavmano2.Xaknoz.core.ui.StatCard
import com.Tavmano2.Xaknoz.domain.model.StageSummary

@Composable
fun ResultScreen(
    summary: StageSummary,
    onNextStage: () -> Unit,
    onDropAgain: () -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: ResultViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(summary.levelIndex, summary.bolts) {
        viewModel.bind(summary.levelIndex)
    }

    val accent = if (summary.cleared) AccentClear else AccentPrimary
    val headline = when {
        summary.cleared -> stringResource(R.string.result_cleared)
        summary.jammed -> stringResource(R.string.result_jammed)
        else -> stringResource(R.string.result_missed)
    }
    val visibleStats = listOf(summary.chips, summary.switchesLeft, summary.bounces).count { it > 0 }

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.80f),
            SurfaceAlt.copy(alpha = 0.58f),
            BgDeep.copy(alpha = 0.90f)
        ),
        grainCount = 2200,
        grainSeed = 5321,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.stage_label, summary.levelIndex + 1),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )

            Text(
                text = headline,
                style = MaterialTheme.typography.displaySmall,
                color = if (summary.cleared) AccentClear else TextPrimary,
                textAlign = TextAlign.Center
            )

            BoltRow(
                earned = summary.bolts,
                total = 3,
                label = stringResource(R.string.sd_bolts, summary.bolts, 3)
            )

            if (visibleStats >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        value = summary.chips,
                        label = stringResource(R.string.stat_chips),
                        accent = AccentChip,
                        display = stringResource(R.string.plus_value, summary.chips),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = summary.switchesLeft,
                        label = stringResource(R.string.stat_switches_left),
                        accent = AccentSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        value = summary.bounces,
                        label = stringResource(R.string.stat_bounces),
                        accent = AccentPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HudPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                accent = accent,
                container = SurfaceGlass.copy(alpha = 0.55f),
                corner = 18.dp,
                borderAlpha = 0.35f,
                bracketLength = 14.dp
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    val cols = summary.cols.coerceAtLeast(1)
                    val rows = summary.rows.coerceAtLeast(1)
                    val stepX = size.width / cols
                    val stepY = size.height / rows
                    for (row in 0 until rows) {
                        for (col in 0 until cols) {
                            drawCircle(
                                color = AccentSecondary,
                                radius = 2f,
                                center = Offset((col + 0.5f) * stepX, (row + 0.5f) * stepY),
                                alpha = 0.18f
                            )
                        }
                    }
                    summary.lanes.forEachIndexed { index, lane ->
                        if (index == 0) return@forEachIndexed
                        val previous = summary.lanes[index - 1]
                        drawLine(
                            color = accent,
                            start = Offset((previous + 0.5f) * stepX, (index - 0.5f) * stepY),
                            end = Offset((lane + 0.5f) * stepX, (index + 0.5f) * stepY),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round,
                            alpha = 0.85f
                        )
                    }
                    val binX = (summary.binIndex + 0.5f) * stepX
                    drawCircle(
                        color = accent,
                        radius = 6f,
                        center = Offset(binX, size.height - 3f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = stringResource(R.string.cd_chip),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(20.dp)
                )
                Text(
                    text = stringResource(R.string.wallet_total, state.chips),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentChip
                )
                Box(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.best_bolts_value, state.bestBolts),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            if (summary.cleared && summary.hasNextStage) {
                PrimaryButton(
                    text = stringResource(R.string.cta_next_stage),
                    onClick = onNextStage,
                    modifier = Modifier.fillMaxWidth(),
                    startColor = AccentClear,
                    endColor = AccentSecondary
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_drop_again),
                    onClick = onDropAgain,
                    modifier = Modifier.fillMaxWidth(),
                    accent = AccentPrimary
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.cta_drop_again),
                    onClick = onDropAgain,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_levels),
                    onClick = onLevels,
                    modifier = Modifier.weight(1f),
                    accent = AccentSecondary
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_menu),
                    onClick = onMenu,
                    modifier = Modifier.weight(1f),
                    accent = AccentChip
                )
            }
        }
    }
}
