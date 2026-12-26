package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

enum class UpdateChannel(val label: String, val tagline: String) {
    STABLE("Stable", "Tested & smooth releases"),
    BETA("Beta", "Early sneak-peek builds")
}

data class ChangelogEntry(
    val version: String,
    val date: String,
    val tag: String,
    val highlights: List<String>
)

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val checkedFeed: Boolean, val message: String) : UpdateCheckResult
    data class UpdateAvailable(
        val latestVersion: String,
        val releaseNotes: String,
        val downloadUrl: String,
        val isPreRelease: Boolean
    ) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdateHelper {
    val bundledChangelog: List<ChangelogEntry> = listOf(
        ChangelogEntry(
            version = "1.4.0",
            date = "2026-12-25",
            tag = "CURRENT BUILD",
            highlights = listOf(
                "Full Coin Shop & Backpack: buy Smart Hints, +20s Time Boosts, 2× XP/Coins Boosters, Streak Freezes & 3D Stickers.",
                "Redesigned all 14 game modes with 3D beveled tiles, flip animations, Bezier connectors & live streak counters.",
                "Added smart Update Hub, Feedback & Rating dialogs, Privacy Policy, Terms & Fair Play Anti-Cheat Shield.",
                "Added Developer Card for Praise Masunga (PraiseTechZW) with authentic WhatsApp & Gmail buttons."
            )
        ),
        ChangelogEntry(
            version = "1.3.0",
            date = "2026-12-25",
            tag = "CELEBRATION",
            highlights = listOf(
                "Golden sunburst rays, staggered 3-star spring bursts & animated score/XP count-ups.",
                "Global Level-Up dialog, Stage Launch splash & Arena top-3 winners podium.",
                "Stage 10 mastery progression directly into Intermediate & Expert tiers."
            )
        ),
        ChangelogEntry(
            version = "1.2.0",
            date = "2026-12-24",
            tag = "STICKERS & WHEEL",
            highlights = listOf(
                "Interactive 3D Sticker Album with drag-to-tilt sheen.",
                "Daily Lucky Spin Wheel (1 free daily spin + bonus coin spins) & Daily Quests."
            )
        ),
        ChangelogEntry(
            version = "1.1.0",
            date = "2026-12-24",
            tag = "900 STAGES",
            highlights = listOf(
                "Expanded campaign to 900 stages across 90 games & 2,700 earnable stars.",
                "20 achievement milestones with animated Bronze, Silver, Gold & Diamond badges."
            )
        ),
        ChangelogEntry(
            version = "1.0.0",
            date = "2026-12-23",
            tag = "LAUNCH",
            highlights = listOf(
                "Initial WordVerse release: 90 word games across 8 categories with offline Room saves.",
                "Optional Google Sign-In cloud leaderboard sync & Gemini AI smart hints."
            )
        )
    )

    fun currentVersionLabel(): String = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"

    fun normalizeRepoSlug(raw: String): String {
        val cleaned = raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
        return if (cleaned.matches(Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$"))) cleaned else ""
    }

    suspend fun checkForUpdates(
        repoSlug: String,
        channel: UpdateChannel
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanSlug = normalizeRepoSlug(repoSlug)
        if (cleanSlug.isBlank()) {
            return@withContext UpdateCheckResult.UpToDate(
                currentVersion = BuildConfig.VERSION_NAME,
                checkedFeed = false,
                message = "You're on WordVerse ${BuildConfig.VERSION_NAME}. Connect your GitHub repo (owner/repo) below to enable live release checks."
            )
        }

        val endpoint = if (channel == UpdateChannel.BETA) {
            "https://api.github.com/repos/$cleanSlug/releases?per_page=5"
        } else {
            "https://api.github.com/repos/$cleanSlug/releases/latest"
        }

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "WordVerse-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.Error(
                    if (code == 404) "No published releases found yet for $cleanSlug."
                    else "Update server responded with HTTP $code. Try again shortly."
                )
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val releaseObj: JSONObject = if (channel == UpdateChannel.BETA) {
                val arr = JSONArray(body)
                if (arr.length() == 0) {
                    return@withContext UpdateCheckResult.UpToDate(
                        currentVersion = BuildConfig.VERSION_NAME,
                        checkedFeed = true,
                        message = "No Beta releases published yet."
                    )
                }
                arr.getJSONObject(0)
            } else {
                JSONObject(body)
            }

            val tagName = releaseObj.optString("tag_name").ifBlank { releaseObj.optString("name") }
            val htmlUrl = releaseObj.optString("html_url")
            val notes = releaseObj.optString("body").ifBlank { "Bug fixes, polish & new word challenges." }
            val isPre = releaseObj.optBoolean("prerelease", false)

            if (isNewerVersion(tagName, BuildConfig.VERSION_NAME) && htmlUrl.startsWith("https://")) {
                UpdateCheckResult.UpdateAvailable(
                    latestVersion = tagName,
                    releaseNotes = notes.take(900),
                    downloadUrl = htmlUrl,
                    isPreRelease = isPre
                )
            } else {
                UpdateCheckResult.UpToDate(
                    currentVersion = BuildConfig.VERSION_NAME,
                    checkedFeed = true,
                    message = "You're already on the latest ${channel.label} version!"
                )
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error("Couldn't reach update feed. Check your connection and try again.")
        } finally {
            conn?.disconnect()
        }
    }

    internal fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = remoteTag.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-").split(".").mapNotNull { it.toIntOrNull() }
        val localParts = currentVersion.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-").split(".").mapNotNull { it.toIntOrNull() }
        if (remoteParts.isEmpty()) return false
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    fun openSafeUpdatePage(context: Context, httpsUrl: String) {
        if (!httpsUrl.startsWith("https://")) {
            Toast.makeText(context, "Invalid update URL.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(httpsUrl)))
        } catch (_: Exception) {
            Toast.makeText(context, "No browser app found to open the release page.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openPlayStoreListing(context: Context) {
        val pkg = context.packageName
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")))
        } catch (_: Exception) {
            openSafeUpdatePage(context, "https://play.google.com/store/apps/details?id=$pkg")
        }
    }
}
