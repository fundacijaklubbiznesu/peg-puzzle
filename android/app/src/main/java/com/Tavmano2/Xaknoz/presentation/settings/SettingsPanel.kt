package com.Tavmano2.Xaknoz.presentation.settings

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.Tavmano2.Xaknoz.core.ui.ScreenHeader
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton
import com.Tavmano2.Xaknoz.presentation.dialog.ConfirmDialog

@Composable
fun SettingsPanel(
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.resetDone.collect { onMenu() }
    }

    val onLabel = stringResource(R.string.sd_on)
    val offLabel = stringResource(R.string.sd_off)

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.80f),
            SurfaceAlt.copy(alpha = 0.58f),
            BgDeep.copy(alpha = 0.90f)
        ),
        grainCount = 2000,
        grainSeed = 1512,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                backDescription = stringResource(R.string.cd_home),
                onBack = onMenu
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingRow(
                    title = stringResource(R.string.setting_preview),
                    body = stringResource(R.string.setting_preview_body),
                    accent = AccentSecondary
                ) {
                    Switch(
                        checked = state.settings.pathPreview,
                        onCheckedChange = { viewModel.togglePathPreview() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BgDeep,
                            checkedTrackColor = AccentSecondary,
                            uncheckedTrackColor = BgRaise
                        ),
                        modifier = Modifier.semantics {
                            stateDescription = if (state.settings.pathPreview) onLabel else offLabel
                        }
                    )
                }

                SettingRow(
                    title = stringResource(R.string.setting_speed),
                    body = stringResource(R.string.setting_speed_body),
                    accent = AccentChip
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = stringResource(R.string.speed_normal),
                            onClick = { viewModel.setFastDrop(false) },
                            enabled = state.settings.fastDrop,
                            accent = AccentChip,
                            height = 44.dp
                        )
                        SecondaryButton(
                            text = stringResource(R.string.speed_fast),
                            onClick = { viewModel.setFastDrop(true) },
                            enabled = !state.settings.fastDrop,
                            accent = AccentChip,
                            height = 44.dp
                        )
                    }
                }

                SettingRow(
                    title = stringResource(R.string.setting_contrast),
                    body = stringResource(R.string.setting_contrast_body),
                    accent = AccentPrimary
                ) {
                    Switch(
                        checked = state.settings.highContrast,
                        onCheckedChange = { viewModel.toggleHighContrast() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BgDeep,
                            checkedTrackColor = AccentPrimary,
                            uncheckedTrackColor = BgRaise
                        ),
                        modifier = Modifier.semantics {
                            stateDescription = if (state.settings.highContrast) onLabel else offLabel
                        }
                    )
                }

                SettingRow(
                    title = stringResource(R.string.setting_reset),
                    body = stringResource(R.string.setting_reset_body),
                    accent = AccentPrimary
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_reset),
                        onClick = viewModel::askReset,
                        accent = AccentPrimary,
                        height = 44.dp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.settings_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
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

        if (state.confirmReset) {
            ConfirmDialog(
                title = stringResource(R.string.confirm_reset_title),
                message = stringResource(R.string.confirm_reset_body),
                confirmText = stringResource(R.string.cta_reset),
                cancelText = stringResource(R.string.cta_cancel),
                onConfirm = viewModel::confirmReset,
                onCancel = viewModel::dismissReset
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    body: String,
    accent: androidx.compose.ui.graphics.Color,
    control: @Composable () -> Unit
) {
    HudPanel(
        modifier = Modifier.fillMaxWidth(),
        accent = accent,
        container = SurfaceGlass.copy(alpha = 0.6f),
        corner = 18.dp,
        borderAlpha = 0.34f,
        bracketLength = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            control()
        }
    }
}
