package com.buge.player.data

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64
import java.util.UUID

enum class MediaKind { AUDIO, VIDEO, AUTO }
enum class AppTheme { SYSTEM, LIGHT, DARK }
enum class VideoScale { FIT, FILL, ZOOM }
enum class AppLanguage(val localeTag: String, val displayName: String) {
    ENGLISH("en", "English - en"),
    FRENCH("fr", "Français - fr"),
    GERMAN("de", "Deutsch - de"),
    ITALIAN("it", "Italiano - it"),
    SPANISH("es", "Español - es"),
    PORTUGUESE("pt", "Português - pt"),
    PORTUGUESE_BRAZIL("pt-BR", "Português (Brasil) - pt-rBR"),
    RUSSIAN("ru", "Русский - ru"),
    UKRAINIAN("uk", "Українська - uk"),
    POLISH("pl", "Polski - pl"),
    TURKISH("tr", "Türkçe - tr"),
    ARABIC("ar", "العربية - ar"),
    HINDI("hi", "हिन्दी - hi"),
    INDONESIAN("id", "Bahasa Indonesia - id"),
    VIETNAMESE("vi", "Tiếng Việt - vi"),
    THAI("th", "ไทย - th"),
    DUTCH("nl", "Nederlands - nl"),
    CHINESE("zh", "中文 (简体) - zh"),
    CHINESE_TRADITIONAL("zh-TW", "中文 (繁体) - zh-rTW"),
    JAPANESE("ja", "日本語 - ja"),
    KOREAN("ko", "한국어 - ko")
}

data class BugeMedia(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val title: String,
    val artist: String = "Buge Player",
    val artworkUri: String? = null,
    val kind: MediaKind = MediaKind.AUTO,
    val durationMs: Long = 0L,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toMediaItem(): MediaItem {
        val builder = MediaItem.Builder()
            .setMediaId(id)
            .setUri(Uri.parse(uri))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setArtworkUri(artworkUri?.let(Uri::parse))
                    .setIsPlayable(true)
                    .build()
            )
        if (kind == MediaKind.AUDIO) builder.setMimeType(MimeTypes.AUDIO_UNKNOWN)
        if (kind == MediaKind.VIDEO) builder.setMimeType(MimeTypes.VIDEO_UNKNOWN)
        if (uri.lowercase().contains(".m3u8")) builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        return builder.build()
    }

    fun serialize(): String = listOf(id, uri, title, artist, artworkUri.orEmpty(), kind.name, durationMs, addedAt)
        .joinToString("|") { Base64.getUrlEncoder().withoutPadding().encodeToString(it.toString().toByteArray()) }

    companion object {
        fun deserialize(value: String): BugeMedia? = runCatching {
            val parts = value.split("|").map { String(Base64.getUrlDecoder().decode(it)) }
            BugeMedia(
                id = parts[0], uri = parts[1], title = parts[2], artist = parts[3],
                artworkUri = parts[4].ifBlank { null }, kind = MediaKind.valueOf(parts[5]),
                durationMs = parts[6].toLong(), addedAt = parts[7].toLong()
            )
        }.getOrNull()
    }
}

data class Playlist(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val items: List<BugeMedia> = emptyList(),
    val remoteUrl: String? = null,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun serialize(): String {
        val json = JSONObject()
            .put("id", id)
            .put("name", name)
            .put("remoteUrl", remoteUrl.orEmpty())
            .put("addedAt", addedAt)
            .put("items", JSONArray().apply { items.forEach { put(it.serialize()) } })
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.toString().toByteArray())
    }

    companion object {
        fun deserialize(value: String): Playlist? = runCatching {
            val json = JSONObject(String(Base64.getUrlDecoder().decode(value)))
            val array = json.optJSONArray("items") ?: JSONArray()
            val items = buildList {
                for (index in 0 until array.length()) {
                    BugeMedia.deserialize(array.optString(index))?.let(::add)
                }
            }
            Playlist(
                id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
                name = json.optString("name").ifBlank { "Playlist" },
                items = items,
                remoteUrl = json.optString("remoteUrl").ifBlank { null },
                addedAt = json.optLong("addedAt", System.currentTimeMillis())
            )
        }.getOrNull()
    }
}

data class ListeningStats(
    val totalMs: Long = 0L,
    val tracksPlayed: Long = 0L
)

data class EqualizerState(
    val supported: Boolean = false,
    val presetNames: List<String> = emptyList(),
    val currentPreset: Int = -1,
    val bandLevels: List<Int> = emptyList(),
    val minLevel: Int = -1500,
    val maxLevel: Int = 1500
)

data class PlayerSnapshot(
    val current: BugeMedia? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val speed: Float = 1f,
    val volume: Float = 1f,
    val repeatMode: Int = 0,
    val shuffleEnabled: Boolean = false,
    val error: String? = null
)

data class UserSettings(
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val keepScreenOn: Boolean = false,
    val autoplay: Boolean = true,
    val pureBlack: Boolean = false,
    val useSystemFont: Boolean = false
)

val DemoStream = BugeMedia(
    id = "demo-bbb-hls",
    uri = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
    title = "Big Buck Bunny • HLS Demo",
    artist = "Network stream",
    kind = MediaKind.VIDEO
)

object RadioStations {
    val all = listOf(
        BugeMedia(
            id = "radio-groove-salad",
            uri = "https://ice1.somafm.com/groovesalad-128-mp3",
            title = "SomaFM Groove Salad",
            artist = "Ambient downtempo radio",
            kind = MediaKind.AUDIO
        ),
        BugeMedia(
            id = "radio-drone-zone",
            uri = "https://ice1.somafm.com/dronezone-128-mp3",
            title = "SomaFM Drone Zone",
            artist = "Atmospheric ambient radio",
            kind = MediaKind.AUDIO
        ),
        BugeMedia(
            id = "radio-lush",
            uri = "https://ice1.somafm.com/lush-128-mp3",
            title = "SomaFM Lush",
            artist = "Sensuous vocal radio",
            kind = MediaKind.AUDIO
        ),
        BugeMedia(
            id = "radio-paradise-main",
            uri = "https://stream.radioparadise.com/mp3-192",
            title = "Radio Paradise Main Mix",
            artist = "Eclectic online radio",
            kind = MediaKind.AUDIO
        ),
        BugeMedia(
            id = "radio-paradise-mellow",
            uri = "https://stream.radioparadise.com/mellow-192",
            title = "Radio Paradise Mellow Mix",
            artist = "Chill online radio",
            kind = MediaKind.AUDIO
        ),
        BugeMedia(
            id = "radio-kexp",
            uri = "https://kexp-mp3-128.streamguys1.com/kexp128.mp3",
            title = "KEXP 90.3 FM",
            artist = "Listener powered radio",
            kind = MediaKind.AUDIO
        )
    )
}
