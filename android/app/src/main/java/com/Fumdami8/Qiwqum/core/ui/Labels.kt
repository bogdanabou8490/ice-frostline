package com.Fumdami8.Qiwqum.core.ui

import com.Fumdami8.Qiwqum.R
import com.Fumdami8.Qiwqum.domain.model.BaitId
import com.Fumdami8.Qiwqum.domain.model.MissReason
import com.Fumdami8.Qiwqum.domain.model.PressureCondition
import com.Fumdami8.Qiwqum.domain.model.Rank
import com.Fumdami8.Qiwqum.domain.model.SessionOutcome
import com.Fumdami8.Qiwqum.domain.model.SkyCondition
import com.Fumdami8.Qiwqum.domain.model.Species
import com.Fumdami8.Qiwqum.domain.model.SpotId
import com.Fumdami8.Qiwqum.domain.model.TempCondition
import com.Fumdami8.Qiwqum.domain.model.Tier
import com.Fumdami8.Qiwqum.domain.model.WeightUnit

object Labels {

    fun sprite(species: Species): Int = when (species) {
        Species.RIBBON_PERCH -> R.drawable.sprite_1
        Species.FROSTJAW_PIKE -> R.drawable.sprite_2
        Species.GLACIER_CHAR -> R.drawable.sprite_3
        Species.MOONSCALE_BURBOT -> R.drawable.sprite_4
    }

    val LURE_SPRITE: Int = R.drawable.sprite_5

    fun speciesName(species: Species): Int = when (species) {
        Species.RIBBON_PERCH -> R.string.species_perch
        Species.FROSTJAW_PIKE -> R.string.species_pike
        Species.GLACIER_CHAR -> R.string.species_char
        Species.MOONSCALE_BURBOT -> R.string.species_burbot
    }

    fun speciesBlurb(species: Species): Int = when (species) {
        Species.RIBBON_PERCH -> R.string.blurb_perch
        Species.FROSTJAW_PIKE -> R.string.blurb_pike
        Species.GLACIER_CHAR -> R.string.blurb_char
        Species.MOONSCALE_BURBOT -> R.string.blurb_burbot
    }

    fun tierName(tier: Tier): Int = when (tier) {
        Tier.SMALL -> R.string.tier_small
        Tier.KEEPER -> R.string.tier_keeper
        Tier.TROPHY -> R.string.tier_trophy
    }

    fun spotName(spot: SpotId): Int = when (spot) {
        SpotId.REED_SHALLOWS -> R.string.spot_reed
        SpotId.DEEP_CHANNEL -> R.string.spot_channel
        SpotId.ICE_SHELF_DROP -> R.string.spot_shelf
    }

    fun baitName(bait: BaitId): Int = when (bait) {
        BaitId.GLOW_JIG -> R.string.bait_glow
        BaitId.MINNOW_SPOON -> R.string.bait_minnow
        BaitId.WAXWORM_RIG -> R.string.bait_waxworm
        BaitId.DEEP_FLUTTER -> R.string.bait_flutter
    }

    fun tempName(temp: TempCondition): Int = when (temp) {
        TempCondition.FROSTBITE -> R.string.temp_frostbite
        TempCondition.CRISP -> R.string.temp_crisp
        TempCondition.MILD_THAW -> R.string.temp_thaw
    }

    fun tempRead(temp: TempCondition): Int = when (temp) {
        TempCondition.FROSTBITE -> R.string.temp_read_frostbite
        TempCondition.CRISP -> R.string.temp_read_crisp
        TempCondition.MILD_THAW -> R.string.temp_read_thaw
    }

    fun pressureName(pressure: PressureCondition): Int = when (pressure) {
        PressureCondition.RISING -> R.string.pressure_rising
        PressureCondition.STEADY -> R.string.pressure_steady
        PressureCondition.FALLING -> R.string.pressure_falling
    }

    fun pressureRead(pressure: PressureCondition): Int = when (pressure) {
        PressureCondition.RISING -> R.string.pressure_read_rising
        PressureCondition.STEADY -> R.string.pressure_read_steady
        PressureCondition.FALLING -> R.string.pressure_read_falling
    }

    fun skyName(sky: SkyCondition): Int = when (sky) {
        SkyCondition.CLEAR -> R.string.sky_clear
        SkyCondition.OVERCAST -> R.string.sky_overcast
        SkyCondition.SNOWFALL -> R.string.sky_snowfall
    }

    fun skyRead(sky: SkyCondition): Int = when (sky) {
        SkyCondition.CLEAR -> R.string.sky_read_clear
        SkyCondition.OVERCAST -> R.string.sky_read_overcast
        SkyCondition.SNOWFALL -> R.string.sky_read_snowfall
    }

    fun rankName(rank: Rank): Int = when (rank) {
        Rank.GREENHORN -> R.string.rank_greenhorn
        Rank.ICE_HAND -> R.string.rank_ice_hand
        Rank.LINE_READER -> R.string.rank_line_reader
        Rank.FROSTLINE_MASTER -> R.string.rank_master
    }

    fun missReason(reason: MissReason): Int = when (reason) {
        MissReason.LINE_SLIPPED -> R.string.miss_line_slipped
        MissReason.JERKED_TOO_EARLY -> R.string.miss_too_early
        MissReason.LURE_SPAT -> R.string.miss_lure_spat
        MissReason.LINE_PARTED -> R.string.miss_line_parted
    }

    fun outcome(outcome: SessionOutcome): Int = when (outcome) {
        SessionOutcome.TRIP_LOGGED -> R.string.outcome_trip_logged
        SessionOutcome.LINE_RUN_COLD -> R.string.outcome_line_cold
        SessionOutcome.DAYLIGHT_GONE -> R.string.outcome_daylight_gone
    }

    fun unitSuffix(unit: WeightUnit): Int = when (unit) {
        WeightUnit.KG -> R.string.unit_kg
        WeightUnit.LB -> R.string.unit_lb
    }

    fun weightFormat(unit: WeightUnit): Int = when (unit) {
        WeightUnit.KG -> R.string.weight_kg
        WeightUnit.LB -> R.string.weight_lb
    }
}
