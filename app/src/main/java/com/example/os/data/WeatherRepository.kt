package com.example.os.data

import com.example.os.model.WeatherForecastDay
import com.example.os.model.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

data class WeatherCityPreset(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val fallbackTempC: Int,
    val fallbackCondition: String
)

object WeatherRepository {

    val cities = listOf(
        WeatherCityPreset("Seattle", 47.6062, -122.3321, 13, "Partly Cloudy"),
        WeatherCityPreset("Espoo", 60.2055, 24.6559, 4, "Crisp Breeze"),
        WeatherCityPreset("San Francisco", 37.7749, -122.4194, 17, "Coastal Sun"),
        WeatherCityPreset("New York", 40.7128, -74.0060, 11, "Clear Sky"),
        WeatherCityPreset("London", 51.5072, -0.1276, 10, "Light Rain"),
        WeatherCityPreset("Tokyo", 35.6762, 139.6503, 16, "Mostly Clear")
    )

    fun fallbackSnapshot(cityName: String): WeatherSnapshot {
        val preset = cities.firstOrNull { it.name.equals(cityName, ignoreCase = true) } ?: cities.first()
        return WeatherSnapshot(
            city = preset.name,
            tempC = preset.fallbackTempC,
            condition = preset.fallbackCondition,
            highC = preset.fallbackTempC + 3,
            lowC = preset.fallbackTempC - 4,
            humidityPercent = 64,
            windKmh = 14,
            forecast = listOf(
                WeatherForecastDay("Thu", preset.fallbackCondition, preset.fallbackTempC + 2, preset.fallbackTempC - 3),
                WeatherForecastDay("Fri", "Mostly Sunny", preset.fallbackTempC + 4, preset.fallbackTempC - 2),
                WeatherForecastDay("Sat", "Showers", preset.fallbackTempC + 1, preset.fallbackTempC - 4),
                WeatherForecastDay("Sun", "Clear", preset.fallbackTempC + 3, preset.fallbackTempC - 3)
            )
        )
    }

    suspend fun fetchWeather(cityName: String): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        val preset = cities.firstOrNull { it.name.equals(cityName, ignoreCase = true) } ?: cities.first()
        runCatching {
            val endpoint = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${preset.latitude}&longitude=${preset.longitude}" +
                "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
                "&timezone=auto&forecast_days=5"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
            }
            try {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val daily = root.getJSONObject("daily")

                val tempC = current.getDouble("temperature_2m").roundToInt()
                val humidity = current.optInt("relative_humidity_2m", 60)
                val wind = current.optDouble("wind_speed_10m", 12.0).roundToInt()
                val code = current.optInt("weather_code", 1)

                val dates = daily.getJSONArray("time")
                val codes = daily.getJSONArray("weather_code")
                val maxs = daily.getJSONArray("temperature_2m_max")
                val mins = daily.getJSONArray("temperature_2m_min")

                val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val dayFmt = SimpleDateFormat("EEE", Locale.US)

                val forecastList = buildList {
                    for (i in 1 until minOf(dates.length(), 5)) {
                        val parsedDay = runCatching {
                            val d = inputFmt.parse(dates.getString(i))
                            if (d != null) dayFmt.format(d) else "Day $i"
                        }.getOrDefault("Day $i")
                        add(
                            WeatherForecastDay(
                                day = parsedDay,
                                condition = describeWmoCode(codes.optInt(i, 1)),
                                highC = maxs.optDouble(i, tempC + 2.0).roundToInt(),
                                lowC = mins.optDouble(i, tempC - 3.0).roundToInt()
                            )
                        )
                    }
                }

                WeatherSnapshot(
                    city = preset.name,
                    tempC = tempC,
                    condition = describeWmoCode(code),
                    highC = maxs.optDouble(0, tempC + 3.0).roundToInt(),
                    lowC = mins.optDouble(0, tempC - 3.0).roundToInt(),
                    humidityPercent = humidity,
                    windKmh = wind,
                    forecast = forecastList.ifEmpty { fallbackSnapshot(preset.name).forecast }
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun describeWmoCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1 -> "Mainly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Partly Cloudy"
    }
}
