package com.Tavmano2.Xaknoz.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Tavmano2.Xaknoz.data.sample.SampleData
import com.Tavmano2.Xaknoz.domain.model.Progress
import com.Tavmano2.Xaknoz.domain.model.SkinId
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CollectionViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState(catalog = SampleData.SKIN_CATALOG))
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            publish(progress)
        }
    }

    fun unlock(id: SkinId) {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            val skin = SampleData.skinFor(id)
            if (progress.ownedSkins.contains(id) || progress.chips < skin.price) return@launch
            val updated = progress.copy(
                chips = progress.chips - skin.price,
                ownedSkins = progress.ownedSkins + id,
                equippedSkin = id
            )
            withContext(Dispatchers.IO) { progressRepository.save(updated) }
            publish(updated)
        }
    }

    fun equip(id: SkinId) {
        viewModelScope.launch {
            val progress = withContext(Dispatchers.IO) { progressRepository.load() }
            if (!progress.ownedSkins.contains(id)) return@launch
            val updated = progress.copy(equippedSkin = id)
            withContext(Dispatchers.IO) { progressRepository.save(updated) }
            publish(updated)
        }
    }

    private fun publish(progress: Progress) {
        _state.value = CollectionUiState(
            chips = progress.chips,
            catalog = SampleData.SKIN_CATALOG,
            owned = progress.ownedSkins,
            equipped = progress.equippedSkin
        )
    }
}
