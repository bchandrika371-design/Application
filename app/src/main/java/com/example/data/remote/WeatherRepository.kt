package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

data class IndianCity(
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double
)

data class DailyRainForecast(
    val dateIso: String,
    val precipitationMm: Double,
    val maxTempC: Double,
    val isRainy: Boolean,
    val summary: String
)

data class WeatherStatus(
    val cityName: String,
    val temperatureC: Double,
    val humidityPercent: Int,
    val precipitationMm: Double,
    val isRainingLive: Boolean,
    val isRainOverrideActive: Boolean,
    val weatherSummary: String,
    val dailyForecasts: List<DailyRainForecast>,
    val isLiveFromApi: Boolean,
    val errorNote: String? = null
) {
    val shouldSkipOutdoorWatering: Boolean
        get() = isRainingLive || isRainOverrideActive
}

class WeatherRepository {

    private val api: OpenMeteoApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    suspend fun fetchWeather(
        cityName: String,
        latitude: Double,
        longitude: Double,
        rainOverrideDemo: Boolean
    ): WeatherStatus = withContext(Dispatchers.IO) {
        try {
            val response = api.getForecast(latitude = latitude, longitude = longitude)
            val current = response.current
            val daily = response.daily

            val rainMm = (current?.rain ?: 0.0).coerceAtLeast(current?.precipitation ?: 0.0)
            val code = current?.weatherCode ?: 0
            val isRainingNow = rainMm >= 0.4 || isRainWeatherCode(code)

            val forecasts = buildList {
                if (daily != null) {
                    val count = minOf(daily.time.size, daily.precipitationSum.size, daily.weatherCode.size)
                    for (i in 0 until count) {
                        val dayPrecip = daily.precipitationSum[i]
                        val dayCode = daily.weatherCode[i]
                        val dayTemp = daily.temperatureMax.getOrNull(i) ?: 30.0
                        val dayRainy = dayPrecip >= 1.0 || isRainWeatherCode(dayCode)
                        add(
                            DailyRainForecast(
                                dateIso = daily.time[i],
                                precipitationMm = dayPrecip,
                                maxTempC = dayTemp,
                                isRainy = dayRainy,
                                summary = weatherCodeToDescription(dayCode)
                            )
                        )
                    }
                }
            }

            WeatherStatus(
                cityName = cityName,
                temperatureC = current?.temperature2m ?: 28.0,
                humidityPercent = current?.humidity ?: 65,
                precipitationMm = rainMm,
                isRainingLive = isRainingNow,
                isRainOverrideActive = rainOverrideDemo,
                weatherSummary = if (rainOverrideDemo && !isRainingNow) {
                    "Monsoon Rain Simulation Active"
                } else {
                    weatherCodeToDescription(code)
                },
                dailyForecasts = forecasts,
                isLiveFromApi = true,
                errorNote = null
            )
        } catch (e: Exception) {
            WeatherStatus(
                cityName = cityName,
                temperatureC = 28.0,
                humidityPercent = 68,
                precipitationMm = if (rainOverrideDemo) 8.4 else 0.0,
                isRainingLive = false,
                isRainOverrideActive = rainOverrideDemo,
                weatherSummary = if (rainOverrideDemo) "Monsoon Rain Simulation Active" else "Offline Cached Weather",
                dailyForecasts = emptyList(),
                isLiveFromApi = false,
                errorNote = "Live weather unavailable offline; toggle rain simulation or retry when online."
            )
        }
    }

    private fun isRainWeatherCode(code: Int): Boolean {
        return code in setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
    }

    private fun weatherCodeToDescription(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Morning Mist / Fog"
        51, 53, 55 -> "Light Monsoon Drizzle"
        61, 63, 65 -> "Moderate to Heavy Rain"
        80, 81, 82 -> "Rain Showers"
        95, 96, 99 -> "Thunderstorm & Rain"
        else -> "Warm Breeze"
    }

    companion object {
        val INDIAN_CITIES = listOf(
            IndianCity("Bengaluru", "Karnataka", 12.9716, 77.5946),
            IndianCity("Mumbai", "Maharashtra", 19.0760, 72.8777),
            IndianCity("New Delhi", "Delhi NCR", 28.6139, 77.2090),
            IndianCity("Chennai", "Tamil Nadu", 13.0827, 80.2707),
            IndianCity("Kolkata", "West Bengal", 22.5726, 88.3639),
            IndianCity("Pune", "Maharashtra", 18.5204, 73.8567),
            IndianCity("Hyderabad", "Telangana", 17.3850, 78.4867),
            IndianCity("Kochi", "Kerala", 9.9312, 76.2673),
            IndianCity("Jaipur", "Rajasthan", 26.9124, 75.7873),
            IndianCity("Ahmedabad", "Gujarat", 23.0225, 72.5714),
            IndianCity("Guwahati", "Assam", 26.1445, 91.7362),
            IndianCity("Lucknow", "Uttar Pradesh", 26.8467, 80.9462),
            IndianCity("Bhopal", "Madhya Pradesh", 23.2599, 77.4126),
            IndianCity("Bhubaneswar", "Odisha", 20.2961, 85.8245),
            IndianCity("Chandigarh", "Punjab / Haryana", 30.7333, 76.7794)
        )
    }
}
