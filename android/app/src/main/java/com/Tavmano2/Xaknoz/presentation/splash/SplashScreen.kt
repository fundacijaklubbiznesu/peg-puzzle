package com.Tavmano2.Xaknoz.presentation.splash

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentPrimary
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.core.theme.BgRaise
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextMuted
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.core.theme.TextSecondary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.HudPanel

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    val pulse = rememberInfiniteTransition(label = "splashPulse")
    val plateScale by pulse.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "plateScale"
    )
    val travel by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Restart),
        label = "tokenTravel"
    )
    val loadingAlpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "loadingAlpha"
    )

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.82f),
            BgRaise.copy(alpha = 0.74f),
            BgDeep.copy(alpha = 0.90f)
        ),
        grainCount = 1200,
        grainSeed = 4051,
        grainBright = false
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = 7
            val rows = 11
            val stepX = size.width / (cols + 1)
            val stepY = size.height / (rows + 1)
            for (row in 1..rows) {
                for (col in 1..cols) {
                    val shift = if (row % 2 == 0) stepX * 0.5f else 0f
                    drawCircle(
                        color = AccentSecondary,
                        radius = 3f,
                        center = Offset(col * stepX + shift, row * stepY),
                        alpha = 0.12f
                    )
                }
            }
            val lane = 3
            val headRow = travel * (rows + 1)
            for (tail in 0..4) {
                val position = headRow - tail * 0.45f
                if (position < 0f) continue
                val shift = if (position.toInt() % 2 == 0) stepX * 0.5f else 0f
                drawCircle(
                    color = AccentPrimary,
                    radius = 9f - tail * 1.4f,
                    center = Offset(lane * stepX + shift, position * stepY),
                    alpha = (0.85f - tail * 0.17f).coerceAtLeast(0.05f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HudPanel(
                modifier = Modifier
                    .size(196.dp)
                    .graphicsLayer {
                        scaleX = plateScale
                        scaleY = plateScale
                    },
                accent = AccentSecondary,
                container = SurfaceGlass.copy(alpha = 0.55f),
                corner = 28.dp,
                borderAlpha = 0.26f,
                bracketLength = 24.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(132.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = AccentPrimary,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = 0.34f
                            scaleX = 1.06f
                            scaleY = 1.12f
                        }
                )
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(40.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp),
                color = AccentSecondary,
                trackColor = SurfaceAlt
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.graphicsLayer { alpha = loadingAlpha }
            )

            Spacer(modifier = Modifier.height(40.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = AccentChip,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2f,
                    alpha = 0.22f
                )
            }
        }
    }
}
