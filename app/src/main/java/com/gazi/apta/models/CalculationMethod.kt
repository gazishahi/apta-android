package com.gazi.apta.models

import com.batoulapps.adhan.CalculationMethod as AdhanMethod
import com.batoulapps.adhan.CalculationParameters

enum class CalculationMethod(val displayName: String) {
    MUSLIM_WORLD_LEAGUE("Muslim World League"),
    EGYPTIAN("Egyptian General Authority"),
    KARACHI("University of Islamic Sciences, Karachi"),
    UMM_AL_QURA("Umm al-Qura University, Makkah"),
    DUBAI("Dubai"),
    MOON_SIGHTING_COMMITTEE("Moonsighting Committee"),
    ISNA("Islamic Society of North America"),
    KUWAIT("Kuwait"),
    QATAR("Qatar"),
    SINGAPORE("Singapore"),
    TURKEY("Turkey"),
    TEHRAN("Institute of Geophysics, University of Tehran"),
    OTHER("Other");

    /** Returns base CalculationParameters for this method. */
    fun toParameters(): CalculationParameters = when (this) {
        MUSLIM_WORLD_LEAGUE     -> AdhanMethod.MUSLIM_WORLD_LEAGUE.parameters
        EGYPTIAN                -> AdhanMethod.EGYPTIAN.parameters
        KARACHI                 -> AdhanMethod.KARACHI.parameters
        UMM_AL_QURA             -> AdhanMethod.UMM_AL_QURA.parameters
        DUBAI                   -> AdhanMethod.DUBAI.parameters
        MOON_SIGHTING_COMMITTEE -> AdhanMethod.MOON_SIGHTING_COMMITTEE.parameters
        ISNA                    -> AdhanMethod.NORTH_AMERICA.parameters
        KUWAIT                  -> AdhanMethod.KUWAIT.parameters
        QATAR                   -> AdhanMethod.QATAR.parameters
        SINGAPORE               -> AdhanMethod.SINGAPORE.parameters
        // TURKEY and TEHRAN aren't in adhan 1.x; fall back to MWL which is geographically closest
        TURKEY                  -> AdhanMethod.MUSLIM_WORLD_LEAGUE.parameters
        TEHRAN                  -> AdhanMethod.MUSLIM_WORLD_LEAGUE.parameters
        // OTHER: caller must set fajrAngle / ishaAngle after this call
        OTHER                   -> CalculationParameters(18.0, 17.0)
    }
}

fun suggestedCalculationMethod(): CalculationMethod {
    val country = java.util.Locale.getDefault().country.uppercase()
    return when (country) {
        "US", "CA"                           -> CalculationMethod.ISNA
        "EG"                                 -> CalculationMethod.EGYPTIAN
        "SA", "YE", "BH", "OM"              -> CalculationMethod.UMM_AL_QURA
        "AE"                                 -> CalculationMethod.DUBAI
        "PK", "IN", "BD", "AF"              -> CalculationMethod.KARACHI
        "KW"                                 -> CalculationMethod.KUWAIT
        "QA"                                 -> CalculationMethod.QATAR
        "SG", "MY", "ID"                     -> CalculationMethod.SINGAPORE
        "TR"                                 -> CalculationMethod.TURKEY
        "IR"                                 -> CalculationMethod.TEHRAN
        "GB", "IE", "NO", "SE", "FI", "DK" -> CalculationMethod.MOON_SIGHTING_COMMITTEE
        else                                 -> CalculationMethod.MUSLIM_WORLD_LEAGUE
    }
}
