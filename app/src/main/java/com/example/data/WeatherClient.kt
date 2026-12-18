package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class WeatherClient {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    @SuppressLint("MissingPermission")
    suspend fun fetchLiveWeather(context: Context, cityOverride: String = ""): WeatherInfo? =
        withContext(Dispatchers.IO) {
            runCatching {
                val (lat, lon, label) = if (cityOverride.isNotBlank()) {
                    geocodeCity(cityOverride) ?: return@runCatching null
                } else {
                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                        ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                    if (loc != null) {
                        Triple(loc.latitude, loc.longitude, "Local")
                    } else {
                        return@runCatching null
                    }
                }

                val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,relative_humidity_2m,weather_code&timezone=auto"
                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@runCatching null
                    val body = response.body?.string() ?: return@runCatching null
                    val current = JSONObject(body).getJSONObject("current")
                    val temp = current.getDouble("temperature_2m").toInt()
                    val humidity = current.getInt("relative_humidity_2m")
                    val code = current.getInt("weather_code")
                    WeatherInfo(
                        temperatureC = temp,
                        condition = mapWeatherCode(code),
                        humidityPercent = humidity,
                        locationLabel = label
                    )
                }
            }.getOrNull()
        }

    private fun geocodeCity(city: String): Triple<Double, Double, String>? {
        val encoded = URLEncoder.encode(city.trim(), "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&format=json"
        val request = Request.Builder().url(url).build()
        return httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val results = JSONObject(body).optJSONArray("results") ?: return null
            if (results.length() == 0) return null
            val first = results.getJSONObject(0)
            Triple(first.getDouble("latitude"), first.getDouble("longitude"), first.getString("name"))
        }
    }

    private fun mapWeatherCode(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2, 3 -> "Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Rain"
        71, 73, 75, 85, 86 -> "Snow"
        95, 96, 99 -> "Storm"
        else -> "Mild"
    }
}
