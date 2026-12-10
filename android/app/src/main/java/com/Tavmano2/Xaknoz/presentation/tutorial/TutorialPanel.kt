package com.Tavmano2.Xaknoz.presentation.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.Tavmano2.Xaknoz.core.theme.TextSecondary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.HudPanel
import com.Tavmano2.Xaknoz.core.ui.PrimaryButton
import com.Tavmano2.Xaknoz.core.ui.ScreenHeader
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton

@Composable
fun TutorialPanel(
    onDone: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: TutorialViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val step by viewModel.step.collectAsStateWithLifecycle()

    val titles = listOf(
        stringResource(R.string.tutorial_title_1),
        stringResource(R.string.tutorial_title_2),
        stringResource(R.string.tutorial_title_3),
        stringResource(R.string.tutorial_title_4)
    )
    val bodies = listOf(
        stringResource(R.string.tutorial_body_1),
        stringResource(R.string.tutorial_body_2),
        stringResource(R.string.tutorial_body_3),
        stringResource(R.string.tutorial_body_4)
    )

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.80f),
            SurfaceAlt.copy(alpha = 0.58f),
            BgDeep.copy(alpha = 0.90f)
        ),
        grainCount = 2000,
        grainSeed = 3344,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.tutorial_title),
                subtitle = stringResource(R.string.fraction, step + 1, 4),
                backDescription = stringResource(R.string.cd_home),
                onBack = onMenu
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                HudPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    accent = AccentSecondary,
                    container = SurfaceGlass.copy(alpha = 0.55f),
                    corner = 20.dp,
                    borderAlpha = 0.4f
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp)
                    ) {
                        val cols = 5
                        val rows = 4
                        val stepX = size.width / cols
                        val stepY = size.height / rows
                        for (row in 0 until rows) {
                            for (col in 0 until cols) {
                                val shift = if (row % 2 == 0) 0f else stepX * 0.3f
                                drawCircle(
                                    color = AccentSecondary,
                                    radius = 5f,
                                    center = Offset((col + 0.5f) * stepX + shift, (row + 0.5f) * stepY),
                                    alpha = 0.32f
                                )
                            }
                        }
                        val lanes = when (step) {
                            0 -> listOf(2, 2, 1, 1)
                            1 -> listOf(1, 2, 3, 3)
                            2 -> listOf(3, 3, 4, 4)
                            else -> listOf(2, 1, 1, 0)
                        }
                        lanes.forEachIndexed { index, lane ->
                            if (index == 0) return@forEachIndexed
                            val previous = lanes[index - 1]
                            drawLine(
                                color = AccentPrimary,
                                start = Offset((previous + 0.5f) * stepX, (index - 0.5f) * stepY),
                                end = Offset((lane + 0.5f) * stepX, (index + 0.5f) * stepY),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round,
                                alpha = 0.9f
                            )
                        }
                        drawCircle(
                            color = AccentChip,
                            radius = 9f,
                            center = Offset((lanes.first() + 0.5f) * stepX, 0.5f * stepY)
                        )
                        drawCircle(
                            color = AccentClear,
                            radius = 11f,
                            center = Offset((lanes.last() + 0.5f) * stepX, size.height - 4f),
                            alpha = 0.9f
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tutorialStep"
                ) { current ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = titles[current],
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = bodies[current],
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (index == step) 22.dp else 8.dp)
                                .background(
                                    color = if (index == step) AccentSecondary else TextMuted,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_back),
                        onClick = viewModel::back,
                        modifier = Modifier.weight(1f),
                        enabled = step > 0,
                        accent = AccentSecondary
                    )
                    if (step < TutorialViewModel.LAST_STEP) {
                        PrimaryButton(
                            text = stringResource(R.string.cta_next),
                            onClick = viewModel::next,
                            modifier = Modifier.weight(1.4f),
                            height = 52.dp
                        )
                    } else {
                        PrimaryButton(
                            text = stringResource(R.string.cta_done),
                            onClick = {
                                viewModel.reset()
                                onDone()
                            },
                            modifier = Modifier.weight(1.4f),
                            height = 52.dp,
                            startColor = AccentClear,
                            endColor = AccentSecondary
                        )
                    }
                }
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
