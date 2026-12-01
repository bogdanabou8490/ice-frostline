package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.BaitProfile
import com.Fumdami8.Qiwqum.domain.model.Weather

class ResolveBaitMatchUseCase(private val profiles: List<BaitProfile>) {
    operator fun invoke(bait: BaitId, weather: Weather): Int {
        val profile = profiles.first { it.id == bait }
        var score = 0
        if (profile.temps.contains(weather.temp)) score++
        if (profile.pressures.contains(weather.pressure)) score++
        if (profile.skies.contains(weather.sky)) score++
        return score.coerceAtMost(2)
    }
}
