package com.Fumdami8.Qiwqum.core.di

import android.content.Context
import com.Fumdami8.Qiwqum.data.local.FrostlinePreferences
import com.Fumdami8.Qiwqum.data.repository.DailyRepositoryImpl
import com.Fumdami8.Qiwqum.data.repository.JournalRepositoryImpl
import com.Fumdami8.Qiwqum.data.repository.SettingsRepositoryImpl
import com.Fumdami8.Qiwqum.data.repository.StatsRepositoryImpl
import com.Fumdami8.Qiwqum.data.repository.TripRepositoryImpl
import com.Fumdami8.Qiwqum.data.sample.SampleData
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

object ServiceLocator {

    private var started = false

    lateinit var journal: JournalRepository
        private set

    lateinit var stats: StatsRepository
        private set

    lateinit var settings: SettingsRepository
        private set

    lateinit var trips: TripRepository
        private set

    lateinit var daily: DailyRepository
        private set

    lateinit var handoff: SessionHandoff
        private set

    lateinit var rollWeather: RollWeatherUseCase
        private set

    lateinit var resolveBaitMatch: ResolveBaitMatchUseCase
        private set

    lateinit var generateCast: GenerateCastUseCase
        private set

    lateinit var evaluateHook: EvaluateHookUseCase
        private set

    lateinit var rollCatch: RollCatchUseCase
        private set

    lateinit var awardXp: AwardXpUseCase
        private set

    lateinit var updateJournal: UpdateJournalUseCase
        private set

    lateinit var formatWeight: FormatWeightUseCase
        private set

    lateinit var factory: AppViewModelFactory
        private set

    fun start(context: Context) {
        if (started) return
        val prefs = FrostlinePreferences(context)
        journal = JournalRepositoryImpl(prefs)
        stats = StatsRepositoryImpl(prefs)
        settings = SettingsRepositoryImpl(prefs)
        trips = TripRepositoryImpl(prefs)
        daily = DailyRepositoryImpl(prefs)
        handoff = SessionHandoff()
        rollWeather = RollWeatherUseCase()
        resolveBaitMatch = ResolveBaitMatchUseCase(SampleData.baits)
        generateCast = GenerateCastUseCase(
            SampleData.spots,
            SampleData.baits,
            SampleData.speciesProfiles
        )
        evaluateHook = EvaluateHookUseCase()
        rollCatch = RollCatchUseCase(SampleData.speciesProfiles, SampleData.baits)
        awardXp = AwardXpUseCase()
        updateJournal = UpdateJournalUseCase()
        formatWeight = FormatWeightUseCase()
        factory = AppViewModelFactory()
        started = true
    }
}
