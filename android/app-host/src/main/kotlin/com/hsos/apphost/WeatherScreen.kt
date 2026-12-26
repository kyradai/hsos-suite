package com.hsos.apphost

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class WeatherDay(val date: String, val code: Int, val low: Int, val high: Int)
private data class WeatherSnapshot(
    val place: String, val temperature: Int, val feelsLike: Int, val code: Int,
    val humidity: Int, val wind: Int, val days: List<WeatherDay>, val fetchedAt: Long,
)

private object PublicWeatherService {
    private const val PREFS = "hsos_weather_cache"
    private fun cacheKey(city: String) = "snapshot_" + city.trim().lowercase()

    suspend fun load(context: Context, city: String): Pair<WeatherSnapshot, Boolean> =
        withContext(Dispatchers.IO) {
            try {
                val query = URLEncoder.encode(city.trim(), "UTF-8")
                val geo = getJson("https://geocoding-api.open-meteo.com/v1/search?name=$query&count=1&language=en&format=json")
                val result = geo.optJSONArray("results")?.optJSONObject(0)
                    ?: error("No matching place found. Try a nearby city or another spelling.")
                val latitude = result.getDouble("latitude")
                val longitude = result.getDouble("longitude")
                val place = listOf("name", "admin1", "country").mapNotNull {
                    result.optString(it).takeIf(String::isNotBlank)
                }.distinct().joinToString(", ")
                val forecast = getJson(
                    "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude" +
                        "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m" +
                        "&daily=weather_code,temperature_2m_max,temperature_2m_min&forecast_days=7&timezone=auto"
                )
                val current = forecast.getJSONObject("current")
                val daily = forecast.getJSONObject("daily")
                val dates = daily.getJSONArray("time")
                val codes = daily.getJSONArray("weather_code")
                val lows = daily.getJSONArray("temperature_2m_min")
                val highs = daily.getJSONArray("temperature_2m_max")
                val days = (0 until dates.length()).map { i ->
                    WeatherDay(dates.getString(i), codes.getInt(i), lows.getDouble(i).toInt(), highs.getDouble(i).toInt())
                }
                val snapshot = WeatherSnapshot(
                    place, current.getDouble("temperature_2m").toInt(),
                    current.getDouble("apparent_temperature").toInt(), current.getInt("weather_code"),
                    current.getInt("relative_humidity_2m"), current.getDouble("wind_speed_10m").toInt(),
                    days, System.currentTimeMillis(),
                )
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString(cacheKey(city), encode(snapshot)).apply()
                snapshot to false
            } catch (failure: Exception) {
                val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(cacheKey(city), null)
                val cached = saved?.let(::decode)
                if (cached != null) cached to true else throw failure
            }
        }

    private fun getJson(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 8_000
            connection.readTimeout = 12_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "HSOS-Suite-Weather/0.1 (Android)")
            val status = connection.responseCode
            if (status !in 200..299) error("Weather service returned HTTP $status. Try again later.")
            return connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: WeatherSnapshot) = JSONObject().apply {
        put("place", value.place); put("temperature", value.temperature); put("feelsLike", value.feelsLike)
        put("code", value.code); put("humidity", value.humidity); put("wind", value.wind); put("fetchedAt", value.fetchedAt)
        put("days", org.json.JSONArray().apply { value.days.forEach { day ->
            put(JSONObject().apply { put("date", day.date); put("code", day.code); put("low", day.low); put("high", day.high) })
        } })
    }.toString()

    private fun decode(raw: String): WeatherSnapshot? = runCatching {
        val json = JSONObject(raw)
        val rows = json.getJSONArray("days")
        WeatherSnapshot(
            json.getString("place"), json.getInt("temperature"), json.getInt("feelsLike"),
            json.getInt("code"), json.getInt("humidity"), json.getInt("wind"),
            (0 until rows.length()).map { i ->
                val row = rows.getJSONObject(i)
                WeatherDay(row.getString("date"), row.getInt("code"), row.getInt("low"), row.getInt("high"))
            }, json.getLong("fetchedAt"),
        )
    }.getOrNull()
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var city by remember { mutableStateOf("Bilbao") }
    var snapshot by remember { mutableStateOf<WeatherSnapshot?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var cached by remember { mutableStateOf(false) }

    fun refresh() {
        if (city.isBlank() || loading) return
        loading = true
        error = null
        scope.launch {
            try {
                val result = PublicWeatherService.load(context, city)
                snapshot = result.first
                cached = result.second
            } catch (failure: Exception) {
                error = failure.message ?: "Weather could not be loaded."
            } finally { loading = false }
        }
    }

    LaunchedEffect(Unit) { refresh() }
    Scaffold(topBar = { TopAppBar(title = { Text("HSOS Weather") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("City or town") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                Button(::refresh, Modifier.fillMaxWidth(), enabled = !loading && city.isNotBlank()) {
                    Text(if (loading) "Updating…" else "Get forecast")
                }
            }
            if (loading && snapshot == null) item { CircularProgressIndicator() }
            error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
            snapshot?.let { weather ->
                item {
                    Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp)) {
                            Text(weather.place, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            Text("${weather.temperature}°", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Light)
                            Text(description(weather.code), style = MaterialTheme.typography.titleMedium)
                            Text("Feels like ${weather.feelsLike}° · Humidity ${weather.humidity}% · Wind ${weather.wind} km/h")
                            Spacer(Modifier.height(8.dp))
                            Text(if (cached) "Showing saved forecast · updated ${Instant.ofEpochMilli(weather.fetchedAt)}" else "Updated just now")
                        }
                    }
                }
                item { Text("7-day forecast", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
                items(weather.days) { day ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(runCatching { LocalDate.parse(day.date).dayOfWeek.name.lowercase().replaceFirstChar(Char::uppercase) }.getOrDefault(day.date))
                                Text(description(day.code), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${day.low}°  /  ${day.high}°", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item {
                Text(
                    "Weather data: Open-Meteo. No API key or account required for non-commercial use. Fair-use limits and attribution apply; forecasts are estimates.",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun description(code: Int): String = when (code) {
    0 -> "Clear sky"; 1 -> "Mainly clear"; 2 -> "Partly cloudy"; 3 -> "Overcast"
    45, 48 -> "Fog"; 51, 53, 55 -> "Drizzle"; 56, 57 -> "Freezing drizzle"
    61, 63, 65 -> "Rain"; 66, 67 -> "Freezing rain"; 71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"; 85, 86 -> "Snow showers"; 95, 96, 99 -> "Thunderstorm"
    else -> "Weather conditions"
}
