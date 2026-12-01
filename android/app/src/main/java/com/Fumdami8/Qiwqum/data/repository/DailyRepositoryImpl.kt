package com.Fumdami8.Qiwqum.data.repository

import com.Fumdami8.Qiwqum.data.local.FrostlinePreferences
import com.Fumdami8.Qiwqum.domain.model.DailyState
import com.Fumdami8.Qiwqum.domain.repository.DailyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DailyRepositoryImpl(
    private val prefs: FrostlinePreferences
) : DailyRepository {

    private val holder = MutableStateFlow(load())

    override val state: StateFlow<DailyState> = holder.asStateFlow()

    override fun currentDayIndex(): Int = (System.currentTimeMillis() / DAY_MS).toInt()

    override fun record(weightKg: Float) {
        val day = currentDayIndex()
        val previous = holder.value
        val best = if (previous.dayIndex == day) maxOf(previous.bestWeightKg, weightKg) else weightKg
        val next = DailyState(day, true, best)
        holder.value = next
        prefs.writeInt(FrostlinePreferences.KEY_DAILY_DAY, next.dayIndex)
        prefs.writeBoolean(FrostlinePreferences.KEY_DAILY_PLAYED, true)
        prefs.writeFloat(FrostlinePreferences.KEY_DAILY_BEST, next.bestWeightKg)
    }

    private fun load(): DailyState {
        val storedDay = prefs.readInt(FrostlinePreferences.KEY_DAILY_DAY, -1)
        val today = (System.currentTimeMillis() / DAY_MS).toInt()
        if (storedDay != today) return DailyState(today, false, 0f)
        return DailyState(
            dayIndex = storedDay,
            played = prefs.readBoolean(FrostlinePreferences.KEY_DAILY_PLAYED, false),
            bestWeightKg = prefs.readFloat(FrostlinePreferences.KEY_DAILY_BEST, 0f)
        )
    }

    companion object {
        private const val DAY_MS = 86400000L
    }
}
