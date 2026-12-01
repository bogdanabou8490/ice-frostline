package com.Fumdami8.Qiwqum.data.repository

import com.Fumdami8.Qiwqum.data.local.FrostlinePreferences
import com.Fumdami8.Qiwqum.domain.model.AppSettings
import com.Fumdami8.Qiwqum.domain.model.WeightUnit
import com.Fumdami8.Qiwqum.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val prefs: FrostlinePreferences
) : SettingsRepository {

    private val state = MutableStateFlow(
        AppSettings(
            strikeAssist = prefs.readBoolean(FrostlinePreferences.KEY_ASSIST, false),
            reducedMotion = prefs.readBoolean(FrostlinePreferences.KEY_REDUCED_MOTION, false),
            unit = WeightUnit.entries.firstOrNull {
                it.name == prefs.readString(FrostlinePreferences.KEY_UNIT, WeightUnit.KG.name)
            } ?: WeightUnit.KG
        )
    )

    override val settings: StateFlow<AppSettings> = state.asStateFlow()

    override fun save(settings: AppSettings) {
        state.value = settings
        prefs.writeBoolean(FrostlinePreferences.KEY_ASSIST, settings.strikeAssist)
        prefs.writeBoolean(FrostlinePreferences.KEY_REDUCED_MOTION, settings.reducedMotion)
        prefs.writeString(FrostlinePreferences.KEY_UNIT, settings.unit.name)
    }
}
