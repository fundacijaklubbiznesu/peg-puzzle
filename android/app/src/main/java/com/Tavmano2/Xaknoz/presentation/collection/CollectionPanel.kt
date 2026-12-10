package com.Tavmano2.Xaknoz.presentation.collection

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextPrimary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.HudPanel
import com.Tavmano2.Xaknoz.core.ui.ScreenHeader
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton
import com.Tavmano2.Xaknoz.domain.model.SkinId

@Composable
fun CollectionPanel(
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: CollectionViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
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
        grainSeed = 6610,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.collection_title),
                subtitle = stringResource(R.string.wallet_total, state.chips),
                backDescription = stringResource(R.string.cd_home),
                onBack = onMenu,
                trailing = {
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = stringResource(R.string.cd_chip),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(24.dp)
                    )
                }
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.catalog) { skin ->
                    val owned = state.owned.contains(skin.id)
                    val equipped = state.equipped == skin.id
                    val affordable = state.chips >= skin.price
                    HudPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp),
                        accent = if (equipped) AccentClear else AccentSecondary,
                        container = SurfaceGlass.copy(alpha = 0.6f),
                        corner = 20.dp,
                        borderAlpha = if (equipped) 0.7f else 0.34f,
                        bracketLength = 14.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                painter = painterResource(R.drawable.sprite_1),
                                contentDescription = stringResource(R.string.cd_token),
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color(skin.tint)),
                                modifier = Modifier.size(62.dp)
                            )
                            Text(
                                text = skinName(skin.id),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            if (!owned) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(R.drawable.sprite_4),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = skin.price.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AccentChip
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                            SecondaryButton(
                                text = when {
                                    equipped -> stringResource(R.string.cta_equipped)
                                    owned -> stringResource(R.string.cta_equip)
                                    else -> stringResource(R.string.cta_unlock)
                                },
                                onClick = {
                                    if (owned) viewModel.equip(skin.id) else viewModel.unlock(skin.id)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !equipped && (owned || affordable),
                                accent = if (owned) AccentClear else AccentChip,
                                stateLabel = when {
                                    equipped -> stringResource(R.string.sd_equipped)
                                    owned -> stringResource(R.string.cta_equip)
                                    affordable -> stringResource(R.string.cta_unlock)
                                    else -> stringResource(R.string.sd_not_enough)
                                },
                                height = 46.dp
                            )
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
private fun skinName(id: SkinId): String = when (id) {
    SkinId.PLASMA -> stringResource(R.string.skin_plasma)
    SkinId.AMBER -> stringResource(R.string.skin_amber)
    SkinId.FROST -> stringResource(R.string.skin_frost)
    SkinId.VOLT -> stringResource(R.string.skin_volt)
    SkinId.EMBER -> stringResource(R.string.skin_ember)
    SkinId.VOID -> stringResource(R.string.skin_void)
}
