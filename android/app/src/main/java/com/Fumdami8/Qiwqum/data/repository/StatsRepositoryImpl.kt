package com.Fumdami8.Qiwqum.data.repository

import com.Fumdami8.Qiwqum.data.local.FrostlinePreferences
import com.Fumdami8.Qiwqum.domain.model.AnglerStats
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.BaitStat
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.SpotStat
import com.Fumdami8.Qiwqum.domain.repository.StatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StatsRepositoryImpl(
    private val prefs: FrostlinePreferences
) : StatsRepository {

    private val state = MutableStateFlow(load())

    override val stats: StateFlow<AnglerStats> = state.asStateFlow()

    override fun save(stats: AnglerStats) {
        state.value = stats
        prefs.writeInt(FrostlinePreferences.KEY_TRIPS, stats.trips)
        prefs.writeInt(FrostlinePreferences.KEY_CASTS, stats.casts)
        prefs.writeInt(FrostlinePreferences.KEY_CATCHES, stats.catches)
        prefs.writeInt(FrostlinePreferences.KEY_PERFECT, stats.perfectHooks)
        prefs.writeFloat(FrostlinePreferences.KEY_BEST, stats.bestWeightKg)
        prefs.writeInt(FrostlinePreferences.KEY_XP, stats.xp)
        prefs.writeString(
            FrostlinePreferences.KEY_SPOT_STATS,
            stats.spotStats.joinToString(";") {
                it.spot.name + "|" + it.catches + "|" + it.bestWeightKg
            }
        )
        prefs.writeString(
            FrostlinePreferences.KEY_BAIT_STATS,
            stats.baitStats.joinToString(";") {
                it.bait.name + "|" + it.hooks + "|" + it.attempts
            }
        )
    }

    override fun clear() {
        prefs.removeKeys(
            listOf(
                FrostlinePreferences.KEY_TRIPS,
                FrostlinePreferences.KEY_CASTS,
                FrostlinePreferences.KEY_CATCHES,
                FrostlinePreferences.KEY_PERFECT,
                FrostlinePreferences.KEY_BEST,
                FrostlinePreferences.KEY_XP,
                FrostlinePreferences.KEY_SPOT_STATS,
                FrostlinePreferences.KEY_BAIT_STATS
            )
        )
        state.value = AnglerStats()
    }

    private fun load(): AnglerStats = AnglerStats(
        trips = prefs.readInt(FrostlinePreferences.KEY_TRIPS, 0),
        casts = prefs.readInt(FrostlinePreferences.KEY_CASTS, 0),
        catches = prefs.readInt(FrostlinePreferences.KEY_CATCHES, 0),
        perfectHooks = prefs.readInt(FrostlinePreferences.KEY_PERFECT, 0),
        bestWeightKg = prefs.readFloat(FrostlinePreferences.KEY_BEST, 0f),
        xp = prefs.readInt(FrostlinePreferences.KEY_XP, 0),
        spotStats = decodeSpots(prefs.readString(FrostlinePreferences.KEY_SPOT_STATS, "")),
        baitStats = decodeBaits(prefs.readString(FrostlinePreferences.KEY_BAIT_STATS, ""))
    )

    private fun decodeSpots(raw: String): List<SpotStat> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { chunk ->
            val parts = chunk.split("|")
            if (parts.size != 3) return@mapNotNull null
            val spot = SpotId.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            SpotStat(spot, parts[1].toIntOrNull() ?: 0, parts[2].toFloatOrNull() ?: 0f)
        }
    }

    private fun decodeBaits(raw: String): List<BaitStat> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { chunk ->
            val parts = chunk.split("|")
            if (parts.size != 3) return@mapNotNull null
            val bait = BaitId.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            BaitStat(bait, parts[1].toIntOrNull() ?: 0, parts[2].toIntOrNull() ?: 0)
        }
    }
}
