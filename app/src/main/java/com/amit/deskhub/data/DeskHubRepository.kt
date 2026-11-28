package com.amit.deskhub.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar

data class GeminiStats(
    val tabMinutesToday: Int = 0,
    val tabOpensToday: Int = 0,
    val hasUsagePermission: Boolean = false,
    val quotaPercent: Int = 0,
    val requestsToday: Int = 0,
    val tokensDisplay: String = "0",
    val isLaptopLive: Boolean = false,
    val statusLabel: String = "Tablet • Tap to Enable Stats"
)

class DeskHubRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("amit_deskhub_prefs", Context.MODE_PRIVATE)
    private val geminiPackage = "com.google.android.apps.bard"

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

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Open Settings > Usage access", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getTabletGeminiUsage(): Pair<Int, Int> {
        if (!hasUsageStatsPermission()) return 0 to 0
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startTime = cal.timeInMillis
            val endTime = System.currentTimeMillis()

            // Total foreground time via aggregated stats
            val statsList = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
            val totalMs = statsList
                ?.filter { it.packageName == geminiPackage }
                ?.sumOf { it.totalTimeInForeground } ?: 0L
            val minutes = (totalMs / 60_000L).toInt()

            // Count app opens today via UsageEvents
            var opens = 0
            val events = usm.queryEvents(startTime, endTime)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.packageName == geminiPackage &&
                    event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
                ) {
                    opens++
                }
            }
            minutes to opens
        } catch (_: Exception) {
            0 to 0
        }
    }

    fun loadLocalStats(): GeminiStats {
        val hasPerm = hasUsageStatsPermission()
        val (mins, opens) = getTabletGeminiUsage()
        return GeminiStats(
            tabMinutesToday = mins,
            tabOpensToday = opens,
            hasUsagePermission = hasPerm,
            quotaPercent = prefs.getInt("cached_quota", 0),
            requestsToday = prefs.getInt("cached_requests", 0),
            tokensDisplay = prefs.getString("cached_tokens", "0") ?: "0",
            isLaptopLive = false,
            statusLabel = if (hasPerm) "Tablet Usage • Laptop Off" else "Enable Usage Access"
        )
    }

    suspend fun fetchCombinedStats(): GeminiStats = withContext(Dispatchers.IO) {
        val local = loadLocalStats()
        val endpoint = getLaptopUrl()
        if (endpoint.isBlank()) return@withContext local
        try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 1500
                readTimeout = 1500
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val quota = json.optInt("quotaPercent", 0).coerceIn(0, 100)
                val reqs = json.optInt("requestsToday", 0)
                val toks = json.optString("tokensDisplay", "0")
                prefs.edit()
                    .putInt("cached_quota", quota)
                    .putInt("cached_requests", reqs)
                    .putString("cached_tokens", toks)
                    .apply()
                local.copy(
                    quotaPercent = quota,
                    requestsToday = reqs,
                    tokensDisplay = toks,
                    isLaptopLive = true,
                    statusLabel = "Live • Tab + Laptop"
                )
            } else {
                local
            }
        } catch (_: Exception) {
            local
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
        launchApp(geminiPackage, "Gemini", "https://gemini.google.com")
}
