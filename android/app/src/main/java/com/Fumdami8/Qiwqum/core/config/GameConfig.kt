package com.Fumdami8.Qiwqum.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L

    const val CASTS_PER_SESSION = 5
    const val MAX_MISSES = 3
    const val DAILY_CASTS = 3
    const val DAILY_MAX_MISSES = 2

    const val IDLE_BACKSTOP_MS = 75000L
    const val STRIKE_WINDOW_MS = 1600L
    const val DEEP_RUN_WINDOW_MS = 1400L
    const val DESCENT_MS = 600L
    const val RESOLVE_MS = 1200L
    const val TICK_MS = 16L

    const val BITE_WAIT_MIN_MS = 1200L
    const val BITE_WAIT_MAX_MS = 3200L
    const val COLD_HOLE_FACTOR = 1.6f
    const val COLD_HOLE_THRESHOLD = 40

    const val BAND_BASE = 0.11f
    const val BAND_PER_MATCH = 0.04f
    const val BAND_ASSIST = 0.05f
    const val BAND_HOT_HAND = 0.04f
    const val BAND_MIN = 0.08f
    const val BAND_MAX = 0.26f
    const val CORE_HALF = 0.035f
    const val DEEP_RUN_BAND_FIRST = 0.09f
    const val DEEP_RUN_BAND_SECOND = 0.07f
    const val BAND_EDGE_MARGIN = 0.08f
    const val SWEEP_PERIOD_MIN_MS = 800L
    const val SOLVABILITY_ATTEMPTS = 20

    const val HEAT_START = 100
    const val HEAT_PER_CAST = 20
    const val HEAT_PER_CATCH = 15

    const val PERFECT_WEIGHT_BONUS = 1.5f
    const val HOT_HAND_WEIGHT_BONUS = 1.25f
    const val HOT_HAND_STREAK = 2
    const val TROPHY_RATIO = 1.6f
    const val KEEPER_RATIO = 1.0f

    const val XP_SMALL = 10
    const val XP_KEEPER = 25
    const val XP_TROPHY = 60
    const val XP_PERFECT = 15
    const val XP_DEEP_RUN = 10

    const val SEED_CAST_PRIME = 104729L
    const val SEED_TRIP_PRIME = 7919L

    const val LB_PER_KG = 2.2046f
}
