package com.Tavmano2.Xaknoz.domain.model

enum class SkinId {
    PLASMA,
    AMBER,
    FROST,
    VOLT,
    EMBER,
    VOID
}

data class Skin(
    val id: SkinId,
    val price: Int,
    val tint: Long,
    val trail: Long
)
