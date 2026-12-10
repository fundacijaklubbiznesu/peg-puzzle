package com.Tavmano2.Xaknoz.domain.repository

import com.Tavmano2.Xaknoz.domain.model.AppSettings

interface SettingsRepository {
    fun load(): AppSettings
    fun save(settings: AppSettings)
}
