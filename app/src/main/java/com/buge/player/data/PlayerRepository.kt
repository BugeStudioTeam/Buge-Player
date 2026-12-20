package com.buge.player.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.bugeDataStore by preferencesDataStore(name = "buge_player")

class PlayerRepository(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val language = stringPreferencesKey("language")
        val keepScreenOn = booleanPreferencesKey("keep_screen_on")
        val autoplay = booleanPreferencesKey("autoplay")
        val pureBlack = booleanPreferencesKey("pure_black")
        val useSystemFont = booleanPreferencesKey("use_system_font")
        val favorites = stringPreferencesKey("favorites")
        val recent = stringPreferencesKey("recent")
        val queue = stringPreferencesKey("queue")
        val offline = stringPreferencesKey("offline")
        val playlists = stringPreferencesKey("playlists")
        val totalListeningMs = longPreferencesKey("total_listening_ms")
        val tracksPlayed = longPreferencesKey("tracks_played")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
    }

    val settings: Flow<UserSettings> = context.bugeDataStore.data.map { preferences ->
        UserSettings(
            theme = enumOrDefault(preferences[Keys.theme], AppTheme.SYSTEM),
            language = enumOrDefault(preferences[Keys.language], AppLanguage.ENGLISH),
            keepScreenOn = preferences[Keys.keepScreenOn] ?: false,
            autoplay = preferences[Keys.autoplay] ?: true,
            pureBlack = preferences[Keys.pureBlack] ?: false,
            useSystemFont = preferences[Keys.useSystemFont] ?: false
        )
    }

    val favorites: Flow<List<BugeMedia>> = mediaFlow(Keys.favorites)
    val recent: Flow<List<BugeMedia>> = mediaFlow(Keys.recent)
    val queue: Flow<List<BugeMedia>> = mediaFlow(Keys.queue)
    val offline: Flow<List<BugeMedia>> = mediaFlow(Keys.offline)
    val playlists: Flow<List<Playlist>> = context.bugeDataStore.data.map { decodePlaylists(it[Keys.playlists]) }
    val stats: Flow<ListeningStats> = context.bugeDataStore.data.map {
        ListeningStats(
            totalMs = it[Keys.totalListeningMs] ?: 0L,
            tracksPlayed = it[Keys.tracksPlayed] ?: 0L
        )
    }
    val onboardingCompleted: Flow<Boolean> = context.bugeDataStore.data.map { it[Keys.onboardingCompleted] ?: false }

    suspend fun saveSettings(settings: UserSettings) = context.bugeDataStore.edit {
        it[Keys.theme] = settings.theme.name
        it[Keys.language] = settings.language.name
        it[Keys.keepScreenOn] = settings.keepScreenOn
        it[Keys.autoplay] = settings.autoplay
        it[Keys.pureBlack] = settings.pureBlack
        it[Keys.useSystemFont] = settings.useSystemFont
    }

    suspend fun toggleFavorite(media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        val list = decode(prefs[Keys.favorites])
        prefs[Keys.favorites] = encode(if (list.any { it.uri == media.uri }) list.filterNot { it.uri == media.uri } else list + media)
    }

    suspend fun remember(media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        val updated = (listOf(media) + decode(prefs[Keys.recent]).filterNot { it.uri == media.uri }).take(30)
        prefs[Keys.recent] = encode(updated)
    }

    suspend fun removeRecent(media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        prefs[Keys.recent] = encode(decode(prefs[Keys.recent]).filterNot { it.uri == media.uri })
    }

    suspend fun clearRecent() = context.bugeDataStore.edit { it[Keys.recent] = "" }
    suspend fun saveQueue(items: List<BugeMedia>) = context.bugeDataStore.edit { it[Keys.queue] = encode(items) }

    suspend fun addOffline(media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        val list = decode(prefs[Keys.offline]).filterNot { it.id == media.id }
        prefs[Keys.offline] = encode(list + media)
    }

    suspend fun removeOffline(media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        prefs[Keys.offline] = encode(decode(prefs[Keys.offline]).filterNot { it.uri == media.uri })
    }

    suspend fun addPlaylist(playlist: Playlist) = context.bugeDataStore.edit { prefs ->
        prefs[Keys.playlists] = encodePlaylists(decodePlaylists(prefs[Keys.playlists]) + playlist)
    }

    suspend fun removePlaylist(playlistId: String) = context.bugeDataStore.edit { prefs ->
        prefs[Keys.playlists] = encodePlaylists(decodePlaylists(prefs[Keys.playlists]).filterNot { it.id == playlistId })
    }

    suspend fun addToPlaylist(playlistId: String, media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        val updated = decodePlaylists(prefs[Keys.playlists]).map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(items = (playlist.items + media).distinctBy { it.uri })
            } else {
                playlist
            }
        }
        prefs[Keys.playlists] = encodePlaylists(updated)
    }

    suspend fun removeFromPlaylist(playlistId: String, media: BugeMedia) = context.bugeDataStore.edit { prefs ->
        val updated = decodePlaylists(prefs[Keys.playlists]).map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(items = playlist.items.filterNot { it.uri == media.uri })
            } else {
                playlist
            }
        }
        prefs[Keys.playlists] = encodePlaylists(updated)
    }

    suspend fun addListeningTime(deltaMs: Long) = context.bugeDataStore.edit { prefs ->
        prefs[Keys.totalListeningMs] = (prefs[Keys.totalListeningMs] ?: 0L) + deltaMs.coerceAtLeast(0L)
    }

    suspend fun incrementTracksPlayed() = context.bugeDataStore.edit { prefs ->
        prefs[Keys.tracksPlayed] = (prefs[Keys.tracksPlayed] ?: 0L) + 1L
    }

    suspend fun completeOnboarding() = context.bugeDataStore.edit { it[Keys.onboardingCompleted] = true }

    suspend fun exportData(): String {
        val values = context.bugeDataStore.data.first()
        val json = JSONObject()
        val settings = UserSettings(
            theme = enumOrDefault(values[Keys.theme], AppTheme.SYSTEM),
            language = enumOrDefault(values[Keys.language], AppLanguage.ENGLISH),
            keepScreenOn = values[Keys.keepScreenOn] ?: false,
            autoplay = values[Keys.autoplay] ?: true,
            pureBlack = values[Keys.pureBlack] ?: false,
            useSystemFont = values[Keys.useSystemFont] ?: false
        )
        json.put("theme", settings.theme.name)
        json.put("language", settings.language.name)
        json.put("keepScreenOn", settings.keepScreenOn)
        json.put("autoplay", settings.autoplay)
        json.put("pureBlack", settings.pureBlack)
        json.put("useSystemFont", settings.useSystemFont)
        json.put("favorites", values[Keys.favorites].orEmpty())
        json.put("recent", values[Keys.recent].orEmpty())
        json.put("queue", values[Keys.queue].orEmpty())
        json.put("offline", values[Keys.offline].orEmpty())
        json.put("playlists", values[Keys.playlists].orEmpty())
        json.put("totalListeningMs", values[Keys.totalListeningMs] ?: 0L)
        json.put("tracksPlayed", values[Keys.tracksPlayed] ?: 0L)
        return json.toString(2)
    }

    suspend fun importData(value: String) {
        val json = JSONObject(value)
        context.bugeDataStore.edit { prefs ->
            json.optString("theme").takeIf { it.isNotBlank() }?.let { prefs[Keys.theme] = enumOrDefault(it, AppTheme.SYSTEM).name }
            json.optString("language").takeIf { it.isNotBlank() }?.let { prefs[Keys.language] = enumOrDefault(it, AppLanguage.ENGLISH).name }
            if (json.has("keepScreenOn")) prefs[Keys.keepScreenOn] = json.optBoolean("keepScreenOn", false)
            if (json.has("autoplay")) prefs[Keys.autoplay] = json.optBoolean("autoplay", true)
            if (json.has("pureBlack")) prefs[Keys.pureBlack] = json.optBoolean("pureBlack", false)
            if (json.has("useSystemFont")) prefs[Keys.useSystemFont] = json.optBoolean("useSystemFont", false)
            if (json.has("favorites")) prefs[Keys.favorites] = json.optString("favorites", "")
            if (json.has("recent")) prefs[Keys.recent] = json.optString("recent", "")
            if (json.has("queue")) prefs[Keys.queue] = json.optString("queue", "")
            if (json.has("offline")) prefs[Keys.offline] = json.optString("offline", "")
            if (json.has("playlists")) prefs[Keys.playlists] = json.optString("playlists", "")
            if (json.has("totalListeningMs")) prefs[Keys.totalListeningMs] = json.optLong("totalListeningMs", 0L)
            if (json.has("tracksPlayed")) prefs[Keys.tracksPlayed] = json.optLong("tracksPlayed", 0L)
        }
    }

    private fun mediaFlow(key: Preferences.Key<String>): Flow<List<BugeMedia>> = context.bugeDataStore.data.map { decode(it[key]) }
    private fun decode(value: String?): List<BugeMedia> = value.orEmpty().split("~").mapNotNull(BugeMedia::deserialize)
    private fun encode(items: List<BugeMedia>): String = items.joinToString("~") { it.serialize() }
    private fun decodePlaylists(value: String?): List<Playlist> = value.orEmpty().split("~").mapNotNull(Playlist::deserialize)
    private fun encodePlaylists(items: List<Playlist>): String = items.joinToString("~") { it.serialize() }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, fallback: T): T =
        value?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
}
