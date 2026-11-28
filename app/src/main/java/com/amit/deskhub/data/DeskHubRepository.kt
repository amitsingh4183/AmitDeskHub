package com.amit.deskhub.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GeminiStats(
    val quotaPercent: Int = 68,
    val requestsToday: Int = 148,
    val tokensDisplay: String = "42.5K",
    val isLaptopLive: Boolean = false,
    val statusLabel: String = "Cached • Laptop Off"
)

class DeskHubRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("amit_deskhub_prefs", Context.MODE_PRIVATE)

    fun loadNotes(): List<String> {
        val raw = prefs.getString("notes_json", null) ?: return listOf(
            "Check Fire TV remote app pair",
            "Jot ideas here with S Pen"
        )
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> arr.getString(i) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveNotes(notes: List<String>) {
        val arr = JSONArray()
        notes.forEach { arr.put(it) }
        prefs.edit().putString("notes_json", arr.toString()).apply()
    }

    fun getLaptopUrl(): String =
        prefs.getString("laptop_url", "http://192.168.1.100:8765/stats") ?: ""

    fun setLaptopUrl(url: String) {
        prefs.edit().putString("laptop_url", url.trim()).apply()
    }

    fun loadCachedStats(): GeminiStats = GeminiStats(
        quotaPercent = prefs.getInt("cached_quota", 68),
        requestsToday = prefs.getInt("cached_requests", 148),
        tokensDisplay = prefs.getString("cached_tokens", "42.5K") ?: "42.5K",
        isLaptopLive = false,
        statusLabel = "Cached • Laptop Off"
    )

    suspend fun fetchLaptopStats(): GeminiStats = withContext(Dispatchers.IO) {
        val endpoint = getLaptopUrl()
        if (endpoint.isBlank()) return@withContext loadCachedStats()
        try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 1500
                readTimeout = 1500
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val stats = GeminiStats(
                    quotaPercent = json.optInt("quotaPercent", 68).coerceIn(0, 100),
                    requestsToday = json.optInt("requestsToday", 0),
                    tokensDisplay = json.optString("tokensDisplay", "0"),
                    isLaptopLive = true,
                    statusLabel = "Live • Laptop On"
                )
                prefs.edit()
                    .putInt("cached_quota", stats.quotaPercent)
                    .putInt("cached_requests", stats.requestsToday)
                    .putString("cached_tokens", stats.tokensDisplay)
                    .apply()
                stats
            } else {
                loadCachedStats()
            }
        } catch (_: Exception) {
            loadCachedStats()
        }
    }

    fun launchApp(packageName: String, label: String, fallbackUrl: String? = null) {
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else if (fallbackUrl != null) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        } else {
            val storeIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$packageName")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            try {
                context.startActivity(storeIntent)
            } catch (_: Exception) {
                Toast.makeText(context, "$label not installed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openFireTvRemote() =
        launchApp("com.amazon.storm.lightning.client.aosp", "Amazon Fire TV")

    fun openSamsungNotes() =
        launchApp("com.samsung.android.app.notes", "Samsung Notes")

    fun openGemini() =
        launchApp("com.google.android.apps.bard", "Gemini", "https://gemini.google.com")
}
