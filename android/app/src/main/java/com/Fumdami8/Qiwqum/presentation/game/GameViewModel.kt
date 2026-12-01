package com.Fumdami8.Qiwqum.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fumdami8.Qiwqum.core.config.GameConfig
import com.Fumdami8.Qiwqum.core.di.SessionHandoff
import com.Fumdami8.Qiwqum.data.sample.SampleData
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.CastSetup
import com.Fumdami8.Qiwqum.domain.model.CatchRecord
import com.Fumdami8.Qiwqum.domain.model.HookQuality
import com.Fumdami8.Qiwqum.domain.model.JournalEntry
import com.Fumdami8.Qiwqum.domain.model.MissReason
import com.Fumdami8.Qiwqum.domain.model.SessionOutcome
import com.Fumdami8.Qiwqum.domain.model.SessionResult
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.SpotStat
import com.Fumdami8.Qiwqum.domain.model.SkyCondition
import com.Fumdami8.Qiwqum.domain.model.TempCondition
import com.Fumdami8.Qiwqum.domain.model.PressureCondition
import com.Fumdami8.Qiwqum.domain.model.BaitStat
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.domain.model.Weather
import com.Fumdami8.Qiwqum.domain.repository.DailyRepository
import com.Fumdami8.Qiwqum.domain.repository.JournalRepository
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import com.Fumdami8.Qiwqum.domain.repository.StatsRepository
import com.Fumdami8.Qiwqum.domain.repository.TripRepository
import com.Fumdami8.Qiwqum.domain.usecase.AwardXpUseCase
import com.Fumdami8.Qiwqum.domain.usecase.EvaluateHookUseCase
import com.Fumdami8.Qiwqum.domain.usecase.FormatWeightUseCase
import com.Fumdami8.Qiwqum.domain.usecase.GenerateCastUseCase
import com.Fumdami8.Qiwqum.domain.usecase.ResolveBaitMatchUseCase
import com.Fumdami8.Qiwqum.domain.usecase.RollCatchUseCase
import com.Fumdami8.Qiwqum.domain.usecase.RollWeatherUseCase
import com.Fumdami8.Qiwqum.domain.usecase.UpdateJournalUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val trips: TripRepository,
    private val stats: StatsRepository,
    private val journal: JournalRepository,
    private val settings: SettingsRepository,
    private val dailyStore: DailyRepository,
    private val handoff: SessionHandoff,
    private val rollWeather: RollWeatherUseCase,
    private val resolveBaitMatch: ResolveBaitMatchUseCase,
    private val generateCast: GenerateCastUseCase,
    private val evaluateHook: EvaluateHookUseCase,
    private val rollCatch: RollCatchUseCase,
    private val awardXp: AwardXpUseCase,
    private val updateJournal: UpdateJournalUseCase,
    private val formatWeight: FormatWeightUseCase
) : ViewModel() {

    private val uiState = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = uiState.asStateFlow()

    private val finishChannel = Channel<Long>(Channel.BUFFERED)
    val sessionFinished: Flow<Long> = finishChannel.receiveAsFlow()

    private var loopJob: Job? = null
    private var activeSession = -1L
    private var phaseElapsed = 0L
    private var idleElapsed = 0L
    private var setup: CastSetup? = null
    private var pendingRecord: CatchRecord? = null
    private var weather: Weather = Weather(
        TempCondition.FROSTBITE,
        PressureCondition.STEADY,
        SkyCondition.OVERCAST
    )
    private var matchScore = 0
    private var tripIndex = 0
    private var catches = mutableListOf<CatchRecord>()
    private var perfectHooks = 0
    private var deepRunsLanded = 0
    private var rng = Random(1L)
    private var finished = false

    fun beginSession(sessionId: Long, daily: Boolean) {
        if (activeSession == sessionId && !finished) {
            resume()
            return
        }
        activeSession = sessionId
        finished = false
        phaseElapsed = 0L
        idleElapsed = 0L
        setup = null
        pendingRecord = null
        catches = mutableListOf()
        perfectHooks = 0
        deepRunsLanded = 0

        val plan = trips.plan.value
        tripIndex = plan.tripIndex
        val baseSeed = if (daily) {
            dailyStore.currentDayIndex().toLong() * GameConfig.SEED_TRIP_PRIME
        } else {
            (tripIndex + 1).toLong() * GameConfig.SEED_TRIP_PRIME
        }
        rng = Random(baseSeed)
        weather = rollWeather(rng)
        val spot = if (daily) SpotId.entries[(baseSeed % 3L).toInt()] else plan.spot
        val bait = if (daily) BaitId.entries[(baseSeed % 4L).toInt()] else plan.bait
        matchScore = resolveBaitMatch(bait, weather)
        val depth = SampleData.spots.first { it.id == spot }.depthMeters

        uiState.value = GameUiState(
            daily = daily,
            totalCasts = if (daily) GameConfig.DAILY_CASTS else GameConfig.CASTS_PER_SESSION,
            maxMisses = if (daily) GameConfig.DAILY_MAX_MISSES else GameConfig.MAX_MISSES,
            unit = settings.settings.value.unit,
            spot = spot,
            bait = bait,
            depthMeters = depth,
            sessionWeight = formatWeight(0f, settings.settings.value.unit)
        )
        startLoop()
    }

    fun pause() {
        uiState.value = uiState.value.copy(paused = true)
        loopJob?.cancel()
        loopJob = null
    }

    fun resume() {
        uiState.value = uiState.value.copy(paused = false)
        startLoop()
    }

    private fun startLoop() {
        if (loopJob != null || finished) return
        loopJob = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                tick()
            }
        }
    }

    private fun tick() {
        if (finished || uiState.value.paused) return
        idleElapsed += GameConfig.TICK_MS
        if (idleElapsed >= GameConfig.IDLE_BACKSTOP_MS) {
            finishSession(SessionOutcome.DAYLIGHT_GONE)
            return
        }
        phaseElapsed += GameConfig.TICK_MS
        when (uiState.value.phase) {
            GamePhase.DESCENDING -> advanceDescent()
            GamePhase.WAITING -> advanceWait()
            GamePhase.STRIKE -> advanceStrike()
            GamePhase.DEEP_RUN -> advanceDeepRun()
            GamePhase.RESOLVE -> advanceResolve()
            GamePhase.IDLE -> Unit
        }
    }

    private fun advanceDescent() {
        val progress = (phaseElapsed.toFloat() / GameConfig.DESCENT_MS.toFloat()).coerceIn(0f, 1f)
        uiState.value = uiState.value.copy(lureProgress = progress)
        if (phaseElapsed >= GameConfig.DESCENT_MS) {
            phaseElapsed = 0L
            uiState.value = uiState.value.copy(phase = GamePhase.WAITING, lureProgress = 1f)
        }
    }

    private fun advanceWait() {
        val current = setup ?: return
        if (phaseElapsed >= current.biteWaitMs) {
            phaseElapsed = 0L
            uiState.value = uiState.value.copy(
                phase = GamePhase.STRIKE,
                activeSpecies = current.species,
                fishFromRight = current.fromRight,
                fishRevealed = false,
                rodTwitch = true,
                bandCenter = current.bandCenter,
                bandHalf = current.bandHalf,
                coreHalf = current.coreHalf,
                marker = 0f
            )
        }
    }

    private fun advanceStrike() {
        val current = setup ?: return
        uiState.value = uiState.value.copy(marker = sweep(current.sweepPeriodMs))
        if (phaseElapsed >= GameConfig.STRIKE_WINDOW_MS) {
            registerMiss(MissReason.LURE_SPAT)
        }
    }

    private fun advanceDeepRun() {
        val current = setup ?: return
        uiState.value = uiState.value.copy(marker = sweep(current.sweepPeriodMs * 3L / 4L))
        if (phaseElapsed >= GameConfig.DEEP_RUN_WINDOW_MS) {
            pendingRecord = null
            registerMiss(MissReason.LINE_PARTED)
        }
    }

    private fun advanceResolve() {
        if (phaseElapsed >= GameConfig.RESOLVE_MS) {
            nextCast()
        }
    }

    private fun sweep(periodMs: Long): Float {
        val safePeriod = if (periodMs <= 0L) 1000L else periodMs
        val phase = (phaseElapsed % safePeriod).toFloat() / safePeriod.toFloat()
        return if (phase <= 0.5f) phase * 2f else 2f - phase * 2f
    }

    fun onAction() {
        val current = uiState.value
        if (current.paused || finished) return
        idleElapsed = 0L
        when (current.phase) {
            GamePhase.IDLE -> dropLine()
            GamePhase.WAITING -> registerMiss(MissReason.JERKED_TOO_EARLY)
            GamePhase.STRIKE -> resolveHook()
            GamePhase.DEEP_RUN -> resolveDeepRun()
            else -> Unit
        }
    }

    fun onMoveHole() {
        val current = uiState.value
        if (!current.moveHoleEnabled || finished) return
        idleElapsed = 0L
        phaseElapsed = 0L
        setup = null
        pendingRecord = null
        uiState.value = current.copy(
            castsResolved = current.castsResolved + 1,
            holeHeat = GameConfig.HEAT_START,
            phase = GamePhase.IDLE,
            activeSpecies = null,
            fishRevealed = false,
            rodTwitch = false,
            lureProgress = 0f,
            resultCard = null
        )
    }

    private fun dropLine() {
        val current = uiState.value
        val seed = (tripIndex + 1).toLong() * GameConfig.SEED_TRIP_PRIME xor
            (current.castsResolved + 1).toLong() * GameConfig.SEED_CAST_PRIME
        val appSettings = settings.settings.value
        val cast = generateCast(
            seed = seed,
            spot = current.spot,
            bait = current.bait,
            matchScore = matchScore,
            strikeAssist = appSettings.strikeAssist,
            hotHand = current.streak >= GameConfig.HOT_HAND_STREAK,
            holeHeat = current.holeHeat
        )
        setup = cast
        phaseElapsed = 0L
        uiState.value = current.copy(
            phase = GamePhase.DESCENDING,
            lureProgress = 0f,
            marker = 0f,
            bandCenter = cast.bandCenter,
            bandHalf = cast.bandHalf,
            coreHalf = cast.coreHalf,
            activeSpecies = null,
            fishRevealed = false,
            rodTwitch = false,
            resultCard = null,
            deepRunStep = 0
        )
    }

    private fun resolveHook() {
        val current = uiState.value
        val cast = setup ?: return
        val quality = evaluateHook(current.marker, cast.bandCenter, cast.bandHalf, cast.coreHalf)
        if (quality == HookQuality.MISSED) {
            registerMiss(MissReason.LINE_SLIPPED)
            return
        }
        val perfect = quality == HookQuality.PERFECT
        val record = rollCatch(
            random = rng,
            species = cast.species,
            bait = current.bait,
            matchScore = matchScore,
            perfect = perfect,
            hotHand = current.streak >= GameConfig.HOT_HAND_STREAK,
            holeHeat = current.holeHeat
        )
        if (record.tier == Tier.TROPHY) {
            pendingRecord = record
            phaseElapsed = 0L
            uiState.value = current.copy(
                phase = GamePhase.DEEP_RUN,
                deepRunStep = 1,
                fishRevealed = true,
                bandHalf = GameConfig.DEEP_RUN_BAND_FIRST,
                bandCenter = 0.2f + rng.nextFloat() * 0.6f,
                marker = 0f
            )
            return
        }
        landCatch(record)
    }

    private fun resolveDeepRun() {
        val current = uiState.value
        val quality = evaluateHook(
            current.marker,
            current.bandCenter,
            current.bandHalf,
            current.coreHalf
        )
        if (quality == HookQuality.MISSED) {
            pendingRecord = null
            registerMiss(MissReason.LINE_PARTED)
            return
        }
        if (current.deepRunStep == 1) {
            phaseElapsed = 0L
            uiState.value = current.copy(
                deepRunStep = 2,
                bandHalf = GameConfig.DEEP_RUN_BAND_SECOND,
                bandCenter = 0.2f + rng.nextFloat() * 0.6f,
                marker = 0f
            )
            return
        }
        val record = pendingRecord
        pendingRecord = null
        deepRunsLanded += 1
        if (record != null) landCatch(record)
    }

    private fun landCatch(record: CatchRecord) {
        val current = uiState.value
        catches.add(record)
        if (record.perfect) perfectHooks += 1
        val streak = if (record.perfect) current.streak + 1 else 0
        val heat = (current.holeHeat - GameConfig.HEAT_PER_CAST + GameConfig.HEAT_PER_CATCH)
            .coerceIn(0, GameConfig.HEAT_START)
        val unit = settings.settings.value.unit
        val total = catches.fold(0f) { acc, item -> acc + item.weightKg }
        phaseElapsed = 0L
        uiState.value = current.copy(
            phase = GamePhase.RESOLVE,
            streak = streak,
            holeHeat = heat,
            fishRevealed = true,
            rodTwitch = false,
            sessionWeight = formatWeight(total, unit),
            unit = unit,
            resultCard = ResultCard(
                landed = true,
                species = record.species,
                tier = record.tier,
                weight = formatWeight(record.weightKg, unit),
                perfect = record.perfect
            )
        )
    }

    private fun registerMiss(reason: MissReason) {
        val current = uiState.value
        val heat = (current.holeHeat - GameConfig.HEAT_PER_CAST).coerceIn(0, GameConfig.HEAT_START)
        phaseElapsed = 0L
        uiState.value = current.copy(
            phase = GamePhase.RESOLVE,
            misses = current.misses + 1,
            streak = 0,
            holeHeat = heat,
            fishRevealed = false,
            rodTwitch = false,
            deepRunStep = 0,
            resultCard = ResultCard(landed = false, missReason = reason)
        )
    }

    private fun nextCast() {
        val current = uiState.value
        val resolved = current.castsResolved + 1
        setup = null
        phaseElapsed = 0L
        when {
            current.misses >= current.maxMisses -> {
                uiState.value = current.copy(castsResolved = resolved)
                finishSession(SessionOutcome.LINE_RUN_COLD)
            }

            resolved >= current.totalCasts -> {
                uiState.value = current.copy(castsResolved = resolved)
                finishSession(SessionOutcome.TRIP_LOGGED)
            }

            else -> uiState.value = current.copy(
                castsResolved = resolved,
                phase = GamePhase.IDLE,
                resultCard = null,
                activeSpecies = null,
                fishRevealed = false,
                lureProgress = 0f,
                marker = 0f,
                deepRunStep = 0
            )
        }
    }

    private fun finishSession(outcome: SessionOutcome) {
        if (finished) return
        finished = true
        loopJob?.cancel()
        loopJob = null
        val current = uiState.value
        val xp = awardXp(catches, deepRunsLanded)
        val previousStats = stats.stats.value
        val newEntries = mutableListOf<JournalEntry>()
        var entries = journal.entries.value
        catches.forEach { record ->
            val outcomePair = updateJournal(entries, record)
            entries = outcomePair.first
            outcomePair.second?.let { newEntries.add(it) }
        }
        journal.save(entries)

        val total = catches.fold(0f) { acc, item -> acc + item.weightKg }
        val best = catches.maxOfOrNull { it.weightKg } ?: 0f
        stats.save(
            previousStats.copy(
                trips = previousStats.trips + 1,
                casts = previousStats.casts + current.castsResolved,
                catches = previousStats.catches + catches.size,
                perfectHooks = previousStats.perfectHooks + perfectHooks,
                bestWeightKg = maxOf(previousStats.bestWeightKg, best),
                xp = previousStats.xp + xp,
                spotStats = mergeSpot(previousStats.spotStats, current.spot, catches.size, best),
                baitStats = mergeBait(
                    previousStats.baitStats,
                    current.bait,
                    catches.size,
                    current.castsResolved
                )
            )
        )
        if (current.daily) {
            dailyStore.record(total)
        } else {
            trips.advanceTrip()
        }
        handoff.publish(
            SessionResult(
                sessionId = activeSession,
                daily = current.daily,
                outcome = outcome,
                spot = current.spot,
                bait = current.bait,
                catches = catches.toList(),
                perfectHooks = perfectHooks,
                misses = current.misses,
                castsResolved = current.castsResolved,
                xpAwarded = xp,
                xpBefore = previousStats.xp,
                newEntries = newEntries.toList()
            )
        )
        viewModelScope.launch { finishChannel.send(activeSession) }
    }

    private fun mergeSpot(
        existing: List<SpotStat>,
        spot: SpotId,
        landed: Int,
        best: Float
    ): List<SpotStat> {
        val found = existing.firstOrNull { it.spot == spot }
        if (found == null) return existing + SpotStat(spot, landed, best)
        return existing.map {
            if (it.spot == spot) {
                it.copy(catches = it.catches + landed, bestWeightKg = maxOf(it.bestWeightKg, best))
            } else {
                it
            }
        }
    }

    private fun mergeBait(
        existing: List<BaitStat>,
        bait: BaitId,
        hooks: Int,
        attempts: Int
    ): List<BaitStat> {
        val found = existing.firstOrNull { it.bait == bait }
        if (found == null) return existing + BaitStat(bait, hooks, attempts)
        return existing.map {
            if (it.bait == bait) {
                it.copy(hooks = it.hooks + hooks, attempts = it.attempts + attempts)
            } else {
                it
            }
        }
    }

    override fun onCleared() {
        loopJob?.cancel()
        loopJob = null
        super.onCleared()
    }
}
