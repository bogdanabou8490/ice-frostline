package com.Fumdami8.Qiwqum.domain.usecase

import com.Fumdami8.Qiwqum.domain.model.PressureCondition
import com.Fumdami8.Qiwqum.domain.model.SkyCondition
import com.Fumdami8.Qiwqum.domain.model.TempCondition
import com.Fumdami8.Qiwqum.domain.model.Weather
import kotlin.random.Random

class RollWeatherUseCase {
    operator fun invoke(random: Random): Weather = Weather(
        temp = TempCondition.entries[random.nextInt(TempCondition.entries.size)],
        pressure = PressureCondition.entries[random.nextInt(PressureCondition.entries.size)],
        sky = SkyCondition.entries[random.nextInt(SkyCondition.entries.size)]
    )
}
