package com.arc.app.service

import com.arc.app.domain.ThemePreference
import com.arc.app.domain.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import kotlin.math.roundToInt

enum class LiveAmbientEffect {
    NONE,
    SPRING_PETALS,
    SUMMER_FIREFLIES,
    MONSOON_RAIN,
    AUTUMN_LEAVES,
    WINTER_SNOW
}

enum class LiveSeason(val label: String, val emoji: String) {
    SPRING("Spring", "🌸"),
    SUMMER("Summer", "☀️"),
    MONSOON("Monsoon", "🌧️"),
    AUTUMN("Autumn", "🍂"),
    WINTER("Winter", "❄️")
}

data class LiveWeatherSnapshot(
    val cityDisplay: String,
    val latitude: Double,
    val longitude: Double,
    val weatherCode: Int,
    val tempC: Float,
    val updatedAtMillis: Long
)

object LiveWeatherService {
    private const val REFRESH_INTERVAL_MS = 45L * 60L * 1000L
    private const val STALE_WEATHER_MAX_AGE_MS = 6L * 60L * 60L * 1000L

    fun isRainingWmo(code: Int): Boolean =
        code in 51..67 || code in 80..82 || code in 95..99

    fun isThunderstormWmo(code: Int): Boolean =
        code in 95..99

    fun isSnowingWmo(code: Int): Boolean =
        code in 71..77 || code in 85..86

    fun hasFreshWeather(settings: UserSettings, nowMs: Long = System.currentTimeMillis()): Boolean =
        settings.liveWeatherCode >= 0 &&
            settings.liveWeatherUpdatedMillis > 0L &&
            (nowMs - settings.liveWeatherUpdatedMillis) <= STALE_WEATHER_MAX_AGE_MS

    fun detectSeason(date: LocalDate = LocalDate.now(), latitude: Double = Double.NaN): LiveSeason {
        val m = date.monthValue
        val d = date.dayOfMonth
        val southern = !latitude.isNaN() && latitude < -5.0
        if (southern) {
            return when (m) {
                9, 10, 11 -> LiveSeason.SPRING
                12, 1, 2 -> LiveSeason.SUMMER
                3, 4, 5 -> LiveSeason.AUTUMN
                else -> LiveSeason.WINTER
            }
        }
        val monsoonBelt = !latitude.isNaN() && latitude in 5.0..34.0
        return when {
            m == 12 || m == 1 || (m == 2 && d < 15) -> LiveSeason.WINTER
            (m == 2 && d >= 15) || m == 3 || m == 4 -> LiveSeason.SPRING
            m == 5 || m == 6 -> LiveSeason.SUMMER
            m in 7..9 && monsoonBelt -> LiveSeason.MONSOON
            m == 7 || m == 8 -> LiveSeason.SUMMER
            else -> LiveSeason.AUTUMN
        }
    }

    fun resolveAmbientEffect(
        settings: UserSettings,
        hour: Int,
        date: LocalDate = LocalDate.now()
    ): LiveAmbientEffect {
        return when (settings.theme) {
            ThemePreference.CHRISTMAS_NOEL -> LiveAmbientEffect.WINTER_SNOW
            ThemePreference.MONSOON_RAIN -> LiveAmbientEffect.MONSOON_RAIN
            ThemePreference.AUTUMN_STUDY -> LiveAmbientEffect.AUTUMN_LEAVES
            ThemePreference.SPRING_BLOSSOM -> LiveAmbientEffect.SPRING_PETALS
            ThemePreference.LIVING_SKY -> {
                val fresh = hasFreshWeather(settings)
                val code = if (fresh) settings.liveWeatherCode else -1
                when {
                    isRainingWmo(code) -> LiveAmbientEffect.MONSOON_RAIN
                    isSnowingWmo(code) -> LiveAmbientEffect.WINTER_SNOW
                    else -> when (detectSeason(date, settings.liveCityLat)) {
                        LiveSeason.SPRING -> LiveAmbientEffect.SPRING_PETALS
                        LiveSeason.SUMMER -> if (hour >= 19 || hour < 5) LiveAmbientEffect.SUMMER_FIREFLIES else LiveAmbientEffect.NONE
                        LiveSeason.MONSOON -> LiveAmbientEffect.MONSOON_RAIN
                        LiveSeason.AUTUMN -> LiveAmbientEffect.AUTUMN_LEAVES
                        LiveSeason.WINTER -> LiveAmbientEffect.WINTER_SNOW
                    }
                }
            }
            else -> LiveAmbientEffect.NONE
        }
    }

    fun statusBadgeForToday(
        settings: UserSettings,
        date: LocalDate = LocalDate.now()
    ): String? {
        if (settings.theme != ThemePreference.LIVING_SKY) return null
        val season = detectSeason(date, settings.liveCityLat)
        val fresh = hasFreshWeather(settings)
        val code = if (fresh) settings.liveWeatherCode else -1
        val tempPart = if (fresh && !settings.liveTempC.isNaN()) " · ${settings.liveTempC.roundToInt()}°C" else ""
        val cityPart = if (settings.liveCityName.isNotBlank()) " · ${settings.liveCityName}" else ""
        return when {
            isThunderstormWmo(code) -> "⛈️ Storm$tempPart$cityPart"
            isRainingWmo(code) -> "🌧️ Raining$tempPart$cityPart"
            isSnowingWmo(code) -> "🌨️ Snowing$tempPart$cityPart"
            else -> "${season.emoji} ${season.label}$tempPart$cityPart"
        }
    }

    /**
     * Geocodes a city name once via Open-Meteo HTTPS API (no API key, no GPS permission)
     * and fetches its current weather snapshot.
     */
    suspend fun geocodeAndFetchWeather(cityQuery: String): Result<LiveWeatherSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = cityQuery.trim()
            require(clean.length in 2..80) { "Enter a valid city name" }
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val geoJson = httpGetJson("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json")
            val results = geoJson.optJSONArray("results")
            if (results == null || results.length() == 0) {
                throw IllegalArgumentException("City '$clean' not found — try a nearby major city")
            }
            val first = results.getJSONObject(0)
            val name = first.optString("name", clean).take(48)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            fetchWeatherForCoords(name, lat, lon)
        }
    }

    /**
     * Refreshes weather strictly ONLY when Live Theme is active and a city has been chosen.
     */
    suspend fun refreshIfDue(settings: UserSettings, force: Boolean = false): LiveWeatherSnapshot? = withContext(Dispatchers.IO) {
        if (settings.theme != ThemePreference.LIVING_SKY) return@withContext null
        if (settings.liveCityName.isBlank() || settings.liveCityLat.isNaN() || settings.liveCityLon.isNaN()) {
            return@withContext null
        }
        val now = System.currentTimeMillis()
        if (!force && settings.liveWeatherUpdatedMillis > 0L && (now - settings.liveWeatherUpdatedMillis) < REFRESH_INTERVAL_MS) {
            return@withContext null
        }
        runCatching {
            fetchWeatherForCoords(settings.liveCityName, settings.liveCityLat, settings.liveCityLon)
        }.getOrNull()
    }

    private fun fetchWeatherForCoords(cityDisplay: String, lat: Double, lon: Double): LiveWeatherSnapshot {
        val wxUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code"
        val wxJson = httpGetJson(wxUrl)
        val cur = wxJson.getJSONObject("current")
        val temp = cur.optDouble("temperature_2m", Double.NaN).toFloat()
        val code = cur.optInt("weather_code", 0)
        return LiveWeatherSnapshot(
            cityDisplay = cityDisplay,
            latitude = lat,
            longitude = lon,
            weatherCode = code,
            tempC = temp,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    private fun httpGetJson(httpsUrl: String): JSONObject {
        val url = URL(httpsUrl)
        require(url.protocol.equals("https", ignoreCase = true)) { "HTTPS required" }
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "GTask-LiveTheme/2.19")
        }
        return try {
            val status = conn.responseCode
            if (status !in 200..299) throw IllegalStateException("Weather service HTTP $status")
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            JSONObject(body)
        } finally {
            conn.disconnect()
        }
    }
}
