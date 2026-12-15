package com.poswal.noor.core.prayer

import java.util.Locale

/** A starting suggestion only; the user can always change it. UNVERIFIED (docs/UNTESTED.md). */
object MethodDefaults {
    fun forCountry(isoCode: String): Method = when (isoCode.uppercase(Locale.ROOT)) {
        "IN", "PK", "BD", "AF" -> Method.KARACHI
        "SA" -> Method.UMM_AL_QURA
        "EG" -> Method.EGYPTIAN
        "US", "CA" -> Method.NORTH_AMERICA
        else -> Method.MUSLIM_WORLD_LEAGUE
    }
}
