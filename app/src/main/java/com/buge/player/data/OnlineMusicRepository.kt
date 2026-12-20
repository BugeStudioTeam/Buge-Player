package com.buge.player.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object OnlineMusicRepository {
    private const val USER_AGENT = "BugePlayer/1.0"

    suspend fun search(query: String): List<BugeMedia> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val text = get("https://api.deezer.com/search?q=$encoded&limit=30")
        val data = JSONObject(text).optJSONArray("data") ?: JSONArray()
        buildList {
            for (index in 0 until data.length()) {
                val item = data.optJSONObject(index) ?: continue
                val preview = item.optString("preview")
                if (preview.isBlank()) continue
                val artistName = item.optJSONObject("artist")?.optString("name").orEmpty().ifBlank { "Unknown artist" }
                val cover = item.optJSONObject("album")?.optString("cover_medium")?.ifBlank { null }
                val title = item.optString("title").ifBlank { "Untitled" }
                add(
                    BugeMedia(
                        id = "deezer-${item.optLong("id")}",
                        uri = preview,
                        title = title,
                        artist = artistName,
                        artworkUri = cover,
                        kind = MediaKind.AUDIO,
                        durationMs = item.optLong("duration") * 1000L
                    )
                )
            }
        }
    }

    suspend fun lyrics(title: String, artist: String): String? = withContext(Dispatchers.IO) {
        val track = URLEncoder.encode(title, "UTF-8")
        val artistQuery = URLEncoder.encode(artist, "UTF-8")
        val text = get("https://lrclib.net/api/search?track_name=$track&artist_name=$artistQuery")
        val results = JSONArray(text)
        var lyrics: String? = null
        for (index in 0 until results.length()) {
            val item = results.optJSONObject(index) ?: continue
            val plain = item.optString("plainLyrics")
            if (plain.isNotBlank()) {
                lyrics = plain.trim()
                break
            }
            val synced = item.optString("syncedLyrics")
            if (synced.isNotBlank()) {
                lyrics = synced
                    .replace(Regex("\\[[0-9]{1,2}:[0-9]{2}([.:][0-9]{1,3})?]"), "")
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString("\n")
                break
            }
        }
        lyrics
    }

    suspend fun fetchText(url: String): String = withContext(Dispatchers.IO) { get(url) }

    fun parsePlaylist(text: String): List<BugeMedia> {
        val items = mutableListOf<BugeMedia>()
        var pendingTitle: String? = null
        text.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isBlank() -> Unit
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    pendingTitle = line.substringAfterLast(',', "").trim().ifBlank { null }
                }
                line.startsWith("#") -> Unit
                line.startsWith("http://", ignoreCase = true) || line.startsWith("https://", ignoreCase = true) -> {
                    val title = pendingTitle ?: line.substringBefore('?').substringAfterLast('/').ifBlank { "Playlist track" }
                    val lower = line.lowercase()
                    val kind = if (lower.contains(".mp4") || lower.contains(".mkv") || lower.contains(".webm")) MediaKind.VIDEO else MediaKind.AUDIO
                    items.add(
                        BugeMedia(
                            uri = line,
                            title = title,
                            artist = "Playlist",
                            kind = kind
                        )
                    )
                    pendingTitle = null
                }
            }
        }
        return items.distinctBy { it.uri }
    }

    private fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 20_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/json, text/plain, */*")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
