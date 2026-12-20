package com.buge.player

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.buge.player.media.ExternalMediaIntent
import com.buge.player.ui.BugeApp
import com.buge.player.ui.BugeViewModel
import com.buge.player.ui.theme.BugeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: BugeViewModel by viewModels()
    private val mediaPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) viewModel.scanLibrary()
    }
    private val exportData = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri ?: return@registerForActivityResult
        lifecycleScope.launch {
            runCatching {
                val content = viewModel.exportData()
                contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
            }
        }
    }
    private val importData = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@registerForActivityResult
        lifecycleScope.launch {
            val text = runCatching {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!text.isNullOrBlank()) viewModel.importData(text)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consumeExternalMediaIntent(intent)
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(state.settings.keepScreenOn, state.player.isPlaying) {
                if (state.settings.keepScreenOn && state.player.isPlaying) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            BugeTheme(settings = state.settings) {
                BugeApp(
                    state = state,
                    player = viewModel.player.collectAsStateWithLifecycle().value,
                    onPlay = viewModel::play,
                    onTogglePlay = viewModel::togglePlay,
                    onSeek = viewModel::seekTo,
                    onSeekBy = viewModel::seekBy,
                    onNext = viewModel::next,
                    onPrevious = viewModel::previous,
                    onSpeed = viewModel::setSpeed,
                    onShuffle = viewModel::toggleShuffle,
                    onRepeat = viewModel::cycleRepeat,
                    onVolume = viewModel::setVolume,
                    onSleepTimer = viewModel::setSleepTimer,
                    onFavorite = viewModel::toggleFavorite,
                    onAddQueue = viewModel::addToQueue,
                    onPlayNext = viewModel::playNext,
                    onRemoveFromQueue = viewModel::removeFromQueue,
                    onMoveInQueue = viewModel::moveInQueue,
                    onClearQueue = viewModel::clearQueue,
                    onResumeSession = viewModel::resumeSession,
                    onRemoveRecent = viewModel::removeRecent,
                    onClearRecent = viewModel::clearRecent,
                    onSaveSettings = viewModel::saveSettings,
                    onCompleteOnboarding = viewModel::completeOnboarding,
                    onScanLibrary = ::requestMediaPermission,
                    onDismissExternalPlayer = viewModel::dismissExternalPlayer,
                    onSearchOnline = viewModel::searchOnline,
                    onClearOnlineSearch = viewModel::clearOnlineSearch,
                    onLoadLyrics = viewModel::loadLyrics,
                    onClearLyrics = viewModel::clearLyrics,
                    onDownload = viewModel::downloadMedia,
                    onRemoveOffline = viewModel::removeOffline,
                    onCreatePlaylist = viewModel::createPlaylist,
                    onAddMediaToPlaylist = viewModel::addMediaToPlaylist,
                    onRemovePlaylist = viewModel::removePlaylist,
                    onImportPlaylist = viewModel::importPlaylist,
                    onSetEqualizerPreset = viewModel::setEqualizerPreset,
                    onSetEqualizerBand = viewModel::setEqualizerBand,
                    onExportData = { exportData.launch("buge-player-backup.json") },
                    onImportData = { importData.launch(arrayOf("*/*")) },
                    onCheckForUpdates = {
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/BugeStudioTeam/Buge-Player/releases/latest")))
                        }
                    },
                    onConsumeMessage = viewModel::consumeMessage
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeExternalMediaIntent(intent)
    }

    private fun consumeExternalMediaIntent(intent: Intent?) {
        val media = ExternalMediaIntent.toBugeMedia(this, intent) ?: return
        viewModel.openExternalMedia(media)
    }

    private fun requestMediaPermission() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            viewModel.scanLibrary()
        } else {
            mediaPermission.launch(permissions)
        }
    }
}
