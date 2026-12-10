package com.Tavmano2.Xaknoz.data.repository

import com.Tavmano2.Xaknoz.data.local.PreferencesStore
import com.Tavmano2.Xaknoz.domain.model.AppSettings
import com.Tavmano2.Xaknoz.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    override fun load(): AppSettings = AppSettings(
        pathPreview = store.readBoolean(KEY_PREVIEW, true),
        fastDrop = store.readBoolean(KEY_FAST, false),
        highContrast = store.readBoolean(KEY_CONTRAST, false)
    )

    override fun save(settings: AppSettings) {
        store.writeBoolean(KEY_PREVIEW, settings.pathPreview)
        store.writeBoolean(KEY_FAST, settings.fastDrop)
        store.writeBoolean(KEY_CONTRAST, settings.highContrast)
    }

    private companion object {
        const val KEY_PREVIEW = "setting_path_preview"
        const val KEY_FAST = "setting_fast_drop"
        const val KEY_CONTRAST = "setting_high_contrast"
    }
}
