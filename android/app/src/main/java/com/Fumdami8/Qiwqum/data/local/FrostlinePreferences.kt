package com.Fumdami8.Qiwqum.data.local

import android.content.Context
import android.content.SharedPreferences

class FrostlinePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readString(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun readFloat(key: String, fallback: Float): Float = prefs.getFloat(key, fallback)

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun writeFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun removeKeys(keys: List<String>) {
        val editor = prefs.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    companion object {
        private const val STORE = "frostline_store"

        const val KEY_JOURNAL = "journal_entries"
        const val KEY_TRIPS = "stats_trips"
        const val KEY_CASTS = "stats_casts"
        const val KEY_CATCHES = "stats_catches"
        const val KEY_PERFECT = "stats_perfect"
        const val KEY_BEST = "stats_best"
        const val KEY_XP = "stats_xp"
        const val KEY_SPOT_STATS = "stats_spots"
        const val KEY_BAIT_STATS = "stats_baits"
        const val KEY_ASSIST = "settings_assist"
        const val KEY_REDUCED_MOTION = "settings_reduced_motion"
        const val KEY_UNIT = "settings_unit"
        const val KEY_SPOT = "trip_spot"
        const val KEY_BAIT = "trip_bait"
        const val KEY_TRIP_INDEX = "trip_index"
        const val KEY_DAILY_DAY = "daily_day"
        const val KEY_DAILY_PLAYED = "daily_played"
        const val KEY_DAILY_BEST = "daily_best"
    }
}
