package com.Fumdami8.Qiwqum.domain.model

enum class Rank(val threshold: Int) {
    GREENHORN(0),
    ICE_HAND(150),
    LINE_READER(400),
    FROSTLINE_MASTER(900);

    companion object {
        fun forXp(xp: Int): Rank = entries.last { xp >= it.threshold }

        fun next(rank: Rank): Rank? = entries.getOrNull(rank.ordinal + 1)
    }
}
