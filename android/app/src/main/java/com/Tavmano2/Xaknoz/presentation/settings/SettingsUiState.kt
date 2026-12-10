package com.Tavmano2.Xaknoz.presentation.settings

import com.Tavmano2.Xaknoz.domain.model.AppSettings

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val confirmReset: Boolean = false,
    val wiped: Boolean = false
)
