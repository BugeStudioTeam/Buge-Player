@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteSweep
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.buge.player.data.AccentMode
import com.buge.player.data.AppLanguage
import com.buge.player.data.AppTheme
import com.buge.player.data.BugeMedia
import com.buge.player.data.MediaKind
import com.buge.player.data.PlayerSnapshot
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

enum class Destination { HOME, LIBRARY, SETTINGS }

private enum class SortMode { TITLE, ARTIST, DURATION, ADDED }

private enum class AppearanceDialog { THEME, COLOR, LANGUAGE }

private val Destinations = listOf(
    Triple(Destination.HOME, Icons.Outlined.Home, "home"),
    Triple(Destination.LIBRARY, Icons.Outlined.LibraryMusic, "library"),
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
    onDismissExternalPlayer: () -> Unit
) {
    val text = remember(state.settings.language) { AppText(state.settings.language) }
    var destination by rememberSaveable { mutableStateOf(Destination.HOME) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var showNetworkDialog by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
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

    val recommendationPool = remember(state.favorites, state.recent, state.library, state.queue) {
        (state.favorites + state.recent + state.library + state.queue).distinctBy { it.uri }
    }

    BugeTheme(settings = state.settings, artworkSeed = state.artworkSeed) {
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
                onVolume = onVolume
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
                onSleepTimer = onSleepTimer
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
    onSleepTimer: (Int?) -> Unit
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
                    onSelect = onDestination,
                    header = {
                        if (destination != Destination.SETTINGS) {
                            BugeAddFab(text = text, onAddStream = onAddStream, onScanLibrary = onScanLibrary)
                        }
                    }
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
                    if (!wide && destination != Destination.SETTINGS) {
                        BugeAddFab(text = text, onAddStream = onAddStream, onScanLibrary = onScanLibrary)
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
                                onClearRecent = onClearRecent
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
                        onClearRecent = onClearRecent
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
    Destination.HOME -> "Buge Player"
    Destination.LIBRARY -> text.library
    Destination.SETTINGS -> text.settings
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
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
private fun BugeAddFab(text: AppText, onAddStream: () -> Unit, onScanLibrary: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        LargeFloatingActionButton(
            onClick = { expanded = true },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(Icons.Outlined.Add, text.addMedia)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(text.addStream) },
                leadingIcon = { Icon(Icons.Outlined.AddLink, null) },
                onClick = { expanded = false; onAddStream() }
            )
            DropdownMenuItem(
                text = { Text(text.scanDevice) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                onClick = { expanded = false; onScanLibrary() }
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
    onSelect: (Destination) -> Unit,
    header: @Composable () -> Unit = {}
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxHeight(),
        header = { header() }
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

private fun destinationLabel(key: String, text: AppText): String = when (key) {
    "library" -> text.library
    "settings" -> text.settings
    else -> text.home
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
    onClearRecent: () -> Unit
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
                onPlay = onPlay,
                onFavorite = onFavorite,
                onAddQueue = onAddQueue,
                onPlayNext = onPlayNext,
                onRemoveRecent = onRemoveRecent,
                onResumeSession = onResumeSession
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
                onPlayNext = onPlayNext
            )
            Destination.SETTINGS -> SettingsScreen(
                modifier = modifier,
                settings = state.settings,
                sleepTimerMinutes = state.sleepTimerMinutes,
                sleepTimerRemainingMs = state.sleepTimerRemainingMs,
                recentCount = state.recent.size,
                text = text,
                onSave = onSaveSettings,
                onSleepTimer = onSleepTimer,
                onClearRecent = onClearRecent
            )
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = Color.Transparent) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(primary, tertiary)), MaterialTheme.shapes.large),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.GraphicEq,
                null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.fillMaxSize(.58f)
            )
        }
    }
}

@Composable
private fun WelcomeAfterglow() {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(44.dp)) {
                val radius = size.minDimension / 3.2f
                drawCircle(primary.copy(alpha = .18f), radius = radius)
                drawCircle(
                    secondary.copy(alpha = .15f),
                    radius = radius * .56f,
                    center = Offset(size.width * .68f, size.height * .36f)
                )
            }
            Icon(Icons.Outlined.GraphicEq, null, tint = primary, modifier = Modifier.size(72.dp))
        }
    }
}

@Composable
private fun WelcomeScreen(text: AppText, onBegin: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val secondary = MaterialTheme.colorScheme.secondary
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(primary.copy(alpha = .18f), Color.Transparent),
                        center = Offset(size.width * .15f, size.height * .18f),
                        radius = size.maxDimension * .62f
                    ),
                    radius = size.maxDimension * .62f,
                    center = Offset(size.width * .15f, size.height * .18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tertiaryContainer.copy(alpha = .45f), Color.Transparent),
                        center = Offset(size.width * .9f, size.height * .82f),
                        radius = size.maxDimension * .5f
                    ),
                    radius = size.maxDimension * .5f,
                    center = Offset(size.width * .9f, size.height * .82f)
                )
            }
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
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    )
                                )
                            )
                    ) {
                        Canvas(Modifier.fillMaxSize().padding(30.dp)) {
                            val radius = size.minDimension / 2.7f
                            drawCircle(primary, radius = radius, center = center)
                            drawCircle(
                                tertiaryContainer,
                                radius = radius * .63f,
                                center = Offset(size.width * .31f, size.height * .35f)
                            )
                            drawCircle(
                                secondary,
                                radius = radius * .32f,
                                center = Offset(size.width * .74f, size.height * .68f)
                            )
                        }
                        Icon(
                            Icons.Outlined.PlayArrow,
                            null,
                            modifier = Modifier.align(Alignment.Center).size(76.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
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
    onPlay: (BugeMedia, List<BugeMedia>) -> Unit,
    onFavorite: (BugeMedia) -> Unit,
    onAddQueue: (BugeMedia) -> Unit,
    onPlayNext: (BugeMedia) -> Unit,
    onRemoveRecent: (BugeMedia) -> Unit,
    onResumeSession: () -> Unit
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
                    onPlayNext = { onPlayNext(media) }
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
                    onRemoveRecent = { onRemoveRecent(media) }
                )
            }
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
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 230.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    primary.copy(alpha = .16f),
                    radius = size.minDimension * .62f,
                    center = Offset(size.width * .94f, size.height * .12f)
                )
                drawCircle(
                    tertiary.copy(alpha = .14f),
                    radius = size.minDimension * .44f,
                    center = Offset(size.width * .82f, size.height * .78f)
                )
            }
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
                    AssistChip(
                        onClick = {},
                        label = { Text("M3") },
                        leadingIcon = { Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(16.dp)) }
                    )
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
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer
                            )
                        )
                    ),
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
    onPlayNext: (BugeMedia) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(MediaKind.AUTO) }
    val filtered = remember(state.library, query, filter, sortMode) {
        val base = state.library.filter { media ->
            val matchesQuery = query.isBlank() ||
                media.title.contains(query, ignoreCase = true) ||
                media.artist.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                MediaKind.AUTO -> true
                MediaKind.AUDIO -> !isVideoMedia(media)
                MediaKind.VIDEO -> isVideoMedia(media)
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
            total = state.library.size,
            scanning = state.isScanning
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
            item(span = { GridItemSpan(maxLineSpan) }) {
                header()
            }
            if (filtered.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LibraryEmptyState(text = text, libraryEmpty = state.library.isEmpty())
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
                        onPlayNext = { onPlayNext(media) }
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
                item { LibraryEmptyState(text = text, libraryEmpty = state.library.isEmpty()) }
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
                        onPlayNext = { onPlayNext(media) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryHeader(
    text: AppText,
    query: String,
    onQuery: (String) -> Unit,
    filter: MediaKind,
    onFilter: (MediaKind) -> Unit,
    total: Int,
    scanning: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 4.dp)) {
        SectionHeading(text.deviceMedia, total)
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
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LibraryFilterChip(text.all, filter == MediaKind.AUTO) { onFilter(MediaKind.AUTO) }
            LibraryFilterChip(text.audio, filter == MediaKind.AUDIO) { onFilter(MediaKind.AUDIO) }
            LibraryFilterChip(text.video, filter == MediaKind.VIDEO) { onFilter(MediaKind.VIDEO) }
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
private fun LibraryFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }
        } else null
    )
}

@Composable
private fun LibraryEmptyState(text: AppText, libraryEmpty: Boolean) {
    EmptyState(
        icon = if (libraryEmpty) Icons.Outlined.LibraryMusic else Icons.Outlined.Search,
        title = if (libraryEmpty) text.emptyLibrary else text.noResults,
        subtitle = if (libraryEmpty) text.scanDevice else text.searchLibrary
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
    onPlayNext: () -> Unit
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
                    onPlayNext = onPlayNext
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
    onRemoveRecent: (() -> Unit)? = null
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
            Text(text.viewList, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !gridView,
                    onClick = { onGridView(false) },
                    label = { Text(text.viewList) },
                    leadingIcon = { Icon(Icons.Outlined.List, null, Modifier.size(18.dp)) }
                )
                FilterChip(
                    selected = gridView,
                    onClick = { onGridView(true) },
                    label = { Text(text.viewGrid) },
                    leadingIcon = { Icon(Icons.Outlined.GridView, null, Modifier.size(18.dp)) }
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    settings: UserSettings,
    sleepTimerMinutes: Int?,
    sleepTimerRemainingMs: Long?,
    recentCount: Int,
    text: AppText,
    onSave: (UserSettings) -> Unit,
    onSleepTimer: (Int?) -> Unit,
    onClearRecent: () -> Unit
) {
    var appearanceDialog by remember { mutableStateOf<AppearanceDialog?>(null) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val sleepSummary = if (sleepTimerMinutes != null && sleepTimerRemainingMs != null) {
        text.sleepTimerEndsIn(formatTime(sleepTimerRemainingMs))
    } else {
        text.sleepTimerSummary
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
                        count = 5,
                        onClick = { appearanceDialog = AppearanceDialog.THEME }
                    )
                    SettingsActionCard(
                        title = text.accent,
                        summary = accentLabel(settings.accent, text),
                        icon = Icons.Outlined.AutoAwesome,
                        index = 1,
                        count = 5,
                        onClick = { appearanceDialog = AppearanceDialog.COLOR }
                    )
                    SettingsActionCard(
                        title = text.language,
                        summary = settings.language.displayName,
                        icon = Icons.Outlined.Language,
                        index = 2,
                        count = 5,
                        onClick = { appearanceDialog = AppearanceDialog.LANGUAGE }
                    )
                    SettingSwitch(
                        label = text.pureBlack,
                        checked = settings.pureBlack,
                        index = 3,
                        count = 5,
                        icon = Icons.Outlined.Palette,
                        supportingText = text.pureBlackSummary
                    ) { onSave(settings.copy(pureBlack = it)) }
                    SettingSwitch(
                        label = text.systemFont,
                        checked = settings.useSystemFont,
                        index = 4,
                        count = 5,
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
                        count = 3,
                        icon = Icons.Outlined.PlayArrow
                    ) { onSave(settings.copy(keepScreenOn = it)) }
                    SettingSwitch(
                        label = text.autoplay,
                        checked = settings.autoplay,
                        index = 1,
                        count = 3,
                        icon = Icons.Outlined.PlaylistPlay
                    ) { onSave(settings.copy(autoplay = it)) }
                    SettingsActionCard(
                        title = text.sleepTimer,
                        summary = sleepSummary,
                        icon = Icons.Outlined.Timer,
                        index = 2,
                        count = 3,
                        onClick = { showSleepDialog = true }
                    )
                }
            }
            item { SettingsSection(text.library) }
            item {
                SettingsActionCard(
                    title = text.clearRecent,
                    summary = text.clearRecentSummary,
                    icon = Icons.Outlined.DeleteSweep,
                    index = 0,
                    count = 1,
                    trailingText = if (recentCount > 0) recentCount.toString() else null,
                    enabled = recentCount > 0,
                    onClick = onClearRecent
                )
            }
            item { SettingsSection(text.about) }
            item {
                SettingsActionCard(
                    title = "Buge Player",
                    summary = "${text.versionLabel} ${BuildConfig.VERSION_NAME} · ${text.privacyNote}",
                    icon = Icons.Outlined.Info,
                    index = 0,
                    count = 1,
                    onClick = { showAboutDialog = true }
                )
            }
        }
        when (appearanceDialog) {
            AppearanceDialog.THEME -> ThemeSettingsDialog(settings, text, onSave) { appearanceDialog = null }
            AppearanceDialog.COLOR -> ColorSettingsDialog(settings, text, onSave) { appearanceDialog = null }
            AppearanceDialog.LANGUAGE -> LanguageSettingsDialog(settings, text, onSave) { appearanceDialog = null }
            null -> Unit
        }
        if (showSleepDialog) {
            SleepTimerDialog(sleepTimerMinutes, text, onSleepTimer) { showSleepDialog = false }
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

private fun accentLabel(accent: AccentMode, text: AppText): String = when (accent) {
    AccentMode.SYSTEM -> text.system
    AccentMode.ARTWORK -> text.artworkColor
    AccentMode.VIOLET -> text.violet
    AccentMode.OCEAN -> text.ocean
    AccentMode.SUNSET -> text.sunset
    AccentMode.FOREST -> text.forest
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
private fun ColorSettingsDialog(
    settings: UserSettings,
    text: AppText,
    onSave: (UserSettings) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text.accent) },
        text = {
            Column {
                AccentMode.entries.forEach { accent ->
                    AppearanceOptionRow(
                        label = accentLabel(accent, text),
                        selected = settings.accent == accent,
                        onSelect = { onSave(settings.copy(accent = accent)) },
                        supportingText = if (accent == AccentMode.ARTWORK && settings.accent == accent) text.dynamicNote else null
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
                onRemoveRecent = onRemoveRecent
            )
        }
    }
}

@Composable
private fun MediaGlyph(media: BugeMedia, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (isVideoMedia(media)) Icons.Outlined.VideoLibrary else Icons.Outlined.MusicNote,
            null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer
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
    onVolume: (Float) -> Unit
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
            onCycleScale = { videoScale = videoScale.next() },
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
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = .42f),
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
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
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = { videoScale = videoScale.next() },
                            label = { Text("${text.videoScale} · ${scaleLabel(videoScale, text)}") },
                            leadingIcon = { Icon(Icons.Outlined.Tune, null, Modifier.size(16.dp)) }
                        )
                        FilledTonalButton(onClick = { showFullscreen = true }) {
                            Icon(Icons.Outlined.Fullscreen, null)
                            Spacer(Modifier.width(6.dp))
                            Text(text.fullscreen)
                        }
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
                PlayerProgress(snapshot, onSeek)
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
                Spacer(Modifier.height(4.dp))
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
                    AssistChip(
                        onClick = { speedSheet = true },
                        label = { Text("${snapshot.speed}×") },
                        leadingIcon = { Icon(Icons.Outlined.Tune, null, Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = { showSleepDialog = true },
                        label = { Text(if (sleepTimerMinutes == null) text.sleepTimer else sleepSummary) },
                        leadingIcon = { Icon(Icons.Outlined.Timer, null, Modifier.size(16.dp)) }
                    )
                    AssistChip(
                        onClick = onQueue,
                        label = { Text("${text.queue} · $queueCount") },
                        leadingIcon = { Icon(Icons.Outlined.QueueMusic, null, Modifier.size(16.dp)) }
                    )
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
            onCycleScale = { videoScale = videoScale.next() },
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        AssistChip(
                            onClick = { videoScale = videoScale.next() },
                            label = { Text(scaleLabel(videoScale, text)) },
                            leadingIcon = { Icon(Icons.Outlined.Tune, null, Modifier.size(16.dp)) }
                        )
                        FilledTonalButton(onClick = { showFullscreen = true }) {
                            Icon(Icons.Outlined.Fullscreen, null)
                            Spacer(Modifier.width(6.dp))
                            Text(text.fullscreen)
                        }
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
    onCycleScale: () -> Unit,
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
                        Slider(
                            value = snapshot.positionMs.coerceIn(0, max(snapshot.durationMs, 1L)).toFloat(),
                            onValueChange = { onSeek(it.toLong()); reveal() },
                            valueRange = 0f..max(snapshot.durationMs, 1L).toFloat()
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
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = .16f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onCycleScale(); reveal() }
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Outlined.Tune, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Text(scaleLabel(scale, text), color = Color.White, style = MaterialTheme.typography.labelLarge)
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
    val rotation by animateFloatAsState(
        targetValue = if (playing) 4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "artwork-tilt"
    )
    val primary = MaterialTheme.colorScheme.primary
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = rotation }
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize().padding(30.dp)) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(listOf(primary, primary.copy(alpha = .72f))),
                radius = r
            )
            drawCircle(secondaryContainer, radius = r * .74f)
            drawCircle(tertiaryContainer.copy(alpha = .9f), radius = r * .46f)
            drawCircle(primary, radius = r * .17f)
        }
        Icon(
            if (isVideoMedia(media)) Icons.Outlined.VideoLibrary else Icons.Outlined.MusicNote,
            null,
            modifier = Modifier.size(70.dp),
            tint = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun PlayerProgress(snapshot: PlayerSnapshot, onSeek: (Long) -> Unit) {
    val safeDuration = max(snapshot.durationMs, 1L)
    Slider(
        value = snapshot.positionMs.coerceIn(0, safeDuration).toFloat(),
        onValueChange = { onSeek(it.toLong()) },
        valueRange = 0f..safeDuration.toFloat()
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
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f, 3f).forEach { speed ->
                    val selected = abs(current - speed) < 0.001f
                    FilterChip(
                        selected = selected,
                        onClick = { onSpeed(speed); onDismiss() },
                        label = { Text("${speed}×") },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) }
                        } else null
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
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(MediaKind.AUTO, text.automatic, Icons.Outlined.AutoAwesome),
                        Triple(MediaKind.AUDIO, text.audio, Icons.Outlined.MusicNote),
                        Triple(MediaKind.VIDEO, text.video, Icons.Outlined.VideoLibrary)
                    ).forEach { (value, label, icon) ->
                        FilterChip(
                            selected = kind == value,
                            onClick = { kind = value },
                            label = { Text(label) },
                            leadingIcon = { Icon(icon, null, Modifier.size(18.dp)) }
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
