package com.buge.player.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.buge.player.data.AppLanguage
import com.buge.player.data.BugeMedia
import com.buge.player.data.EqualizerState
import com.buge.player.data.ListeningStats
import com.buge.player.data.MediaKind
import com.buge.player.data.OnlineMusicRepository
import com.buge.player.data.Playlist
import com.buge.player.data.PlayerRepository
import com.buge.player.data.PlayerSnapshot
import com.buge.player.data.UserSettings
import com.buge.player.media.AudioEffects
import com.buge.player.media.MediaScanner
import com.buge.player.media.PlaybackConnection
import com.buge.player.media.PlaybackService
import com.buge.player.util.ArtworkPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class BugeUiState(
    val player: PlayerSnapshot = PlayerSnapshot(),
    val settings: UserSettings = UserSettings(),
    val favorites: List<BugeMedia> = emptyList(),
    val recent: List<BugeMedia> = emptyList(),
    val library: List<BugeMedia> = emptyList(),
    val offline: List<BugeMedia> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val stats: ListeningStats = ListeningStats(),
    val equalizer: EqualizerState = EqualizerState(),
    val isScanning: Boolean = false,
    val videoFrame: Bitmap? = null,
    val videoFrameFor: String? = null,
    val queue: List<BugeMedia> = emptyList(),
    val onboardingCompleted: Boolean? = null,
    val externalOpenMedia: BugeMedia? = null,
    val sleepTimerMinutes: Int? = null,
    val sleepTimerRemainingMs: Long? = null,
    val onlineQuery: String = "",
    val onlineResults: List<BugeMedia> = emptyList(),
    val isOnlineLoading: Boolean = false,
    val onlineError: Boolean = false,
    val lyrics: String? = null,
    val lyricsLoading: Boolean = false,
    val lyricsFor: String? = null,
    val lyricsNotFound: Boolean = false,
    val downloading: Set<String> = emptySet(),
    val message: String? = null
)

class BugeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PlayerRepository(application)
    private val connection = PlaybackConnection(application)
    private val _uiState = MutableStateFlow(BugeUiState())
    val uiState: StateFlow<BugeUiState> = _uiState.asStateFlow()
    val player = connection.player
    private var lastRememberedUri: String? = null
    private var sleepJob: Job? = null
    private var onlineJob: Job? = null
    private var lyricsJob: Job? = null
    private var lastStatsTick = 0L
    private var pendingListeningMs = 0L

    init {
        connection.connect()
        viewModelScope.launch {
            repository.settings.collect { settings ->
                connection.setAutoplay(settings.autoplay)
                update { copy(settings = settings) }
            }
        }
        viewModelScope.launch { repository.favorites.collect { update { copy(favorites = it) } } }
        viewModelScope.launch { repository.recent.collect { update { copy(recent = it) } } }
        viewModelScope.launch { repository.queue.collect { update { copy(queue = it) } } }
        viewModelScope.launch { repository.offline.collect { update { copy(offline = it) } } }
        viewModelScope.launch { repository.playlists.collect { update { copy(playlists = it) } } }
        viewModelScope.launch { repository.stats.collect { update { copy(stats = it) } } }
        viewModelScope.launch { AudioEffects.state.collect { update { copy(equalizer = it) } } }
        viewModelScope.launch { repository.onboardingCompleted.collect { update { copy(onboardingCompleted = it) } } }
        viewModelScope.launch {
            connection.snapshot.collectLatest { snapshot ->
                update { copy(player = snapshot) }
                trackListeningStats(snapshot)
                snapshot.current?.let { media ->
                    if (snapshot.isPlaying && lastRememberedUri != media.uri) {
                        lastRememberedUri = media.uri
                        repository.remember(media)
                        repository.incrementTracksPlayed()
                    }
                    resolveVideoFrame(media)
                } ?: run { lastRememberedUri = null }
            }
        }
    }

    fun play(media: BugeMedia, queue: List<BugeMedia> = emptyList()) {
        connection.play(media, queue)
        viewModelScope.launch { repository.saveQueue(if (queue.isEmpty()) listOf(media) else queue) }
    }

    fun resumeSession() {
        val queue = uiState.value.queue
        if (queue.isNotEmpty()) {
            play(queue.first(), queue)
        } else {
            uiState.value.recent.firstOrNull()?.let { play(it) }
        }
    }

    fun openExternalMedia(media: BugeMedia) {
        update { copy(externalOpenMedia = media) }
        play(media)
    }

    fun dismissExternalPlayer() = update { copy(externalOpenMedia = null) }

    fun stopPlaybackAndExit() {
        connection.stopAndClear()
        connection.release()
        getApplication<Application>().stopService(Intent(getApplication(), PlaybackService::class.java))
        update {
            copy(
                player = PlayerSnapshot(),
                externalOpenMedia = null,
                videoFrame = null,
                videoFrameFor = null
            )
        }
        viewModelScope.launch { repository.saveQueue(emptyList()) }
    }

    fun addToQueue(media: BugeMedia) {
        connection.append(media)
        viewModelScope.launch {
            val current = uiState.value.queue
            val nowPlaying = uiState.value.player.current
            val updated = if (current.isEmpty() && nowPlaying != null) listOf(nowPlaying, media) else current + media
            repository.saveQueue(updated.distinctBy { it.uri })
        }
    }

    fun playNext(media: BugeMedia) {
        connection.insertNext(media)
        viewModelScope.launch {
            val queue = uiState.value.queue.toMutableList()
            val current = uiState.value.player.current
            val index = queue.indexOfFirst { it.uri == current?.uri }
            if (index >= 0) queue.add(index + 1, media) else queue.add(0, media)
            repository.saveQueue(queue.distinctBy { it.uri })
        }
    }

    fun removeFromQueue(media: BugeMedia) {
        connection.removeMedia(media.id)
        viewModelScope.launch {
            repository.saveQueue(uiState.value.queue.filterNot { it.uri == media.uri })
        }
    }

    fun moveInQueue(from: Int, to: Int) {
        val queue = uiState.value.queue
        if (from !in queue.indices || to !in queue.indices || from == to) return
        connection.moveItem(from, to)
        val updated = queue.toMutableList()
        val item = updated.removeAt(from)
        updated.add(to, item)
        viewModelScope.launch { repository.saveQueue(updated) }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        sleepJob = null
        if (minutes == null || minutes <= 0) {
            update { copy(sleepTimerMinutes = null, sleepTimerRemainingMs = null) }
            return
        }
        val totalMs = minutes * 60_000L
        update { copy(sleepTimerMinutes = minutes, sleepTimerRemainingMs = totalMs) }
        sleepJob = viewModelScope.launch {
            var remaining = totalMs
            while (remaining > 0) {
                delay(1_000)
                remaining -= 1_000
                update { copy(sleepTimerRemainingMs = remaining.coerceAtLeast(0)) }
            }
            connection.pause()
            update { copy(sleepTimerMinutes = null, sleepTimerRemainingMs = null) }
        }
    }

    fun searchOnline(query: String) {
        update { copy(onlineQuery = query, onlineError = false) }
        onlineJob?.cancel()
        if (query.isBlank()) {
            update { copy(onlineResults = emptyList(), isOnlineLoading = false) }
            return
        }
        onlineJob = viewModelScope.launch {
            delay(300)
            update { copy(isOnlineLoading = true) }
            val result = runCatching { OnlineMusicRepository.search(query.trim()) }
            if (uiState.value.onlineQuery != query) return@launch
            result.onSuccess { items ->
                update { copy(onlineResults = items, isOnlineLoading = false, onlineError = false) }
            }.onFailure {
                update { copy(onlineResults = emptyList(), isOnlineLoading = false, onlineError = true) }
            }
        }
    }

    fun clearOnlineSearch() {
        onlineJob?.cancel()
        update { copy(onlineQuery = "", onlineResults = emptyList(), isOnlineLoading = false, onlineError = false) }
    }

    fun loadLyrics(media: BugeMedia) {
        lyricsJob?.cancel()
        update { copy(lyricsFor = media.id, lyrics = null, lyricsLoading = true, lyricsNotFound = false) }
        lyricsJob = viewModelScope.launch {
            val result = runCatching { OnlineMusicRepository.lyrics(media.title, media.artist) }.getOrNull()
            if (uiState.value.lyricsFor == media.id) {
                update {
                    copy(
                        lyrics = result,
                        lyricsLoading = false,
                        lyricsNotFound = result.isNullOrBlank()
                    )
                }
            }
        }
    }

    fun clearLyrics() {
        lyricsJob?.cancel()
        update { copy(lyrics = null, lyricsLoading = false, lyricsFor = null, lyricsNotFound = false) }
    }

    fun downloadMedia(media: BugeMedia) {
        val scheme = Uri.parse(media.uri).scheme?.lowercase()
        if (scheme == "content" || scheme == "file") return
        if (uiState.value.offline.any { it.id == media.id }) return
        if (media.id in uiState.value.downloading) return
        update { copy(downloading = downloading + media.id) }
        viewModelScope.launch {
            val result = runCatching { withContext(Dispatchers.IO) { downloadToFile(media) } }
            result.onSuccess { local ->
                repository.addOffline(local)
                update { copy(message = "Saved offline: ${media.title}") }
            }.onFailure {
                update { copy(message = it.message ?: "Download failed") }
            }
            update { copy(downloading = downloading - media.id) }
        }
    }

    fun removeOffline(media: BugeMedia) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(media.uri)
                    if (uri.scheme == "file") {
                        uri.path?.let { File(it).delete() }
                    }
                }
            }
            repository.removeOffline(media)
        }
    }

    fun createPlaylist(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch { repository.addPlaylist(Playlist(name = trimmed)) }
    }

    fun addMediaToPlaylist(playlistId: String, media: BugeMedia) {
        viewModelScope.launch { repository.addToPlaylist(playlistId, media) }
    }

    fun removePlaylist(playlist: Playlist) {
        viewModelScope.launch { repository.removePlaylist(playlist.id) }
    }

    fun removeFromPlaylist(playlistId: String, media: BugeMedia) {
        viewModelScope.launch { repository.removeFromPlaylist(playlistId, media) }
    }

    fun importPlaylist(url: String, name: String) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val text = OnlineMusicRepository.fetchText(trimmed)
                    OnlineMusicRepository.parsePlaylist(text)
                }
            }
            result.onSuccess { items ->
                if (items.isEmpty()) {
                    update { copy(message = "No playable tracks found in playlist") }
                } else {
                    val fallback = Uri.parse(trimmed).host?.takeIf { it.isNotBlank() } ?: "Imported playlist"
                    val playlistName = name.ifBlank { fallback }
                    repository.addPlaylist(Playlist(name = playlistName, items = items, remoteUrl = trimmed))
                    update { copy(message = "Playlist imported: $playlistName") }
                }
            }.onFailure {
                update { copy(message = it.message ?: "Unable to import playlist") }
            }
        }
    }

    fun setEqualizerPreset(index: Int) = AudioEffects.setPreset(index)
    fun setEqualizerBand(index: Int, level: Int) = AudioEffects.setBand(index, level)

    suspend fun exportData(): String = repository.exportData()

    fun importData(value: String) {
        viewModelScope.launch {
            runCatching { repository.importData(value) }
                .onSuccess { update { copy(message = "Data imported") } }
                .onFailure { update { copy(message = it.message ?: "Unable to import data") } }
        }
    }

    fun consumeMessage() = update { copy(message = null) }

    fun setVolume(volume: Float) = connection.setVolume(volume)
    fun togglePlay() = connection.togglePlay()
    fun seekTo(position: Long) = connection.seekTo(position)
    fun seekBy(delta: Long) = connection.seekBy(delta)
    fun next() = connection.next()
    fun previous() = connection.previous()
    fun setSpeed(speed: Float) = connection.setSpeed(speed)
    fun toggleShuffle() = connection.toggleShuffle()
    fun cycleRepeat() = connection.cycleRepeat()

    fun clearQueue() {
        connection.clear()
        viewModelScope.launch { repository.saveQueue(emptyList()) }
    }

    fun toggleFavorite(media: BugeMedia) = viewModelScope.launch { repository.toggleFavorite(media) }
    fun removeRecent(media: BugeMedia) = viewModelScope.launch { repository.removeRecent(media) }
    fun clearRecent() = viewModelScope.launch { repository.clearRecent() }

    fun scanLibrary() = viewModelScope.launch {
        update { copy(isScanning = true) }
        val files = MediaScanner.scan(getApplication())
        update { copy(library = files, isScanning = false) }
    }

    fun completeOnboarding() = viewModelScope.launch { repository.completeOnboarding() }

    fun saveSettings(settings: UserSettings) = viewModelScope.launch {
        repository.saveSettings(settings)
        applyLocale(settings.language)
    }

    private fun trackListeningStats(snapshot: PlayerSnapshot) {
        if (!snapshot.isPlaying) {
            lastStatsTick = 0L
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (lastStatsTick > 0L) {
            val delta = now - lastStatsTick
            if (delta in 0..2_000) pendingListeningMs += delta
        }
        lastStatsTick = now
        if (pendingListeningMs >= 5_000) {
            val batch = pendingListeningMs
            pendingListeningMs = 0L
            viewModelScope.launch { repository.addListeningTime(batch) }
        }
    }

    private fun downloadToFile(media: BugeMedia): BugeMedia {
        val base = getApplication<Application>().getExternalFilesDir("offline")
            ?: File(getApplication<Application>().filesDir, "offline")
        if (!base.exists()) base.mkdirs()
        val extension = media.uri.substringBefore('?').substringAfterLast('.', "mp3")
            .take(5)
            .lowercase()
            .filter { it.isLetterOrDigit() }
            .ifBlank { "mp3" }
        val safeName = media.title.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(60).ifBlank { "media" }
        val target = File(base, "${safeName}-${media.id.take(8)}.$extension")
        val connection = (URL(media.uri).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "BugePlayer/1.0")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Download failed: HTTP $code")
            var copied = 0L
            connection.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        copied += count
                        if (copied > 512L * 1024L * 1024L) throw IllegalStateException("File is larger than 512 MB")
                        output.write(buffer, 0, count)
                    }
                }
            }
            return media.copy(uri = Uri.fromFile(target).toString())
        } finally {
            connection.disconnect()
        }
    }

    private fun resolveVideoFrame(media: BugeMedia) {
        val isVideo = isVideoMedia(media)
        if (!isVideo) {
            if (uiState.value.videoFrameFor != null) update { copy(videoFrame = null, videoFrameFor = null) }
            return
        }
        if (uiState.value.videoFrameFor == media.id) return
        update { copy(videoFrame = null, videoFrameFor = media.id) }
        viewModelScope.launch(Dispatchers.IO) {
            val frame = ArtworkPalette.firstVideoFrame(getApplication(), media.uri)
            withContext(Dispatchers.Main) {
                if (uiState.value.player.current?.id == media.id) update { copy(videoFrame = frame, videoFrameFor = media.id) }
            }
        }
    }

    private fun isVideoMedia(media: BugeMedia): Boolean =
        media.kind == MediaKind.VIDEO || media.uri.lowercase().let {
            it.contains(".mp4") || it.contains(".mkv") || it.contains(".webm") || it.contains(".m3u8")
        }

    private fun applyLocale(language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getApplication<Application>().getSystemService(android.app.LocaleManager::class.java)
                .applicationLocales = LocaleList.forLanguageTags(language.localeTag)
        }
    }

    private fun update(transform: BugeUiState.() -> BugeUiState) {
        _uiState.value = _uiState.value.transform()
    }

    override fun onCleared() {
        sleepJob?.cancel()
        onlineJob?.cancel()
        lyricsJob?.cancel()
        connection.release()
        super.onCleared()
    }
}
