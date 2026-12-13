package com.example.engine

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.abs

data class BirthCityRecord(
    val city: String,
    val stateOrCountry: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String
) {
    val displayLabel: String get() = "$city, $stateOrCountry"
}

data class ResolvedBirthGeo(
    val cityDisplay: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val utcOffsetMinutes: Int,
    val formattedOffset: String
)

object CityDatabase {
    val cities: List<BirthCityRecord> = listOf(
        BirthCityRecord("Ahmedabad", "Gujarat, India", 23.0225, 72.5714, "Asia/Kolkata"),
        BirthCityRecord("Surat", "Gujarat, India", 21.1702, 72.8311, "Asia/Kolkata"),
        BirthCityRecord("Vadodara", "Gujarat, India", 22.3072, 73.1812, "Asia/Kolkata"),
        BirthCityRecord("Rajkot", "Gujarat, India", 22.3039, 70.8022, "Asia/Kolkata"),
        BirthCityRecord("Bhavnagar", "Gujarat, India", 21.7645, 72.1519, "Asia/Kolkata"),
        BirthCityRecord("Jamnagar", "Gujarat, India", 22.4707, 70.0577, "Asia/Kolkata"),
        BirthCityRecord("Gandhinagar", "Gujarat, India", 23.2156, 72.6369, "Asia/Kolkata"),
        BirthCityRecord("Anand", "Gujarat, India", 22.5645, 72.9289, "Asia/Kolkata"),
        BirthCityRecord("Mehsana", "Gujarat, India", 23.5880, 72.3693, "Asia/Kolkata"),
        BirthCityRecord("Junagadh", "Gujarat, India", 21.5222, 70.4579, "Asia/Kolkata"),
        BirthCityRecord("Mumbai", "Maharashtra, India", 19.0760, 72.8777, "Asia/Kolkata"),
        BirthCityRecord("Pune", "Maharashtra, India", 18.5204, 73.8567, "Asia/Kolkata"),
        BirthCityRecord("Nagpur", "Maharashtra, India", 21.1458, 79.0882, "Asia/Kolkata"),
        BirthCityRecord("Nashik", "Maharashtra, India", 19.9975, 73.7898, "Asia/Kolkata"),
        BirthCityRecord("Thane", "Maharashtra, India", 19.2183, 72.9781, "Asia/Kolkata"),
        BirthCityRecord("New Delhi", "Delhi, India", 28.6139, 77.2090, "Asia/Kolkata"),
        BirthCityRecord("Bengaluru", "Karnataka, India", 12.9716, 77.5946, "Asia/Kolkata"),
        BirthCityRecord("Mysuru", "Karnataka, India", 12.2958, 76.6394, "Asia/Kolkata"),
        BirthCityRecord("Hyderabad", "Telangana, India", 17.3850, 78.4867, "Asia/Kolkata"),
        BirthCityRecord("Chennai", "Tamil Nadu, India", 13.0827, 80.2707, "Asia/Kolkata"),
        BirthCityRecord("Coimbatore", "Tamil Nadu, India", 11.0168, 76.9558, "Asia/Kolkata"),
        BirthCityRecord("Madurai", "Tamil Nadu, India", 9.9252, 78.1198, "Asia/Kolkata"),
        BirthCityRecord("Kolkata", "West Bengal, India", 22.5726, 88.3639, "Asia/Kolkata"),
        BirthCityRecord("Jaipur", "Rajasthan, India", 26.9124, 75.7873, "Asia/Kolkata"),
        BirthCityRecord("Udaipur", "Rajasthan, India", 24.5854, 73.7125, "Asia/Kolkata"),
        BirthCityRecord("Jodhpur", "Rajasthan, India", 26.2389, 73.0243, "Asia/Kolkata"),
        BirthCityRecord("Kota", "Rajasthan, India", 25.2138, 75.8648, "Asia/Kolkata"),
        BirthCityRecord("Indore", "Madhya Pradesh, India", 22.7196, 75.8577, "Asia/Kolkata"),
        BirthCityRecord("Bhopal", "Madhya Pradesh, India", 23.2599, 77.4126, "Asia/Kolkata"),
        BirthCityRecord("Ujjain", "Madhya Pradesh, India", 23.1765, 75.7885, "Asia/Kolkata"),
        BirthCityRecord("Gwalior", "Madhya Pradesh, India", 26.2183, 78.1828, "Asia/Kolkata"),
        BirthCityRecord("Lucknow", "Uttar Pradesh, India", 26.8467, 80.9462, "Asia/Kolkata"),
        BirthCityRecord("Varanasi", "Uttar Pradesh, India", 25.3176, 82.9739, "Asia/Kolkata"),
        BirthCityRecord("Kanpur", "Uttar Pradesh, India", 26.4499, 80.3319, "Asia/Kolkata"),
        BirthCityRecord("Agra", "Uttar Pradesh, India", 27.1767, 78.0081, "Asia/Kolkata"),
        BirthCityRecord("Prayagraj", "Uttar Pradesh, India", 25.4358, 81.8463, "Asia/Kolkata"),
        BirthCityRecord("Noida", "Uttar Pradesh, India", 28.5355, 77.3910, "Asia/Kolkata"),
        BirthCityRecord("Chandigarh", "Chandigarh, India", 30.7333, 76.7794, "Asia/Kolkata"),
        BirthCityRecord("Amritsar", "Punjab, India", 31.6340, 74.8723, "Asia/Kolkata"),
        BirthCityRecord("Ludhiana", "Punjab, India", 30.9010, 75.8573, "Asia/Kolkata"),
        BirthCityRecord("Gurugram", "Haryana, India", 28.4595, 77.0266, "Asia/Kolkata"),
        BirthCityRecord("Dehradun", "Uttarakhand, India", 30.3165, 78.0322, "Asia/Kolkata"),
        BirthCityRecord("Haridwar", "Uttarakhand, India", 29.9457, 78.1642, "Asia/Kolkata"),
        BirthCityRecord("Patna", "Bihar, India", 25.5941, 85.1376, "Asia/Kolkata"),
        BirthCityRecord("Ranchi", "Jharkhand, India", 23.3441, 85.3096, "Asia/Kolkata"),
        BirthCityRecord("Bhubaneswar", "Odisha, India", 20.2961, 85.8245, "Asia/Kolkata"),
        BirthCityRecord("Kochi", "Kerala, India", 9.9312, 76.2673, "Asia/Kolkata"),
        BirthCityRecord("Thiruvananthapuram", "Kerala, India", 8.5241, 76.9366, "Asia/Kolkata"),
        BirthCityRecord("Visakhapatnam", "Andhra Pradesh, India", 17.6868, 83.2185, "Asia/Kolkata"),
        BirthCityRecord("Vijayawada", "Andhra Pradesh, India", 16.5062, 80.6480, "Asia/Kolkata"),
        BirthCityRecord("Guwahati", "Assam, India", 26.1445, 91.7362, "Asia/Kolkata"),
        BirthCityRecord("Panaji", "Goa, India", 15.4909, 73.8278, "Asia/Kolkata"),
        BirthCityRecord("Raipur", "Chhattisgarh, India", 21.2514, 81.6296, "Asia/Kolkata"),
        BirthCityRecord("Shimla", "Himachal Pradesh, India", 31.1048, 77.1734, "Asia/Kolkata"),
        BirthCityRecord("Srinagar", "Jammu & Kashmir, India", 34.0837, 74.7973, "Asia/Kolkata"),
        BirthCityRecord("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        BirthCityRecord("Abu Dhabi", "UAE", 24.4539, 54.3773, "Asia/Dubai"),
        BirthCityRecord("Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        BirthCityRecord("London", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
        BirthCityRecord("New York", "USA", 40.7128, -74.0060, "America/New_York"),
        BirthCityRecord("San Francisco", "USA", 37.7749, -122.4194, "America/Los_Angeles"),
        BirthCityRecord("Chicago", "USA", 41.8781, -87.6298, "America/Chicago"),
        BirthCityRecord("Houston", "USA", 29.7604, -95.3698, "America/Chicago"),
        BirthCityRecord("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        BirthCityRecord("Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        BirthCityRecord("Melbourne", "Australia", -37.8136, 144.9631, "Australia/Melbourne"),
        BirthCityRecord("Nairobi", "Kenya", -1.2921, 36.8219, "Africa/Nairobi"),
        BirthCityRecord("Kathmandu", "Nepal", 27.7172, 85.3240, "Asia/Kathmandu")
    )

    fun search(query: String): List<BirthCityRecord> {
        val q = query.trim()
        if (q.isEmpty()) return cities.take(12)
        return cities.filter {
            it.city.contains(q, ignoreCase = true) ||
                it.stateOrCountry.contains(q, ignoreCase = true)
        }.take(10)
    }

    fun findBestMatch(query: String): BirthCityRecord {
        val q = query.trim()
        return cities.firstOrNull {
            it.displayLabel.equals(q, ignoreCase = true) || it.city.equals(q, ignoreCase = true)
        } ?: cities.firstOrNull {
            q.isNotBlank() && (it.city.contains(q, ignoreCase = true) || q.contains(it.city, ignoreCase = true))
        } ?: cities.first()
    }

    /**
     * Resolves geographic coordinates and the exact historical UTC offset for the given birth date
     * and birth time using Android's IANA TZDB TimeZone rules (handles historical DST / IST offsets).
     */
    fun resolveHistoricalGeo(
        cityQuery: String,
        birthDate: String,
        birthTime: String
    ): ResolvedBirthGeo {
        val record = findBestMatch(cityQuery)
        val (year, month, day) = parseDateParts(birthDate)
        val (hour, minute) = parseTimeParts(birthTime)

        val tz = TimeZone.getTimeZone(record.timezoneId)
        val cal = GregorianCalendar(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offsetMillis = tz.getOffset(cal.timeInMillis)
        val offsetMinutes = offsetMillis / 60_000
        return ResolvedBirthGeo(
            cityDisplay = record.displayLabel,
            latitude = record.latitude,
            longitude = record.longitude,
            timezoneId = record.timezoneId,
            utcOffsetMinutes = offsetMinutes,
            formattedOffset = formatUtcOffset(offsetMinutes)
        )
    }

    fun formatUtcOffset(offsetMinutes: Int): String {
        val sign = if (offsetMinutes >= 0) "+" else "-"
        val absMin = abs(offsetMinutes)
        val h = absMin / 60
        val m = absMin % 60
        return "UTC$sign%02d:%02d".format(h, m)
    }

    fun parseDateParts(birthDate: String): Triple<Int, Int, Int> {
        val parts = birthDate.trim().split("-", "/", ".")
        val y = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(1920, 2035) ?: 1992
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: 5
        val d = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 31) ?: 14
        return Triple(y, m, d)
    }

    fun parseTimeParts(birthTime: String): Pair<Int, Int> {
        val parts = birthTime.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
        return Pair(h, m)
    }
}
