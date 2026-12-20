@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.buge.player.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.lazy.itemsIndexed as listItemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.buge.player.BuildConfig
import com.buge.player.data.AppLanguage
import com.buge.player.data.AppTheme
import com.buge.player.data.BugeMedia
import com.buge.player.data.MediaKind
import com.buge.player.data.ListeningStats
import com.buge.player.data.EqualizerState
import com.buge.player.data.Playlist
import com.buge.player.data.PlayerSnapshot
import com.buge.player.data.RadioStations
import com.buge.player.data.UserSettings
import com.buge.player.data.VideoScale
import com.buge.player.ui.theme.BugeMotion
import com.buge.player.ui.theme.BugeTheme
import com.buge.player.util.ArtworkPalette
import com.buge.player.util.MediaFileSharer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max

enum class Destination { HOME, LIBRARY, SEARCH, RADIO, SETTINGS }

private enum class SortMode { TITLE, ARTIST, DURATION, ADDED }

private enum class LibraryFilter { ALL, AUDIO, VIDEO, OFFLINE }

private enum class AppearanceDialog { THEME, LANGUAGE }

private val Destinations = listOf(
    Triple(Destination.HOME, Icons.Outlined.Home, "home"),
    Triple(Destination.LIBRARY, Icons.Outlined.LibraryMusic, "library"),
    Triple(Destination.SEARCH, Icons.Outlined.Search, "search"),
    Triple(Destination.RADIO, Icons.Outlined.Radio, "radio"),
    Triple(Destination.SETTINGS, Icons.Outlined.Settings, "settings")
)

@Composable
fun BugeApp(
    state: BugeUiState,
    player: Player?,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSpeed: (Float) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onVolume: (Float) -> Unit,
    onSleepTimer: (Int?) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onRemoveFromQueue: (BugeMedia) -> Unit,
    onMoveInQueue: (Int, Int) -> Unit,
    onClearQueue: () -> Unit,
    onResumeSession: () -> Unit,
    onRemoveRecent: (BugeMedia) -> Unit,
    onClearRecent: () -> Unit,
    onSaveSettings: (UserSettings) -> Unit,
    onCompleteOnboarding: () -> Unit,
    onScanLibrary: () -> Unit,
    onDismissExternalPlayer: () -> Unit,
    onSearchOnline: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onLoadLyrics: (BugeMedia) -> Unit,
    onClearLyrics: () -> Unit,
    onDownload: (BugeMedia) -> Unit,
    onRemoveOffline: (BugeMedia) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddMediaToPlaylist: (String, BugeMedia) -> Unit,
    onRemovePlaylist: (Playlist) -> Unit,
    onImportPlaylist: (String, String) -> Unit,
    onSetEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBand: (Int, Int) -> Unit,
    onExportData: () -> Unit,
    onImportData: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onConsumeMessage: () -> Unit
) {
    val text = remember(state.settings.language) { AppText(state.settings.language) }
    var destination by rememberSaveable { mutableStateOf(Destination.HOME) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var showNetworkDialog by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showImportPlaylist by rememberSaveable { mutableStateOf(false) }
    var playlistTarget by remember { mutableStateOf<BugeMedia?>(null) }
    val snackbar = remember { SnackbarHostState() }
    var welcomeExiting by rememberSaveable { mutableStateOf(false) }
    val playAndShow: (BugeMedia, List<BugeMedia>) -> Unit = { media, queue ->
        onPlay(media, queue)
        showPlayer = true
    }

    if (state.onboardingCompleted == false && state.externalOpenMedia == null) {
        LaunchedEffect(welcomeExiting) {
            if (welcomeExiting) {
                delay(520)
                onCompleteOnboarding()
            }
        }
        Box(Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = !welcomeExiting,
                exit = fadeOut(animationSpec = tween(BugeMotion.Medium3, easing = BugeMotion.EmphasizedAccelerate)) +
                    scaleOut(targetScale = .90f, animationSpec = tween(BugeMotion.Long2, easing = BugeMotion.EmphasizedAccelerate)),
                label = "welcome-exit"
            ) {
                WelcomeScreen(text = text, onBegin = { welcomeExiting = true })
            }
            AnimatedVisibility(visible = welcomeExiting, label = "welcome-afterglow") {
                WelcomeAfterglow()
            }
        }
        return
    }

    BackHandler(enabled = showPlayer && state.externalOpenMedia == null && !showNetworkDialog && !showQueue) {
        showPlayer = false
    }
    LaunchedEffect(state.player.error) {
        state.player.error?.let { snackbar.showSnackbar(it) }
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            onConsumeMessage()
        }
    }

    val recommendationPool = remember(state.favorites, state.recent, state.library, state.queue) {
        (state.favorites + state.recent + state.library + state.queue).distinctBy { it.uri }
    }

    BugeTheme(settings = state.settings) {
        if (showPlayer && state.player.current != null) {
            NowPlayingScreen(
                snapshot = state.player,
                player = player,
                videoFrame = state.videoFrame,
                favorite = state.favorites.any { it.uri == state.player.current.uri },
                queueCount = state.queue.size,
                recommendationPool = recommendationPool,
                sleepTimerMinutes = state.sleepTimerMinutes,
                sleepTimerRemainingMs = state.sleepTimerRemainingMs,
                text = text,
                onBack = { showPlayer = false },
                onPlayPause = onTogglePlay,
                onSeek = onSeek,
                onSeekBy = onSeekBy,
                onNext = onNext,
                onPrevious = onPrevious,
                onSpeed = onSpeed,
                onShuffle = onShuffle,
                onRepeat = onRepeat,
                onFavorite = { onFavorite(state.player.current) },
                onQueue = { showQueue = true },
                onPlayRecommendation = onPlay,
                onSleepTimer = onSleepTimer,
                onVolume = onVolume,
                lyrics = state.lyrics,
                lyricsLoading = state.lyricsLoading,
                lyricsNotFound = state.lyricsNotFound,
                onLoadLyrics = { state.player.current?.let(onLoadLyrics) },
                onClearLyrics = onClearLyrics
            )
        } else {
            AppShell(
                state = state,
                text = text,
                destination = destination,
                onDestination = { destination = it },
                snackbar = snackbar,
                onAddStream = { showNetworkDialog = true },
                onOpenPlayer = { showPlayer = true },
                onOpenQueue = { showQueue = true },
                onTogglePlay = onTogglePlay,
                onPlay = playAndShow,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onRemoveRecent = onRemoveRecent,
                onResumeSession = onResumeSession,
                onScanLibrary = onScanLibrary,
                onSaveSettings = onSaveSettings,
                onClearQueue = onClearQueue,
                onClearRecent = onClearRecent,
                onSleepTimer = onSleepTimer,
                onSearchOnline = onSearchOnline,
                onClearOnlineSearch = onClearOnlineSearch,
                onDownload = onDownload,
                onRemoveOffline = onRemoveOffline,
                onCreatePlaylist = onCreatePlaylist,
                onAddToPlaylist = { media -> playlistTarget = media },
                onRemovePlaylist = onRemovePlaylist,
                onImportPlaylistRequest = { showImportPlaylist = true },
                onSetEqualizerPreset = onSetEqualizerPreset,
                onSetEqualizerBand = onSetEqualizerBand,
                onExportData = onExportData,
                onImportData = onImportData,
                onCheckForUpdates = onCheckForUpdates
            )
        }

        if (showNetworkDialog) {
            NetworkMediaDialog(text = text, onDismiss = { showNetworkDialog = false }) { media ->
                onPlay(media, state.queue + media)
                showNetworkDialog = false
                showPlayer = true
            }
        }
        if (showQueue) {
            QueueSheet(
                text = text,
                queue = state.queue,
                current = state.player.current,
                onPlay = { media, queue -> playAndShow(media, queue); showQueue = false },
                onClear = onClearQueue,
                onRemove = onRemoveFromQueue,
                onMove = onMoveInQueue,
                onDismiss = { showQueue = false }
            )
        }
        if (showImportPlaylist) {
            ImportPlaylistDialog(
                text = text,
                onDismiss = { showImportPlaylist = false },
                onImport = { url, name ->
                    onImportPlaylist(url, name)
                    showImportPlaylist = false
                }
            )
        }
        playlistTarget?.let { media ->
            AddToPlaylistDialog(
                text = text,
                playlists = state.playlists,
                onDismiss = { playlistTarget = null },
                onSelect = { playlist ->
                    onAddMediaToPlaylist(playlist.id, media)
                    playlistTarget = null
                }
            )
        }
        state.externalOpenMedia?.let { externalMedia ->
            ExternalMediaPlayerDialog(
                media = externalMedia,
                snapshot = state.player,
                player = player,
                text = text,
                onDismiss = onDismissExternalPlayer,
                onPlayPause = onTogglePlay,
                onSeek = onSeek,
                onSeekBy = onSeekBy
            )
        }
    }
}

@Composable
private fun AppShell(
    state: BugeUiState,
    text: AppText,
    destination: Destination,
    onDestination: (Destination) -> Unit,
    snackbar: SnackbarHostState,
    onAddStream: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenQueue: () -> Unit,
    onTogglePlay: () -> Unit,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onRemoveRecent: (BugeMedia) -> Unit,
    onResumeSession: () -> Unit,
    onScanLibrary: () -> Unit,
    onSaveSettings: (UserSettings) -> Unit,
    onClearQueue: () -> Unit,
    onClearRecent: () -> Unit,
    onSleepTimer: (Int?) -> Unit,
    onSearchOnline: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onDownload: (BugeMedia) -> Unit,
    onRemoveOffline: (BugeMedia) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddToPlaylist: (BugeMedia) -> Unit,
    onRemovePlaylist: (Playlist) -> Unit,
    onImportPlaylistRequest: () -> Unit,
    onSetEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBand: (Int, Int) -> Unit,
    onExportData: () -> Unit,
    onImportData: () -> Unit,
    onCheckForUpdates: () -> Unit
) {
    val current = state.player.current
    var showSortSheet by rememberSaveable { mutableStateOf(false) }
    var sortMode by rememberSaveable { mutableStateOf(SortMode.TITLE) }
    var gridView by rememberSaveable { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 720.dp
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                BugeNavigationRail(
                    destination = destination,
                    text = text,
                    onSelect = onDestination
                )
            }
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    BugeTopBar(
                        destination = destination,
                        text = text,
                        title = destinationTitle(destination, text),
                        queueCount = state.queue.size,
                        showQueue = current != null || state.queue.isNotEmpty(),
                        onQueue = onOpenQueue,
                        onSort = { showSortSheet = true }
                    )
                },
                bottomBar = {
                    if (!wide) {
                        Column {
                            AnimatedVisibility(
                                visible = current != null,
                                enter = slideInVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { it / 2 } + fadeIn(),
                                exit = slideOutVertically(animationSpec = tween(BugeMotion.Short4, easing = BugeMotion.StandardAccelerate)) { it / 2 } + fadeOut()
                            ) {
                                Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    MiniPlayer(
                                        snapshot = state.player,
                                        videoFrame = state.videoFrame,
                                        text = text,
                                        onOpen = onOpenPlayer,
                                        onTogglePlay = onTogglePlay,
                                        onClose = onClearQueue
                                    )
                                }
                            }
                            BugeNavigationBar(destination = destination, text = text, onSelect = onDestination)
                        }
                    }
                },
                floatingActionButton = {
                    if (destination != Destination.SETTINGS) {
                        val fabLift by animateDpAsState(
                            targetValue = if (current != null) 84.dp else 0.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "fab-lift"
                        )
                        Box(Modifier.padding(bottom = fabLift)) {
                            BugeAddFab(
                                text = text,
                                onAddStream = onAddStream,
                                onScanLibrary = onScanLibrary,
                                onImportPlaylist = onImportPlaylistRequest
                            )
                        }
                    }
                },
                snackbarHost = { SnackbarHost(snackbar) }
            ) { padding ->
                if (wide) {
                    Column(Modifier.fillMaxSize().padding(padding).navigationBarsPadding()) {
                        Box(Modifier.weight(1f)) {
                            DestinationHost(
                                modifier = Modifier.fillMaxSize(),
                                state = state,
                                text = text,
                                destination = destination,
                                sortMode = sortMode,
                                gridView = gridView,
                                onSortMode = { sortMode = it },
                                onGridView = { gridView = it },
                                onPlay = onPlay,
                                onFavorite = onFavorite,
                                onAddQueue = onAddQueue,
                                onPlayNext = onPlayNext,
                                onRemoveRecent = onRemoveRecent,
                                onResumeSession = onResumeSession,
                                onSaveSettings = onSaveSettings,
                                onSleepTimer = onSleepTimer,
                                onClearRecent = onClearRecent,
                                onSearchOnline = onSearchOnline,
                                onClearOnlineSearch = onClearOnlineSearch,
                                onDownload = onDownload,
                                onRemoveOffline = onRemoveOffline,
                                onCreatePlaylist = onCreatePlaylist,
                                onAddToPlaylist = onAddToPlaylist,
                                onRemovePlaylist = onRemovePlaylist,
                                onSetEqualizerPreset = onSetEqualizerPreset,
                                onSetEqualizerBand = onSetEqualizerBand,
                                onExportData = onExportData,
                                onImportData = onImportData,
                                onCheckForUpdates = onCheckForUpdates
                            )
                        }
                        AnimatedVisibility(visible = current != null) {
                            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                MiniPlayer(
                                    snapshot = state.player,
                                    videoFrame = state.videoFrame,
                                    text = text,
                                    onOpen = onOpenPlayer,
                                    onTogglePlay = onTogglePlay,
                                    onClose = onClearQueue
                                )
                            }
                        }
                    }
                } else {
                    DestinationHost(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        state = state,
                        text = text,
                        destination = destination,
                        sortMode = sortMode,
                        gridView = gridView,
                        onSortMode = { sortMode = it },
                        onGridView = { gridView = it },
                        onPlay = onPlay,
                        onFavorite = onFavorite,
                        onAddQueue = onAddQueue,
                        onPlayNext = onPlayNext,
                        onRemoveRecent = onRemoveRecent,
                        onResumeSession = onResumeSession,
                        onSaveSettings = onSaveSettings,
                        onSleepTimer = onSleepTimer,
                        onClearRecent = onClearRecent,
                        onSearchOnline = onSearchOnline,
                        onClearOnlineSearch = onClearOnlineSearch,
                        onDownload = onDownload,
                        onRemoveOffline = onRemoveOffline,
                        onCreatePlaylist = onCreatePlaylist,
                        onAddToPlaylist = onAddToPlaylist,
                        onRemovePlaylist = onRemovePlaylist,
                        onSetEqualizerPreset = onSetEqualizerPreset,
                        onSetEqualizerBand = onSetEqualizerBand,
                        onExportData = onExportData,
                        onImportData = onImportData,
                        onCheckForUpdates = onCheckForUpdates
                    )
                }
            }
        }
    }
    if (showSortSheet) {
        SortAndViewSheet(
            text = text,
            sortMode = sortMode,
            gridView = gridView,
            onSortMode = { sortMode = it },
            onGridView = { gridView = it },
            onDismiss = { showSortSheet = false }
        )
    }
}

private fun destinationTitle(destination: Destination, text: AppText): String = when (destination) {
    Destination.HOME -> ""
    Destination.LIBRARY -> text.library
    Destination.SEARCH -> text.searchOnline
    Destination.RADIO -> text.radio
    Destination.SETTINGS -> text.settings
}

private fun destinationLabel(key: String, text: AppText): String = when (key) {
    "library" -> text.library
    "search" -> text.searchOnline
    "radio" -> text.radio
    "settings" -> text.settings
    else -> text.home
}

@Composable
private fun BugeTopBar(
    destination: Destination,
    text: AppText,
    title: String,
    queueCount: Int,
    showQueue: Boolean,
    onQueue: () -> Unit,
    onSort: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            if (title.isNotBlank()) {
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        navigationIcon = {
            Box(Modifier.padding(start = 16.dp)) {
                BrandMark(Modifier.size(36.dp))
            }
        },
        actions = {
            if (destination != Destination.SETTINGS) {
                if (destination == Destination.LIBRARY) {
                    IconButton(onClick = onSort) {
                        Icon(Icons.Outlined.Tune, text.sortAndView)
                    }
                }
                if (showQueue) {
                    BadgedBox(
                        badge = {
                            if (queueCount > 0) Badge { Text(queueCount.toString()) }
                        }
                    ) {
                        IconButton(onClick = onQueue) {
                            Icon(Icons.Outlined.QueueMusic, text.queue)
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
private fun BugeAddFab(
    text: AppText,
    onAddStream: () -> Unit,
    onScanLibrary: () -> Unit,
    onImportPlaylist: () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    BackHandler(expanded) { expanded = false }
    Box(contentAlignment = Alignment.BottomEnd) {
        FloatingActionButtonMenu(
            modifier = Modifier.align(Alignment.BottomEnd),
            expanded = expanded,
            button = {
                val positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                    positioning = if (expanded) TooltipAnchorPosition.Start else TooltipAnchorPosition.Above
                )
                TooltipBox(
                    positionProvider = positionProvider,
                    tooltip = {
                        PlainTooltip {
                            Text(if (expanded) text.close else text.addMedia)
                        }
                    },
                    state = rememberTooltipState()
                ) {
                    ToggleFloatingActionButton(
                        modifier = Modifier.animateFloatingActionButton(visible = true, alignment = Alignment.BottomEnd),
                        checked = expanded,
                        onCheckedChange = { expanded = it }
                    ) {
                        val imageVector = if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add
                        Icon(
                            painter = rememberVectorPainter(imageVector),
                            contentDescription = text.addMedia,
                            modifier = with(ToggleFloatingActionButtonDefaults) {
                                Modifier.animateIcon({ checkedProgress })
                            }
                        )
                    }
                }
            }
        ) {
            FloatingActionButtonMenuItem(
                onClick = { expanded = false; onAddStream() },
                icon = { Icon(Icons.Outlined.AddLink, null) },
                text = { Text(text.addStream) }
            )
            FloatingActionButtonMenuItem(
                onClick = { expanded = false; onScanLibrary() },
                icon = { Icon(Icons.Outlined.Search, null) },
                text = { Text(text.scanDevice) }
            )
            FloatingActionButtonMenuItem(
                onClick = { expanded = false; onImportPlaylist() },
                icon = { Icon(Icons.Outlined.PlaylistPlay, null) },
                text = { Text(text.importPlaylist) }
            )
        }
    }
}

@Composable
private fun BugeNavigationBar(
    destination: Destination,
    text: AppText,
    onSelect: (Destination) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Destinations.forEach { (item, icon, key) ->
            val label = destinationLabel(key, text)
            NavigationBarItem(
                selected = destination == item,
                onClick = { onSelect(item) },
                icon = { Icon(icon, label) },
                label = {
                    Text(
                        label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.basicMarquee()
                    )
                }
            )
        }
    }
}

@Composable
private fun BugeNavigationRail(
    destination: Destination,
    text: AppText,
    onSelect: (Destination) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxHeight()
    ) {
        Destinations.forEach { (item, icon, key) ->
            val label = destinationLabel(key, text)
            NavigationRailItem(
                selected = destination == item,
                onClick = { onSelect(item) },
                icon = { Icon(icon, label) },
                label = {
                    Text(
                        label,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.basicMarquee()
                    )
                },
                alwaysShowLabel = true
            )
        }
    }
}

@Composable
private fun DestinationHost(
    modifier: Modifier,
    state: BugeUiState,
    text: AppText,
    destination: Destination,
    sortMode: SortMode,
    gridView: Boolean,
    onSortMode: (SortMode) -> Unit,
    onGridView: (Boolean) -> Unit,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onRemoveRecent: (BugeMedia) -> Unit,
    onResumeSession: () -> Unit,
    onSaveSettings: (UserSettings) -> Unit,
    onSleepTimer: (Int?) -> Unit,
    onClearRecent: () -> Unit,
    onSearchOnline: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onDownload: (BugeMedia) -> Unit,
    onRemoveOffline: (BugeMedia) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddToPlaylist: (BugeMedia) -> Unit,
    onRemovePlaylist: (Playlist) -> Unit,
    onSetEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBand: (Int, Int) -> Unit,
    onExportData: () -> Unit,
    onImportData: () -> Unit,
    onCheckForUpdates: () -> Unit
) {
    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(animationSpec = tween(BugeMotion.Medium2, easing = BugeMotion.EmphasizedDecelerate)) +
                slideInHorizontally(animationSpec = tween(BugeMotion.Medium3, easing = BugeMotion.EmphasizedDecelerate)) { it / 10 } +
                scaleIn(initialScale = .97f, animationSpec = tween(BugeMotion.Medium3, easing = BugeMotion.EmphasizedDecelerate)))
                .togetherWith(
                    fadeOut(animationSpec = tween(BugeMotion.Short4, easing = BugeMotion.EmphasizedAccelerate)) +
                        slideOutHorizontally(animationSpec = tween(BugeMotion.Medium2, easing = BugeMotion.EmphasizedAccelerate)) { -it / 14 } +
                        scaleOut(targetScale = .99f, animationSpec = tween(BugeMotion.Medium2, easing = BugeMotion.EmphasizedAccelerate))
                )
                .using(SizeTransform(clip = false))
        },
        label = "destination"
    ) { screen ->
        when (screen) {
            Destination.HOME -> HomeScreen(
                modifier = modifier,
                state = state,
                text = text,
                stats = state.stats,
                onPlay = onPlay,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onRemoveRecent = onRemoveRecent,
                onResumeSession = onResumeSession,
                onAddToPlaylist = onAddToPlaylist
            )
            Destination.LIBRARY -> LibraryScreen(
                modifier = modifier,
                state = state,
                text = text,
                sortMode = sortMode,
                gridView = gridView,
                onPlay = onPlay,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onDownload = onDownload,
                onRemoveOffline = onRemoveOffline,
                onCreatePlaylist = onCreatePlaylist,
                onAddToPlaylist = onAddToPlaylist,
                onRemovePlaylist = onRemovePlaylist
            )
            Destination.SEARCH -> SearchScreen(
                modifier = modifier,
                state = state,
                text = text,
                onSearchOnline = onSearchOnline,
                onClearOnlineSearch = onClearOnlineSearch,
                onPlay = onPlay,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onDownload = onDownload,
                onAddToPlaylist = onAddToPlaylist
            )
            Destination.RADIO -> RadioScreen(
                modifier = modifier,
                state = state,
                text = text,
                onPlay = onPlay,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onAddToPlaylist = onAddToPlaylist
            )
            Destination.SETTINGS -> SettingsScreen(
                modifier = modifier,
                settings = state.settings,
                equalizer = state.equalizer,
                sleepTimerMinutes = state.sleepTimerMinutes,
                sleepTimerRemainingMs = state.sleepTimerRemainingMs,
                recentCount = state.recent.size,
                text = text,
                onSave = onSaveSettings,
                onSleepTimer = onSleepTimer,
                onClearRecent = onClearRecent,
                onSetEqualizerPreset = onSetEqualizerPreset,
                onSetEqualizerBand = onSetEqualizerBand,
                onExportData = onExportData,
                onImportData = onImportData,
                onCheckForUpdates = onCheckForUpdates
            )
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Outlined.GraphicEq,
                null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxSize(.58f)
            )
        }
    }
}

@Composable
private fun WelcomeAfterglow() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(contentAlignment = Alignment.Center) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(112.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.GraphicEq, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(56.dp))
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(text: AppText, onBegin: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(Modifier.size(56.dp))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Buge Player", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text.welcomeEyebrow,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
                Column {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.15f)
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Icon(
                            Icons.Outlined.PlayArrow,
                            null,
                            modifier = Modifier.align(Alignment.Center).size(76.dp),
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                    Text(text.welcomeTitle, style = MaterialTheme.typography.displaySmall, lineHeight = 44.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text.welcomeBody,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text(text.welcomeFeatureOne) },
                            leadingIcon = { Icon(Icons.Outlined.AddLink, null, modifier = Modifier.size(18.dp)) }
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text(text.welcomeFeatureTwo) },
                            leadingIcon = { Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    Button(
                        onClick = onBegin,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Outlined.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text(text.welcomeStart)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    state: BugeUiState,
    text: AppText,
    stats: ListeningStats,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onRemoveRecent: (BugeMedia) -> Unit,
    onResumeSession: () -> Unit,
    onAddToPlaylist: (BugeMedia) -> Unit
) {
    val picks = remember(state.favorites, state.recent, state.library) {
        (state.favorites + state.recent + state.library)
            .distinctBy { it.uri }
            .shuffled()
            .take(6)
    }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroCard(
                snapshot = state.player,
                text = text,
                favoritesCount = state.favorites.size,
                recentCount = state.recent.size,
                libraryCount = state.library.size,
                queueCount = state.queue.size
            )
        }
        item { ListeningRecapCard(text = text, stats = stats) }
        if (state.player.current == null && state.queue.isNotEmpty()) {
            item {
                ResumeSessionCard(text = text, count = state.queue.size, onResume = onResumeSession)
            }
        }
        if (picks.isNotEmpty()) {
            item {
                RandomPicksSection(
                    picks = picks,
                    text = text,
                    activeUri = state.player.current?.uri,
                    onPlay = { selected -> onPlay(selected, picks) }
                )
            }
        }
        item { SectionHeading(text.favorites, state.favorites.size) }
        if (state.favorites.isEmpty()) {
            item { EmptyCard(text.noFavorites, Icons.Outlined.FavoriteBorder) }
        } else {
            listItems(state.favorites, key = { "home-fav-${it.id}" }) { media ->
                MediaRow(
                    media = media,
                    active = state.player.current?.uri == media.uri,
                    favorite = true,
                    text = text,
                    onPlay = { onPlay(media, state.favorites) },
                    onFavorite = { onFavorite(media) },
                    onAddQueue = { onAddQueue(media) },
                    onPlayNext = { onPlayNext(media) },
                    onAddToPlaylist = { onAddToPlaylist(media) }
                )
            }
        }
        item { SectionHeading(text.recent, state.recent.size) }
        if (state.recent.isEmpty()) {
            item { EmptyCard(text.noRecent, Icons.Outlined.PlaylistPlay) }
        } else {
            listItems(state.recent.take(10), key = { "recent-${it.id}" }) { media ->
                MediaRow(
                    media = media,
                    active = state.player.current?.uri == media.uri,
                    favorite = state.favorites.any { it.uri == media.uri },
                    text = text,
                    onPlay = { onPlay(media, state.recent) },
                    onFavorite = { onFavorite(media) },
                    onAddQueue = { onAddQueue(media) },
                    onPlayNext = { onPlayNext(media) },
                    onRemoveRecent = { onRemoveRecent(media) },
                    onAddToPlaylist = { onAddToPlaylist(media) }
                )
            }
        }
    }
}

@Composable
private fun ListeningRecapCard(text: AppText, stats: ListeningStats) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Icon(
                        Icons.Outlined.GraphicEq,
                        null,
                        modifier = Modifier.padding(9.dp).size(20.dp),
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(text.listeningRecap, style = MaterialTheme.typography.titleMedium)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RecapStat(text.totalListening, formatTime(stats.totalMs), Modifier.weight(1f))
                RecapStat(text.tracksPlayed, stats.tracksPlayed.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RecapStat(label: String, value: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = modifier) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ResumeSessionCard(text: AppText, count: Int, onResume: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(
                        Icons.Outlined.PlaylistPlay,
                        null,
                        modifier = Modifier.padding(10.dp).size(22.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(text.resumeSession, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text.resumeSummary(count),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = .75f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(onClick = onResume, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Outlined.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(text.resumeSession)
            }
        }
    }
}

@Composable
private fun HeroCard(
    snapshot: PlayerSnapshot,
    text: AppText,
    favoritesCount: Int,
    recentCount: Int,
    libraryCount: Int,
    queueCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 230.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrandMark(Modifier.size(50.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Buge Player", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            if (snapshot.current != null) text.nowPlaying else text.playerReady,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .72f)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                val current = snapshot.current
                if (current != null) {
                    Text(
                        current.title,
                        style = MaterialTheme.typography.headlineMedium,
                        lineHeight = 34.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        current.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f)
                    )
                } else {
                    Text(
                        text.heroTagline,
                        style = MaterialTheme.typography.headlineMedium,
                        lineHeight = 34.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .78f)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill(text.favorites, favoritesCount)
                    StatPill(text.recent, recentCount)
                    StatPill(text.deviceMedia, libraryCount)
                    StatPill(text.queue, queueCount)
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .08f)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                value.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .72f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RandomPicksSection(
    picks: List<BugeMedia>,
    text: AppText,
    activeUri: String?,
    onPlay: (BugeMedia) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(text.forYou, picks.size)
        Text(
            text.randomMediaHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        picks.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { media ->
                    RandomMediaCard(media, media.uri == activeUri, Modifier.weight(1f)) { onPlay(media) }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RandomMediaCard(media: BugeMedia, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val isVideo = isVideoMedia(media)
    var firstFrame by remember(media.id, media.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(media.id, media.uri, isVideo) {
        firstFrame = if (isVideo) ArtworkPalette.firstVideoFrame(context, media.uri) else null
    }
    ElevatedCard(
        modifier = modifier.aspectRatio(.80f),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (active) 3.dp else 1.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            if (firstFrame != null) {
                Image(
                    firstFrame!!.asImageBitmap(),
                    contentDescription = media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isVideo) Icons.Outlined.VideoLibrary else Icons.Outlined.MusicNote,
                        null,
                        modifier = Modifier.size(42.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = .82f)
            ) {
                Icon(
                    Icons.Outlined.PlayArrow,
                    null,
                    modifier = Modifier.padding(6.dp).size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                color = Color.Black.copy(alpha = .58f)
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        media.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        media.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = .78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    modifier: Modifier,
    state: BugeUiState,
    text: AppText,
    sortMode: SortMode,
    gridView: Boolean,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onDownload: (BugeMedia) -> Unit,
    onRemoveOffline: (BugeMedia) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddToPlaylist: (BugeMedia) -> Unit,
    onRemovePlaylist: (Playlist) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    var showCreatePlaylist by rememberSaveable { mutableStateOf(false) }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    val source = if (filter == LibraryFilter.OFFLINE) state.offline else state.library
    val filtered = remember(source, query, filter, sortMode) {
        val base = source.filter { media ->
            val matchesQuery = query.isBlank() ||
                media.title.contains(query, ignoreCase = true) ||
                media.artist.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                LibraryFilter.ALL, LibraryFilter.OFFLINE -> true
                LibraryFilter.AUDIO -> !isVideoMedia(media)
                LibraryFilter.VIDEO -> isVideoMedia(media)
            }
            matchesQuery && matchesFilter
        }
        when (sortMode) {
            SortMode.TITLE -> base.sortedBy { it.title.lowercase() }
            SortMode.ARTIST -> base.sortedBy { it.artist.lowercase() }
            SortMode.DURATION -> base.sortedByDescending { it.durationMs }
            SortMode.ADDED -> base.sortedByDescending { it.addedAt }
        }
    }
    val header: @Composable () -> Unit = {
        LibraryHeader(
            text = text,
            query = query,
            onQuery = { query = it },
            filter = filter,
            onFilter = { filter = it },
            total = source.size,
            scanning = state.isScanning,
            playlists = state.playlists,
            onOpenPlaylist = { selectedPlaylistId = it.id },
            onCreatePlaylist = { showCreatePlaylist = true }
        )
    }
    if (gridView) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { header() }
            if (filtered.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LibraryEmptyState(text = text, libraryEmpty = source.isEmpty(), offline = filter == LibraryFilter.OFFLINE)
                }
            } else {
                gridItems(filtered, key = { it.id }) { media ->
                    MediaGridCard(
                        media = media,
                        active = state.player.current?.uri == media.uri,
                        favorite = state.favorites.any { it.uri == media.uri },
                        text = text,
                        onPlay = { onPlay(media, filtered) },
                        onFavorite = { onFavorite(media) },
                        onAddQueue = { onAddQueue(media) },
                        onPlayNext = { onPlayNext(media) },
                        onDownload = if (filter != LibraryFilter.OFFLINE) { { onDownload(media) } } else null,
                        onRemoveOffline = if (filter == LibraryFilter.OFFLINE) { { onRemoveOffline(media) } } else null,
                        onAddToPlaylist = { onAddToPlaylist(media) }
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { header() }
            if (filtered.isEmpty()) {
                item { LibraryEmptyState(text = text, libraryEmpty = source.isEmpty(), offline = filter == LibraryFilter.OFFLINE) }
            } else {
                listItems(filtered, key = { it.id }) { media ->
                    MediaRow(
                        media = media,
                        active = state.player.current?.uri == media.uri,
                        favorite = state.favorites.any { it.uri == media.uri },
                        text = text,
                        onPlay = { onPlay(media, filtered) },
                        onFavorite = { onFavorite(media) },
                        onAddQueue = { onAddQueue(media) },
                        onPlayNext = { onPlayNext(media) },
                        onDownload = if (filter != LibraryFilter.OFFLINE) { { onDownload(media) } } else null,
                        onRemoveOffline = if (filter == LibraryFilter.OFFLINE) { { onRemoveOffline(media) } } else null,
                        onAddToPlaylist = { onAddToPlaylist(media) }
                    )
                }
            }
        }
    }
    if (showCreatePlaylist) {
        CreatePlaylistDialog(
            text = text,
            onDismiss = { showCreatePlaylist = false },
            onCreate = {
                onCreatePlaylist(it)
                showCreatePlaylist = false
            }
        )
    }
    val activePlaylist = selectedPlaylistId?.let { id -> state.playlists.firstOrNull { it.id == id } }
    if (activePlaylist != null) {
        PlaylistSheet(
            text = text,
            playlist = activePlaylist,
            activeUri = state.player.current?.uri,
            favorites = state.favorites,
            onPlay = onPlay,
            onFavorite = onFavorite,
            onAddQueue = onAddQueue,
            onPlayNext = onPlayNext,
            onRemovePlaylist = {
                onRemovePlaylist(activePlaylist)
                selectedPlaylistId = null
            },
            onDismiss = { selectedPlaylistId = null }
        )
    }
}

@Composable
private fun LibraryHeader(
    text: AppText,
    query: String,
    onQuery: (String) -> Unit,
    filter: LibraryFilter,
    onFilter: (LibraryFilter) -> Unit,
    total: Int,
    scanning: Boolean,
    playlists: List<Playlist>,
    onOpenPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 4.dp)) {
        PlaylistsSection(
            text = text,
            playlists = playlists,
            onOpen = onOpenPlaylist,
            onCreate = onCreatePlaylist
        )
        SectionHeading(if (filter == LibraryFilter.OFFLINE) text.offline else text.deviceMedia, total)
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text.searchLibrary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { onQuery("") }) {
                        Icon(Icons.Filled.Close, text.close)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp)
        )
        val filterOptions = listOf(
            LibraryFilter.ALL to text.all,
            LibraryFilter.AUDIO to text.audio,
            LibraryFilter.VIDEO to text.video,
            LibraryFilter.OFFLINE to text.offline
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            filterOptions.forEachIndexed { index, (value, label) ->
                SegmentedButton(
                    selected = filter == value,
                    onClick = { onFilter(value) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = filterOptions.size),
                    icon = {},
                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
        if (scanning) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Text(text.scanning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PlaylistsSection(
    text: AppText,
    playlists: List<Playlist>,
    onOpen: (Playlist) -> Unit,
    onCreate: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(text.playlists, playlists.size)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElevatedCard(
                onClick = onCreate,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Add, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.width(6.dp))
                    Text(text.newPlaylist, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            playlists.forEach { playlist ->
                ElevatedCard(
                    onClick = { onOpen(playlist) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp).widthIn(max = 180.dp)) {
                        Text(playlist.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${playlist.items.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryEmptyState(text: AppText, libraryEmpty: Boolean, offline: Boolean) {
    EmptyState(
        icon = if (offline) Icons.Outlined.Download else if (libraryEmpty) Icons.Outlined.LibraryMusic else Icons.Outlined.Search,
        title = if (offline) text.offlineEmpty else if (libraryEmpty) text.emptyLibrary else text.noResults,
        subtitle = if (offline) text.download else if (libraryEmpty) text.scanDevice else text.searchLibrary
    )
}

@Composable
private fun MediaGridCard(
    media: BugeMedia,
    active: Boolean,
    favorite: Boolean,
    text: AppText,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onAddQueue: () -> Unit,
    onPlayNext: () -> Unit,
    onDownload: (() -> Unit)? = null,
    onRemoveOffline: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null
) {
    ElevatedCard(
        onClick = onPlay,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MediaGlyph(media, Modifier.size(40.dp))
                Spacer(Modifier.weight(1f))
                MediaMenuButton(
                    media = media,
                    favorite = favorite,
                    text = text,
                    onFavorite = onFavorite,
                    onAddQueue = onAddQueue,
                    onPlayNext = onPlayNext,
                    onDownload = onDownload,
                    onRemoveOffline = onRemoveOffline,
                    onAddToPlaylist = onAddToPlaylist
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                media.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${media.artist} · ${formatTime(media.durationMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MediaMenuButton(
    media: BugeMedia,
    favorite: Boolean,
    text: AppText,
    onFavorite: () -> Unit,
    onAddQueue: () -> Unit,
    onPlayNext: () -> Unit,
    onRemoveRecent: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
    onRemoveOffline: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.MoreVert, text.more)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(if (favorite) text.unfavorite else text.favorite) },
                leadingIcon = { Icon(if (favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, null) },
                onClick = { expanded = false; onFavorite() }
            )
            DropdownMenuItem(
                text = { Text(text.addToQueue) },
                leadingIcon = { Icon(Icons.Outlined.QueueMusic, null) },
                onClick = { expanded = false; onAddQueue() }
            )
            DropdownMenuItem(
                text = { Text(text.playNext) },
                leadingIcon = { Icon(Icons.Outlined.PlaylistPlay, null) },
                onClick = { expanded = false; onPlayNext() }
            )
            if (onAddToPlaylist != null) {
                DropdownMenuItem(
                    text = { Text(text.addToPlaylist) },
                    leadingIcon = { Icon(Icons.Outlined.PlaylistPlay, null) },
                    onClick = { expanded = false; onAddToPlaylist() }
                )
            }
            if (onDownload != null) {
                DropdownMenuItem(
                    text = { Text(text.download) },
                    leadingIcon = { Icon(Icons.Outlined.Download, null) },
                    onClick = { expanded = false; onDownload() }
                )
            }
            if (onRemoveOffline != null) {
                DropdownMenuItem(
                    text = { Text(text.removeOffline) },
                    leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null) },
                    onClick = { expanded = false; onRemoveOffline() }
                )
            }
            if (onRemoveRecent != null) {
                DropdownMenuItem(
                    text = { Text(text.removeRecent) },
                    leadingIcon = { Icon(Icons.Outlined.DeleteSweep, null) },
                    onClick = { expanded = false; onRemoveRecent() }
                )
            }
        }
    }
}

@Composable
private fun SortAndViewSheet(
    text: AppText,
    sortMode: SortMode,
    gridView: Boolean,
    onSortMode: (SortMode) -> Unit,
    onGridView: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text.sortAndView, style = MaterialTheme.typography.headlineSmall)
            AppearanceOptionRow(text.sortTitle, sortMode == SortMode.TITLE) { onSortMode(SortMode.TITLE) }
            AppearanceOptionRow(text.sortArtist, sortMode == SortMode.ARTIST) { onSortMode(SortMode.ARTIST) }
            AppearanceOptionRow(text.sortDuration, sortMode == SortMode.DURATION) { onSortMode(SortMode.DURATION) }
            AppearanceOptionRow(text.sortAdded, sortMode == SortMode.ADDED) { onSortMode(SortMode.ADDED) }
            HorizontalDivider()
            val viewOptions = listOf(false to text.viewList, true to text.viewGrid)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                viewOptions.forEachIndexed { index, (isGrid, label) ->
                    SegmentedButton(
                        selected = gridView == isGrid,
                        onClick = { onGridView(isGrid) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = viewOptions.size),
                        icon = {},
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    settings: UserSettings,
    equalizer: EqualizerState,
    sleepTimerMinutes: Int?,
    sleepTimerRemainingMs: Long?,
    recentCount: Int,
    text: AppText,
    onSave: (UserSettings) -> Unit,
    onSleepTimer: (Int?) -> Unit,
    onClearRecent: () -> Unit,
    onSetEqualizerPreset: (Int) -> Unit,
    onSetEqualizerBand: (Int, Int) -> Unit,
    onExportData: () -> Unit,
    onImportData: () -> Unit,
    onCheckForUpdates: () -> Unit
) {
    var appearanceDialog by remember { mutableStateOf<AppearanceDialog?>(null) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showEqualizerDialog by remember { mutableStateOf(false) }
    val sleepSummary = if (sleepTimerMinutes != null && sleepTimerRemainingMs != null) {
        text.sleepTimerEndsIn(formatTime(sleepTimerRemainingMs))
    } else {
        text.sleepTimerSummary
    }
    val equalizerSummary = if (equalizer.supported) {
        equalizer.presetNames.getOrNull(equalizer.currentPreset) ?: text.equalizer
    } else {
        text.equalizerUnavailable
    }
    Box(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { SettingsSection(text.appearance) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsActionCard(
                        title = text.theme,
                        summary = themeLabel(settings.theme, text),
                        icon = Icons.Outlined.Palette,
                        index = 0,
                        count = 4,
                        onClick = { appearanceDialog = AppearanceDialog.THEME }
                    )
                    SettingsActionCard(
                        title = text.language,
                        summary = settings.language.displayName,
                        icon = Icons.Outlined.Language,
                        index = 1,
                        count = 4,
                        onClick = { appearanceDialog = AppearanceDialog.LANGUAGE }
                    )
                    SettingSwitch(
                        label = text.pureBlack,
                        checked = settings.pureBlack,
                        index = 2,
                        count = 4,
                        icon = Icons.Outlined.Palette,
                        supportingText = text.pureBlackSummary
                    ) { onSave(settings.copy(pureBlack = it)) }
                    SettingSwitch(
                        label = text.systemFont,
                        checked = settings.useSystemFont,
                        index = 3,
                        count = 4,
                        icon = Icons.Outlined.Info,
                        supportingText = text.systemFontSummary
                    ) { onSave(settings.copy(useSystemFont = it)) }
                }
            }
            item { SettingsSection(text.playback) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingSwitch(
                        label = text.keepScreenOn,
                        checked = settings.keepScreenOn,
                        index = 0,
                        count = 4,
                        icon = Icons.Outlined.PlayArrow
                    ) { onSave(settings.copy(keepScreenOn = it)) }
                    SettingSwitch(
                        label = text.autoplay,
                        checked = settings.autoplay,
                        index = 1,
                        count = 4,
                        icon = Icons.Outlined.PlaylistPlay
                    ) { onSave(settings.copy(autoplay = it)) }
                    SettingsActionCard(
                        title = text.sleepTimer,
                        summary = sleepSummary,
                        icon = Icons.Outlined.Timer,
                        index = 2,
                        count = 4,
                        onClick = { showSleepDialog = true }
                    )
                    SettingsActionCard(
                        title = text.equalizer,
                        summary = equalizerSummary,
                        icon = Icons.Outlined.GraphicEq,
                        index = 3,
                        count = 4,
                        enabled = equalizer.supported,
                        onClick = { showEqualizerDialog = true }
                    )
                }
            }
            item { SettingsSection(text.library) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsActionCard(
                        title = text.exportData,
                        summary = text.exportDataSummary,
                        icon = Icons.Outlined.Share,
                        index = 0,
                        count = 3,
                        onClick = onExportData
                    )
                    SettingsActionCard(
                        title = text.importData,
                        summary = text.importDataSummary,
                        icon = Icons.Outlined.PlaylistPlay,
                        index = 1,
                        count = 3,
                        onClick = onImportData
                    )
                    SettingsActionCard(
                        title = text.clearRecent,
                        summary = text.clearRecentSummary,
                        icon = Icons.Outlined.DeleteSweep,
                        index = 2,
                        count = 3,
                        trailingText = if (recentCount > 0) recentCount.toString() else null,
                        enabled = recentCount > 0,
                        onClick = onClearRecent
                    )
                }
            }
            item { SettingsSection(text.about) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsActionCard(
                        title = text.checkUpdates,
                        summary = text.checkUpdatesSummary,
                        icon = Icons.Outlined.Share,
                        index = 0,
                        count = 2,
                        onClick = onCheckForUpdates
                    )
                    SettingsActionCard(
                        title = "Buge Player",
                        summary = "${text.versionLabel} ${BuildConfig.VERSION_NAME} · ${text.privacyNote}",
                        icon = Icons.Outlined.Info,
                        index = 1,
                        count = 2,
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }
        when (appearanceDialog) {
            AppearanceDialog.THEME -> ThemeSettingsDialog(settings, text, onSave) { appearanceDialog = null }
            AppearanceDialog.LANGUAGE -> LanguageSettingsDialog(settings, text, onSave) { appearanceDialog = null }
            null -> Unit
        }
        if (showSleepDialog) {
            SleepTimerDialog(sleepTimerMinutes, text, onSleepTimer) { showSleepDialog = false }
        }
        if (showEqualizerDialog) {
            EqualizerDialog(equalizer, text, onSetEqualizerPreset, onSetEqualizerBand) { showEqualizerDialog = false }
        }
        if (showAboutDialog) {
            AboutDialog(text) { showAboutDialog = false }
        }
    }
}

@Composable
private fun SettingsSection(label: String) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 10.dp)
    )
}

private fun groupCorners(index: Int, count: Int): List<Dp> {
    val outer = 24.dp
    val inner = 4.dp
    return when {
        count <= 1 -> listOf(outer, outer, outer, outer)
        index == 0 -> listOf(outer, outer, inner, inner)
        index == count - 1 -> listOf(inner, inner, outer, outer)
        else -> listOf(inner, inner, inner, inner)
    }
}

@Composable
private fun pressedGroupShape(index: Int, count: Int, interactionSource: MutableInteractionSource): RoundedCornerShape {
    val pressed by interactionSource.collectIsPressedAsState()
    val base = groupCorners(index, count)
    val outer = 24.dp
    val spec = spring<Dp>(stiffness = Spring.StiffnessMediumLow)
    val topStart by animateDpAsState(if (pressed) outer else base[0], spec, label = "topStart")
    val topEnd by animateDpAsState(if (pressed) outer else base[1], spec, label = "topEnd")
    val bottomEnd by animateDpAsState(if (pressed) outer else base[2], spec, label = "bottomEnd")
    val bottomStart by animateDpAsState(if (pressed) outer else base[3], spec, label = "bottomStart")
    return RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)
}

@Composable
private fun SettingsActionCard(
    title: String,
    summary: String,
    icon: ImageVector,
    index: Int,
    count: Int,
    trailingText: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = pressedGroupShape(index, count, interactionSource)
    val iconColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
    val titleColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    val summaryColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = summaryColor,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingText != null) {
                Spacer(Modifier.width(12.dp))
                Text(trailingText, style = MaterialTheme.typography.labelLarge, color = summaryColor)
            }
        }
    }
}

@Composable
private fun BugeSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, enabled: Boolean = true) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        }
    )
}

@Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    index: Int,
    count: Int,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    supportingText: String? = null,
    onChange: (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = pressedGroupShape(index, count, interactionSource)
    val labelColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    val supportColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    val iconColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Switch
            ) { onChange(!checked) }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = labelColor)
                if (supportingText != null) {
                    Text(supportingText, style = MaterialTheme.typography.bodySmall, color = supportColor)
                }
            }
            BugeSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
    }
}

@Composable
private fun AppearanceOptionRow(
    label: String,
    selected: Boolean,
    supportingText: String? = null,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (supportingText != null) {
                Text(
                    supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        RadioButton(selected = selected, onClick = onSelect)
    }
}

private fun themeLabel(theme: AppTheme, text: AppText): String = when (theme) {
    AppTheme.SYSTEM -> text.system
    AppTheme.LIGHT -> text.light
    AppTheme.DARK -> text.dark
}

@Composable
private fun ThemeSettingsDialog(
    settings: UserSettings,
    text: AppText,
    onSave: (UserSettings) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.theme) },
        text = {
            Column {
                AppTheme.entries.forEach { theme ->
                    AppearanceOptionRow(
                        label = themeLabel(theme, text),
                        selected = settings.theme == theme,
                        onSelect = { onSave(settings.copy(theme = theme)) }
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text.done) } }
    )
}

@Composable
private fun LanguageSettingsDialog(
    settings: UserSettings,
    text: AppText,
    onSave: (UserSettings) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.language) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
                listItems(AppLanguage.entries.toList(), key = { it.name }) { language ->
                    AppearanceOptionRow(
                        label = language.displayName,
                        selected = settings.language == language,
                        onSelect = { onSave(settings.copy(language = language)) }
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text.done) } }
    )
}

@Composable
private fun SleepTimerDialog(
    currentMinutes: Int?,
    text: AppText,
    onSleepTimer: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val options: List<Int?> = listOf(null, 5, 15, 30, 45, 60)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.sleepTimer) },
        text = {
            Column {
                options.forEach { minutes ->
                    AppearanceOptionRow(
                        label = text.sleepTimerLabel(minutes),
                        selected = currentMinutes == minutes,
                        onSelect = { onSleepTimer(minutes) }
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text.done) } }
    )
}

@Composable
private fun AboutDialog(text: AppText, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.about) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(Modifier.size(44.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Buge Player", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${text.versionLabel} ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(text.aboutDescription, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text.privacyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text.done) } }
    )
}

@Composable
private fun SectionHeading(title: String, count: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (count > 0) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    count.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyCard(message: String, icon: ImageVector) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Icon(
                    icon,
                    null,
                    modifier = Modifier.padding(10.dp).size(22.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyState(icon: ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(84.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, modifier = Modifier.size(38.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MediaRow(
    media: BugeMedia,
    active: Boolean,
    favorite: Boolean,
    text: AppText,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onAddQueue: () -> Unit,
    onPlayNext: () -> Unit,
    onRemoveRecent: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
    onRemoveOffline: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        shape = shape,
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().clip(shape).clickable(onClick = onPlay)
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaGlyph(media, Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    media.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${media.artist} · ${formatTime(media.durationMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MediaMenuButton(
                media = media,
                favorite = favorite,
                text = text,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onRemoveRecent = onRemoveRecent,
                onDownload = onDownload,
                onRemoveOffline = onRemoveOffline,
                onAddToPlaylist = onAddToPlaylist
            )
        }
    }
}

@Composable
private fun MediaGlyph(media: BugeMedia, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (isVideoMedia(media)) Icons.Outlined.VideoLibrary else Icons.Outlined.MusicNote,
            null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun MiniPlayer(
    snapshot: PlayerSnapshot,
    videoFrame: Bitmap?,
    text: AppText,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onClose: () -> Unit
) {
    val media = snapshot.current ?: return
    ElevatedCard(
        onClick = onOpen,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniProgressArtwork(media, videoFrame, snapshot, Modifier.size(46.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    media.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    media.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (snapshot.isBuffering) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.5.dp)
            } else {
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        if (snapshot.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        if (snapshot.isPlaying) text.pause else text.play
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, text.close)
            }
        }
    }
}

@Composable
private fun MiniProgressArtwork(
    media: BugeMedia,
    videoFrame: Bitmap?,
    snapshot: PlayerSnapshot,
    modifier: Modifier
) {
    val progress = if (snapshot.durationMs > 0) {
        (snapshot.positionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = .20f)
    val progressColor = MaterialTheme.colorScheme.primary
    Box(modifier, contentAlignment = Alignment.Center) {
        if (isVideoMedia(media) && videoFrame != null) {
            VideoPoster(videoFrame, Modifier.size(40.dp))
        } else {
            MediaGlyph(media, Modifier.size(40.dp))
        }
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
            if (progress > 0f) {
                drawArc(
                    progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun NowPlayingScreen(
    snapshot: PlayerSnapshot,
    player: Player?,
    videoFrame: Bitmap?,
    favorite: Boolean,
    queueCount: Int,
    recommendationPool: List<BugeMedia>,
    sleepTimerMinutes: Int?,
    sleepTimerRemainingMs: Long?,
    text: AppText,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSpeed: (Float) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavorite: () -> Unit,
    onQueue: () -> Unit,
    onPlayRecommendation: (BugeMedia, List<BugeMedia>) -> Unit,
    onSleepTimer: (Int?) -> Unit,
    onVolume: (Float) -> Unit,
    lyrics: String?,
    lyricsLoading: Boolean,
    lyricsNotFound: Boolean,
    onLoadLyrics: () -> Unit,
    onClearLyrics: () -> Unit
) {
    val media = snapshot.current ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSharing by remember(media.id) { mutableStateOf(false) }
    var shareError by remember(media.id) { mutableStateOf<String?>(null) }
    val randomPicks = remember(media.id, recommendationPool) {
        recommendationPool.filter { it.uri != media.uri }.shuffled().take(6)
    }
    var speedSheet by rememberSaveable { mutableStateOf(false) }
    var showSleepDialog by rememberSaveable { mutableStateOf(false) }
    var showLyricsSheet by rememberSaveable { mutableStateOf(false) }
    var showFullscreen by rememberSaveable { mutableStateOf(false) }
    var videoScale by rememberSaveable { mutableStateOf(VideoScale.FIT) }
    val isVideo = isVideoMedia(media)
    val sleepSummary = if (sleepTimerMinutes != null && sleepTimerRemainingMs != null) {
        text.sleepTimerEndsIn(formatTime(sleepTimerRemainingMs))
    } else {
        text.sleepTimerOff
    }
    if (showFullscreen && isVideo && player != null) {
        FullscreenVideoScreen(
            player = player,
            snapshot = snapshot,
            title = media.title,
            scale = videoScale,
            text = text,
            onScaleChange = { videoScale = it },
            onPlayPause = onPlayPause,
            onSeek = onSeek,
            onSeekBy = onSeekBy,
            onExit = { showFullscreen = false }
        )
        return
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text.nowPlaying, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, text.back)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            showLyricsSheet = true
                            onLoadLyrics()
                        }
                    ) {
                        Icon(Icons.Outlined.Description, text.lyrics)
                    }
                    IconButton(
                        enabled = !isSharing,
                        onClick = {
                            scope.launch {
                                isSharing = true
                                shareError = runCatching { MediaFileSharer.share(context, media) }
                                    .exceptionOrNull()
                                    ?.let { error ->
                                        if (error is MediaFileSharer.HlsStreamException) {
                                            text.shareErrorHls
                                        } else {
                                            error.message ?: text.shareErrorUnknown
                                        }
                                    }
                                isSharing = false
                            }
                        }
                    ) {
                        Icon(
                            if (isSharing) Icons.Outlined.GraphicEq else Icons.Outlined.Share,
                            if (isSharing) text.preparing else text.share
                        )
                    }
                    IconButton(onClick = onFavorite) {
                        Icon(
                            if (favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                            if (favorite) text.unfavorite else text.favorite,
                            tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { inset ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(inset)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isVideo && player != null) {
                    if (videoFrame != null && !snapshot.isPlaying && snapshot.positionMs <= 0L) {
                        VideoPoster(videoFrame, Modifier.fillMaxWidth().aspectRatio(16f / 9f), 20.dp)
                    } else {
                        VideoSurface(player, videoScale, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                    }
                    Spacer(Modifier.height(10.dp))
                    val scaleOptions = listOf(
                        VideoScale.FIT to text.scaleFit,
                        VideoScale.FILL to text.scaleFill,
                        VideoScale.ZOOM to text.scaleZoom
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        scaleOptions.forEachIndexed { index, (value, label) ->
                            SegmentedButton(
                                selected = videoScale == value,
                                onClick = { videoScale = value },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = scaleOptions.size),
                                icon = {},
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { showFullscreen = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Fullscreen, null)
                        Spacer(Modifier.width(6.dp))
                        Text(text.fullscreen)
                    }
                } else if (isVideo) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.inverseSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.VideoLibrary,
                                null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                } else {
                    ArtworkOrb(media, snapshot.isPlaying, Modifier.fillMaxWidth().aspectRatio(1f).widthIn(max = 360.dp))
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    media.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    media.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        WavySeekBar(
                            progress = if (snapshot.durationMs > 0) {
                                (snapshot.positionMs.toFloat() / snapshot.durationMs.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            },
                            onSeekFraction = { fraction ->
                                if (snapshot.durationMs > 0) onSeek((fraction * snapshot.durationMs).toLong())
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                formatTime(snapshot.positionMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                if (snapshot.durationMs > 0) formatTime(snapshot.durationMs) else text.live,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(
                                onClick = onShuffle,
                                colors = activeTonalColors(snapshot.shuffleEnabled)
                            ) {
                                Icon(Icons.Outlined.Shuffle, text.shuffle)
                            }
                            IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
                                Icon(Icons.Outlined.SkipPrevious, text.previous, Modifier.size(34.dp))
                            }
                            FilledIconButton(onClick = onPlayPause, modifier = Modifier.size(76.dp)) {
                                Icon(
                                    if (snapshot.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    if (snapshot.isPlaying) text.pause else text.play,
                                    Modifier.size(40.dp)
                                )
                            }
                            IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
                                Icon(Icons.Outlined.SkipNext, text.next, Modifier.size(34.dp))
                            }
                            FilledTonalIconButton(
                                onClick = onRepeat,
                                colors = activeTonalColors(snapshot.repeatMode != 0)
                            ) {
                                Icon(
                                    if (snapshot.repeatMode == 1) Icons.Outlined.RepeatOne else Icons.Outlined.Repeat,
                                    text.repeat
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(onClick = { onSeekBy(-10_000) }) {
                                Icon(Icons.Outlined.Replay10, text.back10)
                            }
                            FilledTonalIconButton(onClick = { onSeekBy(10_000) }) {
                                Icon(Icons.Outlined.Forward10, text.forward10)
                            }
                            FilledTonalButton(onClick = { speedSheet = true }) {
                                Icon(Icons.Outlined.Tune, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${snapshot.speed}×")
                            }
                            FilledTonalButton(onClick = { showSleepDialog = true }) {
                                Icon(Icons.Outlined.Timer, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (sleepTimerMinutes == null) text.sleepTimer else sleepSummary)
                            }
                            FilledTonalButton(onClick = onQueue) {
                                Icon(Icons.Outlined.QueueMusic, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${text.queue} · $queueCount")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (snapshot.volume <= 0.01f) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                                text.volume,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = snapshot.volume.coerceIn(0f, 1f),
                                onValueChange = onVolume,
                                valueRange = 0f..1f,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                if (randomPicks.isNotEmpty()) {
                    RandomPicksSection(
                        picks = randomPicks,
                        text = text,
                        activeUri = media.uri,
                        onPlay = { selected -> onPlayRecommendation(selected, recommendationPool) }
                    )
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
    if (speedSheet) {
        SpeedSheet(snapshot.speed, text, onSpeed) { speedSheet = false }
    }
    if (showSleepDialog) {
        SleepTimerDialog(sleepTimerMinutes, text, onSleepTimer) { showSleepDialog = false }
    }
    if (showLyricsSheet) {
        LyricsSheet(
            text = text,
            title = media.title,
            lyrics = lyrics,
            loading = lyricsLoading,
            notFound = lyricsNotFound,
            onDismiss = {
                showLyricsSheet = false
                onClearLyrics()
            }
        )
    }
    shareError?.let { message ->
        AlertDialog(
            onDismissRequest = { shareError = null },
            title = { Text(text.shareErrorTitle) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { shareError = null }) { Text(text.cancel) }
            }
        )
    }
}

@Composable
private fun activeTonalColors(active: Boolean): IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(
    containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun ExternalMediaPlayerDialog(
    media: BugeMedia,
    snapshot: PlayerSnapshot,
    player: Player?,
    text: AppText,
    onDismiss: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit
) {
    val isVideo = isVideoMedia(media)
    val activeSnapshot = if (snapshot.current?.uri == media.uri) snapshot else PlayerSnapshot(current = media)
    var showFullscreen by rememberSaveable(media.id) { mutableStateOf(false) }
    var videoScale by rememberSaveable(media.id) { mutableStateOf(VideoScale.FIT) }

    if (showFullscreen && isVideo && player != null) {
        FullscreenVideoScreen(
            player = player,
            snapshot = activeSnapshot,
            title = media.title,
            scale = videoScale,
            text = text,
            onScaleChange = { videoScale = it },
            onPlayPause = onPlayPause,
            onSeek = onSeek,
            onSeekBy = onSeekBy,
            onExit = { showFullscreen = false }
        )
        return
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp).padding(20.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(Modifier.size(44.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(text.nowPlaying, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            media.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, text.close)
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (isVideo && player != null) {
                    VideoSurface(player, videoScale, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                } else if (isVideo) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.inverseSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.VideoLibrary,
                                null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                } else {
                    ArtworkOrb(media, activeSnapshot.isPlaying, Modifier.fillMaxWidth().aspectRatio(1f).widthIn(max = 280.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    media.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                PlayerProgress(activeSnapshot, onSeek)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        formatTime(activeSnapshot.positionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (activeSnapshot.durationMs > 0) formatTime(activeSnapshot.durationMs) else text.live,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onSeekBy(-10_000) }, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.Outlined.Replay10, text.back10)
                    }
                    FilledIconButton(onClick = onPlayPause, modifier = Modifier.size(68.dp)) {
                        Icon(
                            if (activeSnapshot.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            if (activeSnapshot.isPlaying) text.pause else text.play,
                            Modifier.size(36.dp)
                        )
                    }
                    IconButton(onClick = { onSeekBy(10_000) }, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.Outlined.Forward10, text.forward10)
                    }
                }
                if (isVideo && player != null) {
                    Spacer(Modifier.height(8.dp))
                    val scaleOptions = listOf(
                        VideoScale.FIT to text.scaleFit,
                        VideoScale.FILL to text.scaleFill,
                        VideoScale.ZOOM to text.scaleZoom
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        scaleOptions.forEachIndexed { index, (value, label) ->
                            SegmentedButton(
                                selected = videoScale == value,
                                onClick = { videoScale = value },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = scaleOptions.size),
                                icon = {},
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { showFullscreen = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Fullscreen, null)
                        Spacer(Modifier.width(6.dp))
                        Text(text.fullscreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoPoster(frame: Bitmap, modifier: Modifier, cornerRadius: Dp = 14.dp) {
    Surface(modifier = modifier, shape = RoundedCornerShape(cornerRadius), color = Color.Black) {
        Image(
            bitmap = frame.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun VideoSurface(player: Player, scale: VideoScale, modifier: Modifier, cornerRadius: Dp = 20.dp) {
    Surface(modifier = modifier, shape = RoundedCornerShape(cornerRadius), color = Color.Black) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    useController = false
                    resizeMode = resizeModeFor(scale)
                    this.player = player
                }
            },
            update = { view ->
                view.player = player
                view.resizeMode = resizeModeFor(scale)
            }
        )
    }
}

private fun resizeModeFor(scale: VideoScale): Int = when (scale) {
    VideoScale.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    VideoScale.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    VideoScale.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
}

private fun VideoScale.next(): VideoScale = when (this) {
    VideoScale.FIT -> VideoScale.FILL
    VideoScale.FILL -> VideoScale.ZOOM
    VideoScale.ZOOM -> VideoScale.FIT
}

private fun scaleLabel(scale: VideoScale, text: AppText): String = when (scale) {
    VideoScale.FIT -> text.scaleFit
    VideoScale.FILL -> text.scaleFill
    VideoScale.ZOOM -> text.scaleZoom
}

@Composable
private fun FullscreenVideoScreen(
    player: Player,
    snapshot: PlayerSnapshot,
    title: String,
    scale: VideoScale,
    text: AppText,
    onScaleChange: (VideoScale) -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var controlsVisible by rememberSaveable { mutableStateOf(true) }
    var controlsNonce by rememberSaveable { mutableStateOf(0) }
    val reveal: () -> Unit = {
        controlsVisible = true
        controlsNonce += 1
    }

    BackHandler(onBack = onExit)
    DisposableEffect(activity) {
        if (activity != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                .hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (activity != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    LaunchedEffect(controlsNonce) {
        if (controlsVisible) {
            delay(3_000)
            controlsVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable {
                if (controlsVisible) controlsVisible = false else reveal()
            }
    ) {
        VideoSurface(player, scale, Modifier.fillMaxSize(), cornerRadius = 0.dp)
        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(animationSpec = tween(BugeMotion.Short4, easing = BugeMotion.EmphasizedDecelerate)) +
                scaleIn(
                    initialScale = .96f,
                    animationSpec = tween(BugeMotion.Medium2, easing = BugeMotion.EmphasizedDecelerate)
                ),
            exit = fadeOut(animationSpec = tween(BugeMotion.Short4, easing = BugeMotion.EmphasizedAccelerate)) +
                scaleOut(targetScale = .98f, animationSpec = tween(BugeMotion.Short4, easing = BugeMotion.EmphasizedAccelerate))
        ) {
            Box(Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 24.dp, start = 24.dp, end = 24.dp)
                        .fillMaxWidth(),
                    color = Color.Black.copy(alpha = .58f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            title,
                            modifier = Modifier.weight(1f),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = onExit) {
                            Icon(Icons.Filled.Close, text.exitFullscreen, tint = Color.White)
                        }
                    }
                }
                FilledIconButton(
                    onClick = { onPlayPause(); reveal() },
                    modifier = Modifier.align(Alignment.Center).size(76.dp)
                ) {
                    Icon(
                        if (snapshot.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        if (snapshot.isPlaying) text.pause else text.play,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                        .fillMaxWidth(),
                    color = Color.Black.copy(alpha = .68f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        val fullDuration = max(snapshot.durationMs, 1L)
                        val fullFraction = if (snapshot.durationMs > 0) {
                            (snapshot.positionMs.toFloat() / fullDuration.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        WavySeekBar(
                            progress = fullFraction,
                            onSeekFraction = { onSeek((it * fullDuration).toLong()); reveal() },
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = .24f)
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                formatTime(snapshot.positionMs),
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                if (snapshot.durationMs > 0) formatTime(snapshot.durationMs) else text.live,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onSeekBy(-10_000); reveal() }) {
                                Icon(Icons.Outlined.Replay10, text.back10, tint = Color.White)
                            }
                            val scaleOptions = listOf(
                                VideoScale.FIT to text.scaleFit,
                                VideoScale.FILL to text.scaleFill,
                                VideoScale.ZOOM to text.scaleZoom
                            )
                            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                    scaleOptions.forEachIndexed { index, (value, label) ->
                                        SegmentedButton(
                                            selected = scale == value,
                                            onClick = { onScaleChange(value); reveal() },
                                            shape = SegmentedButtonDefaults.itemShape(index = index, count = scaleOptions.size),
                                            icon = {},
                                            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { onSeekBy(10_000); reveal() }) {
                                Icon(Icons.Outlined.Forward10, text.forward10, tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtworkOrb(media: BugeMedia, playing: Boolean, modifier: Modifier) {
    val scale by animateFloatAsState(
        targetValue = if (playing) 1f else .96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "artwork-scale"
    )
    Surface(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                if (isVideoMedia(media)) Icons.Outlined.VideoLibrary else Icons.Outlined.MusicNote,
                null,
                modifier = Modifier.size(84.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun WavySeekBar(
    progress: Float,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val latestProgress by rememberUpdatedState(progress.coerceIn(0f, 1f))
    val latestOnSeek by rememberUpdatedState(onSeekFraction)
    BoxWithConstraints(
        modifier = modifier
            .height(40.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val width = size.width.coerceAtLeast(1).toFloat()
                    latestOnSeek((down.position.x / width).coerceIn(0f, 1f))
                    drag(down.id) { change ->
                        latestOnSeek((change.position.x / width).coerceIn(0f, 1f))
                        change.consume()
                    }
                }
            }
    ) {
        val thumbSize = 18.dp
        val thumbOffset = (maxWidth - thumbSize) * latestProgress
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LinearWavyProgressIndicator(
                progress = { latestProgress },
                modifier = Modifier.fillMaxWidth(),
                color = color,
                trackColor = trackColor
            )
        }
        Surface(
            shape = CircleShape,
            color = color,
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = thumbOffset)
                .size(thumbSize)
        ) {}
    }
}

@Composable
private fun PlayerProgress(snapshot: PlayerSnapshot, onSeek: (Long) -> Unit) {
    val safeDuration = max(snapshot.durationMs, 1L)
    val fraction = if (snapshot.durationMs > 0) {
        (snapshot.positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    WavySeekBar(
        progress = fraction,
        onSeekFraction = { onSeek((it * safeDuration).toLong()) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SpeedSheet(current: Float, text: AppText, onSpeed: (Float) -> Unit, onDismiss: () -> Unit) {
    var sliderValue by remember(current) { mutableStateOf(current) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.padding(24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text.speed, style = MaterialTheme.typography.headlineSmall)
            Text(
                "${"%.2f".format(sliderValue)}×",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onSpeed(sliderValue.coerceIn(.25f, 3f)) },
                valueRange = .25f..3f
            )
            val presets = listOf(.5f, 1f, 1.5f, 2f, 3f)
            ButtonGroup(
                overflowIndicator = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                presets.forEach { speed ->
                    toggleableItem(
                        checked = abs(current - speed) < 0.001f,
                        label = "${speed}×",
                        onCheckedChange = { onSpeed(speed); onDismiss() },
                        weight = 1f
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueSheet(
    text: AppText,
    queue: List<BugeMedia>,
    current: BugeMedia?,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onClear: () -> Unit,
    onRemove: (BugeMedia) -> Unit,
    onMove: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(text.queue, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${queue.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onClear, enabled = queue.isNotEmpty()) {
                    Text(text.clearQueue)
                }
            }
            Spacer(Modifier.height(8.dp))
            if (queue.isEmpty()) {
                EmptyState(icon = Icons.Outlined.QueueMusic, title = text.queueEmpty, subtitle = text.queueEmptySub)
            } else {
                LazyColumn(
                    Modifier.heightIn(max = 480.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listItemsIndexed(queue, key = { index, media -> "${media.id}-$index" }) { index, media ->
                        QueueRow(
                            media = media,
                            index = index,
                            lastIndex = queue.lastIndex,
                            active = media.uri == current?.uri,
                            text = text,
                            onPlay = { onPlay(media, queue) },
                            onMoveUp = { onMove(index, index - 1) },
                            onMoveDown = { onMove(index, index + 1) },
                            onRemove = { onRemove(media) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueRow(
    media: BugeMedia,
    index: Int,
    lastIndex: Int,
    active: Boolean,
    text: AppText,
    onPlay: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    Surface(
        shape = shape,
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().clip(shape).clickable(onClick = onPlay)
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaGlyph(media, Modifier.size(44.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    media.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${media.artist} · ${formatTime(media.durationMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Outlined.MoreVert, text.more)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(text.moveUp) },
                        leadingIcon = { Icon(Icons.Outlined.PlaylistPlay, null) },
                        enabled = index > 0,
                        onClick = { expanded = false; onMoveUp() }
                    )
                    DropdownMenuItem(
                        text = { Text(text.moveDown) },
                        leadingIcon = { Icon(Icons.Outlined.PlaylistPlay, null) },
                        enabled = index < lastIndex,
                        onClick = { expanded = false; onMoveDown() }
                    )
                    DropdownMenuItem(
                        text = { Text(text.removeFromQueue) },
                        leadingIcon = { Icon(Icons.Outlined.DeleteSweep, null) },
                        onClick = { expanded = false; onRemove() }
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkMediaDialog(text: AppText, onDismiss: () -> Unit, onPlay: (BugeMedia) -> Unit) {
    var url by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var artist by rememberSaveable { mutableStateOf("") }
    var artwork by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(MediaKind.AUTO) }
    val valid = url.startsWith("http://") || url.startsWith("https://")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text.addStream, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "HTTP · HTTPS · HLS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
            }
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(text.streamHint) },
                    isError = url.isNotBlank() && !valid,
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.AddLink, null) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(text.title) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text(text.artist) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artwork,
                    onValueChange = { artwork = it },
                    label = { Text(text.artwork) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(text.mediaType, style = MaterialTheme.typography.labelLarge)
                val kindOptions = listOf(
                    MediaKind.AUTO to text.automatic,
                    MediaKind.AUDIO to text.audio,
                    MediaKind.VIDEO to text.video
                )
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    kindOptions.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = kind == value,
                            onClick = { kind = value },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = kindOptions.size),
                            icon = {},
                            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    onPlay(
                        BugeMedia(
                            uri = url.trim(),
                            title = title.ifBlank {
                                url.substringAfterLast('/').ifBlank { "Network media" }
                            },
                            artist = artist.ifBlank { "Network stream" },
                            artworkUri = artwork.ifBlank { null },
                            kind = kind
                        )
                    )
                }
            ) { Text(text.playNow) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text.cancel) }
        }
    )
}

@Composable
private fun SearchScreen(
    modifier: Modifier,
    state: BugeUiState,
    text: AppText,
    onSearchOnline: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onDownload: (BugeMedia) -> Unit,
    onAddToPlaylist: (BugeMedia) -> Unit
) {
    val suggestions = remember(state.onlineResults) {
        state.onlineResults.flatMap { listOf(it.title, it.artist) }.filter { it.isNotBlank() }.distinct().take(8)
    }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                SectionHeading(text.searchOnline, state.onlineResults.size)
                OutlinedTextField(
                    value = state.onlineQuery,
                    onValueChange = onSearchOnline,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text.searchOnlineHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = {
                        if (state.onlineQuery.isNotBlank()) {
                            IconButton(onClick = onClearOnlineSearch) {
                                Icon(Icons.Filled.Close, text.close)
                            }
                        } else if (state.isOnlineLoading) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
                if (suggestions.isNotEmpty()) {
                    Text(text.suggestions, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.forEach { suggestion ->
                            FilterChip(
                                selected = state.onlineQuery.equals(suggestion, ignoreCase = true),
                                onClick = { onSearchOnline(suggestion) },
                                label = { Text(suggestion, maxLines = 1) }
                            )
                        }
                    }
                }
                if (state.isOnlineLoading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }
        }
        when {
            state.isOnlineLoading && state.onlineResults.isEmpty() -> item {
                Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.onlineError -> item {
                EmptyState(Icons.Outlined.Search, text.onlineError, text.searchOnlineHint)
            }
            state.onlineQuery.isBlank() -> item {
                EmptyState(Icons.Outlined.Search, text.searchOnline, text.searchOnlineHint)
            }
            state.onlineResults.isEmpty() -> item {
                EmptyState(Icons.Outlined.Search, text.onlineEmpty, text.searchOnlineHint)
            }
            else -> listItems(state.onlineResults, key = { it.id }) { media ->
                MediaRow(
                    media = media,
                    active = state.player.current?.uri == media.uri,
                    favorite = state.favorites.any { it.uri == media.uri },
                    text = text,
                    onPlay = { onPlay(media, state.onlineResults) },
                    onFavorite = { onFavorite(media) },
                    onAddQueue = { onAddQueue(media) },
                    onPlayNext = { onPlayNext(media) },
                    onDownload = { onDownload(media) },
                    onAddToPlaylist = { onAddToPlaylist(media) }
                )
            }
        }
    }
}

@Composable
private fun RadioScreen(
    modifier: Modifier,
    state: BugeUiState,
    text: AppText,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onAddToPlaylist: (BugeMedia) -> Unit
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SectionHeading(text.radioStations, RadioStations.all.size)
        }
        listItems(RadioStations.all, key = { it.id }) { media ->
            MediaRow(
                media = media,
                active = state.player.current?.uri == media.uri,
                favorite = state.favorites.any { it.uri == media.uri },
                text = text,
                onPlay = { onPlay(media, RadioStations.all) },
                onFavorite = { onFavorite(media) },
                onAddQueue = { onAddQueue(media) },
                onPlayNext = { onPlayNext(media) },
                onAddToPlaylist = { onAddToPlaylist(media) }
            )
        }
    }
}

@Composable
private fun CreatePlaylistDialog(text: AppText, onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.newPlaylist) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text.playlistName) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onCreate(name) }) {
                Text(text.done)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text.cancel) }
        }
    )
}

@Composable
private fun ImportPlaylistDialog(text: AppText, onDismiss: () -> Unit, onImport: (String, String) -> Unit) {
    var url by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    val valid = url.startsWith("http://") || url.startsWith("https://")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.importPlaylist) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(text.playlistUrlHint) },
                    leadingIcon = { Icon(Icons.Outlined.AddLink, null) },
                    singleLine = true,
                    isError = url.isNotBlank() && !valid,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text.playlistName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onImport(url.trim(), name.trim()) }) {
                Text(text.importAction)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text.cancel) }
        }
    )
}

@Composable
private fun AddToPlaylistDialog(
    text: AppText,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelect: (Playlist) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.addToPlaylist) },
        text = {
            if (playlists.isEmpty()) {
                Text(text.noPlaylists, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    listItems(playlists, key = { it.id }) { playlist ->
                        val shape = RoundedCornerShape(12.dp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .clickable { onSelect(playlist) }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.PlaylistPlay, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(playlist.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${playlist.items.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text.cancel) }
        }
    )
}

@Composable
private fun PlaylistSheet(
    text: AppText,
    playlist: Playlist,
    activeUri: String?,
    favorites: List<BugeMedia>,
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onRemovePlaylist: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(playlist.name, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${playlist.items.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRemovePlaylist) {
                    Icon(Icons.Outlined.DeleteOutline, "Delete playlist")
                }
            }
            Spacer(Modifier.height(8.dp))
            if (playlist.items.isEmpty()) {
                EmptyState(Icons.Outlined.PlaylistPlay, text.noPlaylists, text.queueEmptySub)
            } else {
                LazyColumn(
                    Modifier.heightIn(max = 480.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listItems(playlist.items, key = { it.id }) { media ->
                        MediaRow(
                            media = media,
                            active = activeUri == media.uri,
                            favorite = favorites.any { it.uri == media.uri },
                            text = text,
                            onPlay = { onPlay(media, playlist.items) },
                            onFavorite = { onFavorite(media) },
                            onAddQueue = { onAddQueue(media) },
                            onPlayNext = { onPlayNext(media) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsSheet(
    text: AppText,
    title: String,
    lyrics: String?,
    loading: Boolean,
    notFound: Boolean,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text.lyrics, style = MaterialTheme.typography.headlineSmall)
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            when {
                loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(text.lyricsLoading, style = MaterialTheme.typography.bodyMedium)
                }
                notFound || lyrics.isNullOrBlank() -> Text(
                    text.lyricsEmpty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
                else -> Text(
                    lyrics,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())
                )
            }
        }
    }
}

@Composable
private fun EqualizerDialog(
    equalizer: EqualizerState,
    text: AppText,
    onPreset: (Int) -> Unit,
    onBand: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.equalizer) },
        text = {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!equalizer.supported) {
                    Text(text.equalizerUnavailable, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    if (equalizer.presetNames.isNotEmpty()) {
                        Text("Presets", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            equalizer.presetNames.forEachIndexed { index, name ->
                                FilterChip(
                                    selected = equalizer.currentPreset == index,
                                    onClick = { onPreset(index) },
                                    label = { Text(name) }
                                )
                            }
                        }
                    }
                    equalizer.bandLevels.forEachIndexed { index, level ->
                        Column {
                            Text("Band ${index + 1}", style = MaterialTheme.typography.labelLarge)
                            Slider(
                                value = level.toFloat(),
                                onValueChange = { onBand(index, it.toInt()) },
                                valueRange = equalizer.minLevel.toFloat()..equalizer.maxLevel.toFloat()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text.done) } }
    )
}

private fun isVideoMedia(media: BugeMedia): Boolean =
    media.kind == MediaKind.VIDEO || media.uri.lowercase().let {
        it.contains(".mp4") || it.contains(".mkv") || it.contains(".webm") || it.contains(".m3u8")
    }

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val total = ms / 1000
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val seconds = total % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}
