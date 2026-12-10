package com.Tavmano2.Xaknoz.domain.repository

import com.Tavmano2.Xaknoz.domain.model.Progress

interface ProgressRepository {
    fun load(): Progress
    fun save(progress: Progress)
    fun wipe()
}
