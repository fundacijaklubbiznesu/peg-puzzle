package com.Tavmano2.Xaknoz.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.Tavmano2.Xaknoz.R

@Composable
fun AppBackdrop(
    overlay: List<Color>,
    modifier: Modifier = Modifier,
    grainCount: Int = 1500,
    grainSeed: Int = 1337,
    grainBright: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(overlay))
        )
        GrainLayer(
            modifier = Modifier.matchParentSize(),
            count = grainCount,
            seed = grainSeed,
            bright = grainBright
        )
        content()
    }
}
