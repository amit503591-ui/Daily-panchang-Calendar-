package com.example.data.model

import java.time.Instant
import java.time.ZoneId

data class GlobalCityEntry(
    val city: CityLocation,
    val zoneId: String
)

/**
 * Extended worldwide city catalog with real ZoneId entries for accurate Daylight Saving Time (DST)
 * offset resolution, plus validated custom GPS coordinate builder.
 */
object GlobalCitiesCatalog {

    val WORLD_CITIES: List<GlobalCityEntry> = listOf(
        GlobalCityEntry(CityLocation("Varanasi", "Uttar Pradesh, IN", 25.3176, 82.9739, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("New Delhi", "Delhi, IN", 28.6139, 77.2090, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Ayodhya", "Uttar Pradesh, IN", 26.7922, 82.1998, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Ujjain", "Madhya Pradesh, IN", 23.1765, 75.7885, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Haridwar", "Uttarakhand, IN", 29.9457, 78.1642, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Mathura", "Uttar Pradesh, IN", 27.4924, 77.6737, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Mumbai", "Maharashtra, IN", 19.0760, 72.8777, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Pune", "Maharashtra, IN", 18.5204, 73.8567, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Ahmedabad", "Gujarat, IN", 23.0225, 72.5714, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Jaipur", "Rajasthan, IN", 26.9124, 75.7873, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Lucknow", "Uttar Pradesh, IN", 26.8467, 80.9462, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Patna", "Bihar, IN", 25.5941, 85.1376, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Kolkata", "West Bengal, IN", 22.5726, 88.3639, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Bhubaneswar", "Odisha, IN", 20.2961, 85.8245, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Guwahati", "Assam, IN", 26.1445, 91.7362, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Bengaluru", "Karnataka, IN", 12.9716, 77.5946, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Hyderabad", "Telangana, IN", 17.3850, 78.4867, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Chennai", "Tamil Nadu, IN", 13.0827, 80.2707, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Kochi", "Kerala, IN", 9.9312, 76.2673, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Tirupati", "Andhra Pradesh, IN", 13.6288, 79.4192, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Madurai", "Tamil Nadu, IN", 9.9252, 78.1198, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Amritsar", "Punjab, IN", 31.6340, 74.8723, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Srinagar", "Jammu & Kashmir, IN", 34.0837, 74.7973, 5.5), "Asia/Kolkata"),
        GlobalCityEntry(CityLocation("Kathmandu", "Nepal", 27.7172, 85.3240, 5.75), "Asia/Kathmandu"),
        GlobalCityEntry(CityLocation("Colombo", "Sri Lanka", 6.9271, 79.8612, 5.5), "Asia/Colombo"),
        GlobalCityEntry(CityLocation("Dubai", "UAE", 25.2048, 55.2708, 4.0), "Asia/Dubai"),
        GlobalCityEntry(CityLocation("Singapore", "Singapore", 1.3521, 103.8198, 8.0), "Asia/Singapore"),
        GlobalCityEntry(CityLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0), "Asia/Kuala_Lumpur"),
        GlobalCityEntry(CityLocation("Tokyo", "Japan", 35.6762, 139.6503, 9.0), "Asia/Tokyo"),
        GlobalCityEntry(CityLocation("Sydney", "Australia", -33.8688, 151.2093, 10.0), "Australia/Sydney"),
        GlobalCityEntry(CityLocation("Melbourne", "Australia", -37.8136, 144.9631, 10.0), "Australia/Melbourne"),
        GlobalCityEntry(CityLocation("Auckland", "New Zealand", -36.8509, 174.7645, 12.0), "Pacific/Auckland"),
        GlobalCityEntry(CityLocation("London", "United Kingdom", 51.5072, -0.1276, 0.0), "Europe/London"),
        GlobalCityEntry(CityLocation("Frankfurt", "Germany", 50.1109, 8.6821, 1.0), "Europe/Berlin"),
        GlobalCityEntry(CityLocation("Paris", "France", 48.8566, 2.3522, 1.0), "Europe/Paris"),
        GlobalCityEntry(CityLocation("Amsterdam", "Netherlands", 52.3676, 4.9041, 1.0), "Europe/Amsterdam"),
        GlobalCityEntry(CityLocation("Port Louis", "Mauritius", -20.1609, 57.5012, 4.0), "Indian/Mauritius"),
        GlobalCityEntry(CityLocation("Johannesburg", "South Africa", -26.2041, 28.0473, 2.0), "Africa/Johannesburg"),
        GlobalCityEntry(CityLocation("New York", "United States", 40.7128, -74.0060, -5.0), "America/New_York"),
        GlobalCityEntry(CityLocation("New Jersey (Edison)", "United States", 40.5187, -74.4121, -5.0), "America/New_York"),
        GlobalCityEntry(CityLocation("Chicago", "United States", 41.8781, -87.6298, -6.0), "America/Chicago"),
        GlobalCityEntry(CityLocation("Dallas", "United States", 32.7767, -96.7970, -6.0), "America/Chicago"),
        GlobalCityEntry(CityLocation("San Francisco", "United States", 37.7749, -122.4194, -8.0), "America/Los_Angeles"),
        GlobalCityEntry(CityLocation("Seattle", "United States", 47.6062, -122.3321, -8.0), "America/Los_Angeles"),
        GlobalCityEntry(CityLocation("Toronto", "Canada", 43.6532, -79.3832, -5.0), "America/Toronto"),
        GlobalCityEntry(CityLocation("Vancouver", "Canada", 49.2827, -123.1207, -8.0), "America/Vancouver")
    )

    /** Resolves DST-aware UTC offset hours using the device's IANA time zone rules. */
    fun withCurrentDstOffset(entry: GlobalCityEntry, instant: Instant = Instant.now()): CityLocation {
        val offsetHours = runCatching {
            ZoneId.of(entry.zoneId).rules.getOffset(instant).totalSeconds / 3600.0
        }.getOrDefault(entry.city.timezoneOffsetHours)
        return entry.city.copy(timezoneOffsetHours = offsetHours)
    }

    /** Safely creates a custom CityLocation with strict coordinate bounds. */
    fun buildCustomCity(
        name: String,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Double
    ): Result<CityLocation> = runCatching {
        val cleanName = name.trim().take(60)
        require(cleanName.isNotEmpty()) { "Enter a city name." }
        require(latitude in -66.0..66.0) { "Latitude must be between -66° and +66°." }
        require(longitude in -180.0..180.0) { "Longitude must be between -180° and +180°." }
        require(utcOffsetHours in -12.0..14.0) { "UTC offset must be between -12 and +14." }
        CityLocation(cleanName, "Custom Coordinates", latitude, longitude, utcOffsetHours)
    }
}
