package com.poswal.noor.core.model

import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class City(
    val id: String,
    val name: String,
    val nameHi: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String
)

/** Built-in city choice for use without location permission. Coordinates are approximate (docs/UNTESTED.md). */
object Cities {
    private const val INDIA = "Asia/Kolkata"

    val all: List<City> = listOf(
        City("delhi", "New Delhi", "नई दिल्ली", "IN", 28.61, 77.21, INDIA),
        City("mumbai", "Mumbai", "मुंबई", "IN", 19.08, 72.88, INDIA),
        City("kolkata", "Kolkata", "कोलकाता", "IN", 22.57, 88.36, INDIA),
        City("chennai", "Chennai", "चेन्नई", "IN", 13.08, 80.27, INDIA),
        City("hyderabad", "Hyderabad", "हैदराबाद", "IN", 17.39, 78.49, INDIA),
        City("bengaluru", "Bengaluru", "बेंगलुरु", "IN", 12.97, 77.59, INDIA),
        City("ahmedabad", "Ahmedabad", "अहमदाबाद", "IN", 23.02, 72.57, INDIA),
        City("pune", "Pune", "पुणे", "IN", 18.52, 73.86, INDIA),
        City("surat", "Surat", "सूरत", "IN", 21.17, 72.83, INDIA),
        City("jaipur", "Jaipur", "जयपुर", "IN", 26.91, 75.79, INDIA),
        City("jodhpur", "Jodhpur", "जोधपुर", "IN", 26.24, 73.02, INDIA),
        City("lucknow", "Lucknow", "लखनऊ", "IN", 26.85, 80.95, INDIA),
        City("kanpur", "Kanpur", "कानपुर", "IN", 26.45, 80.33, INDIA),
        City("patna", "Patna", "पटना", "IN", 25.59, 85.14, INDIA),
        City("bhopal", "Bhopal", "भोपाल", "IN", 23.26, 77.41, INDIA),
        City("indore", "Indore", "इंदौर", "IN", 22.72, 75.86, INDIA),
        City("nagpur", "Nagpur", "नागपुर", "IN", 21.15, 79.09, INDIA),
        City("srinagar", "Srinagar", "श्रीनगर", "IN", 34.08, 74.80, INDIA),
        City("karachi", "Karachi", "कराची", "PK", 24.86, 67.01, "Asia/Karachi"),
        City("lahore", "Lahore", "लाहौर", "PK", 31.55, 74.34, "Asia/Karachi"),
        City("dhaka", "Dhaka", "ढाका", "BD", 23.81, 90.41, "Asia/Dhaka"),
        City("makkah", "Makkah", "मक्का", "SA", 21.42, 39.83, "Asia/Riyadh"),
        City("madinah", "Madinah", "मदीना", "SA", 24.47, 39.61, "Asia/Riyadh"),
        City("riyadh", "Riyadh", "रियाद", "SA", 24.71, 46.68, "Asia/Riyadh"),
        City("dubai", "Dubai", "दुबई", "AE", 25.20, 55.27, "Asia/Dubai"),
        City("doha", "Doha", "दोहा", "QA", 25.29, 51.53, "Asia/Qatar"),
        City("cairo", "Cairo", "काहिरा", "EG", 30.04, 31.24, "Africa/Cairo"),
        City("istanbul", "Istanbul", "इस्तांबुल", "TR", 41.01, 28.98, "Europe/Istanbul"),
        City("london", "London", "लंदन", "GB", 51.51, -0.13, "Europe/London"),
        City("newyork", "New York", "न्यूयॉर्क", "US", 40.71, -74.01, "America/New_York"),
        City("toronto", "Toronto", "टोरंटो", "CA", 43.65, -79.38, "America/Toronto"),
        City("jakarta", "Jakarta", "जकार्ता", "ID", -6.21, 106.85, "Asia/Jakarta"),
        City("kualalumpur", "Kuala Lumpur", "कुआलालंपुर", "MY", 3.14, 101.69, "Asia/Kuala_Lumpur")
    )

    fun byId(id: String?): City? = all.firstOrNull { it.id == id }

    fun search(query: String): List<City> {
        val wanted = query.trim().lowercase(Locale.ROOT)
        return all.filter { wanted.isEmpty() || it.name.lowercase(Locale.ROOT).contains(wanted) || it.nameHi.contains(wanted) }
    }

    /** The closest listed city within [maxKm], used only to suggest a calculation method. */
    fun nearest(latitude: Double, longitude: Double, maxKm: Double = 500.0): City? =
        all.map { it to distanceKm(latitude, longitude, it.latitude, it.longitude) }
            .minByOrNull { it.second }
            ?.takeIf { it.second <= maxKm }
            ?.first

    private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val h = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * 6371.0 * asin(min(1.0, sqrt(h)))
    }
}
