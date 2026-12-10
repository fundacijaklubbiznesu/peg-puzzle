package com.Tavmano2.Xaknoz.data.repository

import com.Tavmano2.Xaknoz.data.local.PreferencesStore
import com.Tavmano2.Xaknoz.domain.model.MissionId
import com.Tavmano2.Xaknoz.domain.model.Progress
import com.Tavmano2.Xaknoz.domain.model.SkinId
import com.Tavmano2.Xaknoz.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val store: PreferencesStore) : ProgressRepository {

    override fun load(): Progress = Progress(
        unlockedStages = store.readInt(KEY_UNLOCKED, 1).coerceAtLeast(1),
        chips = store.readInt(KEY_CHIPS, 0),
        boltsByStage = decodeBolts(store.readString(KEY_BOLTS, "")),
        ownedSkins = decodeSkins(store.readString(KEY_OWNED, SkinId.PLASMA.name)),
        equippedSkin = decodeSkin(store.readString(KEY_EQUIPPED, SkinId.PLASMA.name)),
        chipsCollected = store.readInt(KEY_CHIPS_TOTAL, 0),
        cleanWirings = store.readInt(KEY_CLEAN, 0),
        wallBounces = store.readInt(KEY_BOUNCES, 0),
        fullMarks = store.readInt(KEY_FULL_MARKS, 0),
        claimedMissions = decodeMissions(store.readString(KEY_CLAIMED, ""))
    )

    override fun save(progress: Progress) {
        store.writeInt(KEY_UNLOCKED, progress.unlockedStages)
        store.writeInt(KEY_CHIPS, progress.chips)
        store.writeString(KEY_BOLTS, encodeBolts(progress.boltsByStage))
        store.writeString(KEY_OWNED, progress.ownedSkins.joinToString(SEP) { it.name })
        store.writeString(KEY_EQUIPPED, progress.equippedSkin.name)
        store.writeInt(KEY_CHIPS_TOTAL, progress.chipsCollected)
        store.writeInt(KEY_CLEAN, progress.cleanWirings)
        store.writeInt(KEY_BOUNCES, progress.wallBounces)
        store.writeInt(KEY_FULL_MARKS, progress.fullMarks)
        store.writeString(KEY_CLAIMED, progress.claimedMissions.joinToString(SEP) { it.name })
    }

    override fun wipe() {
        store.clearKeys(
            listOf(
                KEY_UNLOCKED, KEY_CHIPS, KEY_BOLTS, KEY_OWNED, KEY_EQUIPPED,
                KEY_CHIPS_TOTAL, KEY_CLEAN, KEY_BOUNCES, KEY_FULL_MARKS, KEY_CLAIMED
            )
        )
    }

    private fun encodeBolts(map: Map<Int, Int>): String =
        map.entries.joinToString(SEP) { entry -> entry.key.toString() + PAIR + entry.value.toString() }

    private fun decodeBolts(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        val result = LinkedHashMap<Int, Int>()
        raw.split(SEP).forEach { chunk ->
            val parts = chunk.split(PAIR)
            if (parts.size == 2) {
                val key = parts[0].toIntOrNull()
                val value = parts[1].toIntOrNull()
                if (key != null && value != null) result[key] = value
            }
        }
        return result
    }

    private fun decodeSkins(raw: String): Set<SkinId> {
        val set = raw.split(SEP).mapNotNull { token -> runCatching { SkinId.valueOf(token) }.getOrNull() }
        return if (set.isEmpty()) setOf(SkinId.PLASMA) else set.toSet()
    }

    private fun decodeSkin(raw: String): SkinId = runCatching { SkinId.valueOf(raw) }.getOrDefault(SkinId.PLASMA)

    private fun decodeMissions(raw: String): Set<MissionId> {
        if (raw.isBlank()) return emptySet()
        return raw.split(SEP).mapNotNull { token -> runCatching { MissionId.valueOf(token) }.getOrNull() }.toSet()
    }

    private companion object {
        const val SEP = ","
        const val PAIR = ":"
        const val KEY_UNLOCKED = "unlocked_stages"
        const val KEY_CHIPS = "chip_wallet"
        const val KEY_BOLTS = "bolts_by_stage"
        const val KEY_OWNED = "owned_skins"
        const val KEY_EQUIPPED = "equipped_skin"
        const val KEY_CHIPS_TOTAL = "chips_collected"
        const val KEY_CLEAN = "clean_wirings"
        const val KEY_BOUNCES = "wall_bounces"
        const val KEY_FULL_MARKS = "full_marks"
        const val KEY_CLAIMED = "claimed_missions"
    }
}
