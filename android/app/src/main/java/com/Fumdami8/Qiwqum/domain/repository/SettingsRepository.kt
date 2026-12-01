package com.Fumdami8.Qiwqum.domain.repository

import com.Fumdami8.Qiwqum.domain.model.AppSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<AppSettings>

    fun save(settings: AppSettings)
}
