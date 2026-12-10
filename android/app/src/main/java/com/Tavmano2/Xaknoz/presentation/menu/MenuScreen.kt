package com.Tavmano2.Xaknoz.presentation.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentPrimary
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextMuted
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.HudPanel
import com.Tavmano2.Xaknoz.core.ui.PrimaryButton
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton
import com.Tavmano2.Xaknoz.core.ui.StatCard

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    val float = rememberInfiniteTransition(label = "menuFloat")
    val tokenLift by float.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "tokenLift"
    )

    val visibleStats = (if (state.bestBolts > 0) 1 else 0) + (if (state.clearedStages > 0) 1 else 0)

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.66f),
            SurfaceAlt.copy(alpha = 0.56f),
            BgDeep.copy(alpha = 0.86f)
        ),
        grainCount = 2600,
        grainSeed = 7717,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceGlass.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, AccentChip.copy(alpha = 0.32f)),
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_4),
                            contentDescription = stringResource(R.string.cd_chip),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.chips.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = AccentChip,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(240)) + slideInVertically { it / 8 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HudPanel(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        accent = AccentPrimary,
                        container = SurfaceAlt.copy(alpha = 0.64f),
                        corner = 24.dp,
                        borderAlpha = 0.55f,
                        bracketLength = 22.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                painter = painterResource(R.drawable.sprite_1),
                                contentDescription = stringResource(R.string.cd_token),
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color(state.skinTint)),
                                modifier = Modifier
                                    .size(54.dp)
                                    .graphicsLayer { translationY = tokenLift }
                            )
                            Text(
                                text = stringResource(R.string.stage_label, state.nextStage + 1),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            PrimaryButton(
                                text = stringResource(R.string.cta_play),
                                onClick = { onPlay(state.nextStage) },
                                modifier = Modifier.fillMaxWidth(),
                                height = 56.dp
                            )
                        }
                    }

                    if (visibleStats >= 2) {
                        Column(
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                value = state.bestBolts,
                                label = stringResource(R.string.stat_best_bolts),
                                accent = AccentSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                            StatCard(
                                value = state.clearedStages,
                                label = stringResource(R.string.stat_cleared),
                                accent = AccentPrimary,
                                display = stringResource(
                                    R.string.fraction,
                                    state.clearedStages,
                                    state.stageCount
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    } else {
                        HudPanel(
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight(),
                            accent = AccentSecondary,
                            container = SurfaceGlass.copy(alpha = 0.6f),
                            corner = 24.dp,
                            borderAlpha = 0.4f,
                            bracketLength = 18.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.sprite_5),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(R.string.menu_first_run),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_levels),
                    onClick = onLevels,
                    modifier = Modifier.weight(1f),
                    accent = AccentSecondary
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_tutorial),
                    onClick = onTutorial,
                    modifier = Modifier.weight(1f),
                    accent = AccentChip
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cta_collection),
                    onClick = onCollection,
                    modifier = Modifier.weight(1f),
                    accent = AccentPrimary
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_missions),
                    onClick = onMissions,
                    modifier = Modifier.weight(1f),
                    accent = AccentSecondary
                )
            }

            SecondaryButton(
                text = stringResource(R.string.cta_settings),
                onClick = onSettings,
                modifier = Modifier.fillMaxWidth(),
                accent = AccentChip
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.menu_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
