@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.buge.player

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.buge.player.data.BugeMedia
import com.buge.player.data.MediaKind
import com.buge.player.data.PlayerSnapshot
import com.buge.player.data.VideoScale
import com.buge.player.media.ExternalMediaIntent
import com.buge.player.ui.BugeViewModel
import com.buge.player.ui.theme.BugeMotion
import com.buge.player.ui.theme.BugeTheme
import kotlin.math.max

class ExternalPlayerActivity : ComponentActivity() {
    private val viewModel: BugeViewModel by viewModels()
    private var externalMedia by mutableStateOf<BugeMedia?>(null)
    private var hasHandledIntent = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.setDimAmount(0f)
        enableEdgeToEdge()
        if (!handleExternalIntent(intent)) {
            finish()
            return
        }
        hasHandledIntent = true
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val player by viewModel.player.collectAsStateWithLifecycle()
            LaunchedEffect(state.settings.keepScreenOn, state.player.isPlaying) {
                if (state.settings.keepScreenOn && state.player.isPlaying) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            BugeTheme(settings = state.settings) {
                externalMedia?.let { media ->
                    ExternalPlayerWindow(
                        media = media,
                        snapshot = state.player,
                        player = player,
                        onDismiss = ::stopPlaybackAndExit,
                        onTogglePlay = viewModel::togglePlay,
                        onSeek = viewModel::seekTo,
                        onSeekBy = viewModel::seekBy
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleExternalIntent(intent)) {
            stopPlaybackAndExit()
        }
    }

    private fun handleExternalIntent(intent: Intent): Boolean {
        val media = ExternalMediaIntent.toBugeMedia(this, intent)
        if (media == null) {
            return false
        }
        externalMedia = media
        viewModel.play(media)
        return true
    }

    private fun stopPlaybackAndExit() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        viewModel.stopPlaybackAndExit()
        getSystemService(ActivityManager::class.java)?.appTasks?.forEach { it.finishAndRemoveTask() }
        finishAndRemoveTask()
    }
}

@Composable
private fun ExternalPlayerWindow(
    media: BugeMedia,
    snapshot: PlayerSnapshot,
    player: Player?,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit
) {
    val isVideo = media.kind == MediaKind.VIDEO || media.uri.lowercase().let {
        it.endsWith(".mp4") || it.endsWith(".mkv") || it.endsWith(".webm") || it.endsWith(".m3u8")
    }
    val activeSnapshot = if (snapshot.current?.uri == media.uri) snapshot else PlayerSnapshot(current = media)
    var fullscreen by rememberSaveable(media.id) { mutableStateOf(false) }
    var scale by rememberSaveable(media.id) { mutableStateOf(VideoScale.FIT) }

    BackHandler {
        if (fullscreen) fullscreen = false else onDismiss()
    }

    if (fullscreen && isVideo && player != null) {
        ExternalFullscreenPlayer(
            player = player,
            snapshot = activeSnapshot,
            title = media.title,
            scale = scale,
            onScaleChange = { scale = it },
            onTogglePlay = onTogglePlay,
            onSeek = onSeek,
            onSeekBy = onSeekBy,
            onExit = { fullscreen = false }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = .32f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(.94f).widthIn(max = 720.dp).clickable(onClick = {}),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Box(
                            Modifier.size(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.GraphicEq,
                                null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.fillMaxSize(.58f)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.opened_media),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            media.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, stringResource(R.string.close_player))
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (isVideo && player != null) {
                    ExternalVideoSurface(player, scale, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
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
                                modifier = Modifier.size(58.dp),
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).widthIn(max = 280.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.MusicNote,
                                null,
                                modifier = Modifier.size(72.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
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
                ExternalProgress(activeSnapshot, onSeek)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        externalFormatTime(activeSnapshot.positionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (activeSnapshot.durationMs > 0) externalFormatTime(activeSnapshot.durationMs) else stringResource(R.string.live),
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
                        Icon(Icons.Outlined.Replay10, stringResource(R.string.back_10_seconds))
                    }
                    FilledIconButton(onClick = onTogglePlay, modifier = Modifier.size(68.dp)) {
                        Icon(
                            if (activeSnapshot.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            if (activeSnapshot.isPlaying) stringResource(R.string.pause) else stringResource(R.string.play),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    IconButton(onClick = { onSeekBy(10_000) }, modifier = Modifier.size(52.dp)) {
                        Icon(Icons.Outlined.Forward10, stringResource(R.string.forward_10_seconds))
                    }
                }
                if (isVideo && player != null) {
                    Spacer(Modifier.height(8.dp))
                    val scaleOptions = listOf(
                        VideoScale.FIT to "Fit",
                        VideoScale.FILL to "Fill",
                        VideoScale.ZOOM to "Zoom"
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        scaleOptions.forEachIndexed { index, (value, label) ->
                            SegmentedButton(
                                selected = scale == value,
                                onClick = { scale = value },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = scaleOptions.size),
                                icon = {},
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { fullscreen = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Fullscreen, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.fullscreen))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExternalVideoSurface(player: Player, scale: VideoScale, modifier: Modifier, cornerRadius: Int = 20) {
    Surface(modifier = modifier, shape = RoundedCornerShape(cornerRadius.dp), color = ComposeColor.Black) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    useController = false
                    resizeMode = resizeMode(scale)
                    this.player = player
                }
            },
            update = { view ->
                view.player = player
                view.resizeMode = resizeMode(scale)
            }
        )
    }
}

private fun resizeMode(scale: VideoScale): Int = when (scale) {
    VideoScale.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    VideoScale.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    VideoScale.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
}

private fun VideoScale.next(): VideoScale = when (this) {
    VideoScale.FIT -> VideoScale.FILL
    VideoScale.FILL -> VideoScale.ZOOM
    VideoScale.ZOOM -> VideoScale.FIT
}

private fun scaleLabel(scale: VideoScale): String = when (scale) {
    VideoScale.FIT -> "Fit"
    VideoScale.FILL -> "Fill"
    VideoScale.ZOOM -> "Zoom"
}

@Composable
private fun ExternalProgress(snapshot: PlayerSnapshot, onSeek: (Long) -> Unit) {
    val duration = max(snapshot.durationMs, 1L)
    val fraction = if (snapshot.durationMs > 0) {
        (snapshot.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    ExternalWavySeekBar(
        progress = fraction,
        onSeekFraction = { onSeek((it * duration).toLong()) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ExternalWavySeekBar(
    progress: Float,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    color: ComposeColor = MaterialTheme.colorScheme.primary,
    trackColor: ComposeColor = MaterialTheme.colorScheme.surfaceContainerHighest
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
private fun ExternalFullscreenPlayer(
    player: Player,
    snapshot: PlayerSnapshot,
    title: String,
    scale: VideoScale,
    onScaleChange: (VideoScale) -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onExit: () -> Unit
) {
    val activity = LocalContext.current as? Activity
    var controlsVisible by rememberSaveable { mutableStateOf(true) }
    var controlsTick by rememberSaveable { mutableStateOf(0) }
    val reveal: () -> Unit = {
        controlsVisible = true
        controlsTick += 1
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
    LaunchedEffect(controlsTick) {
        if (controlsVisible) {
            kotlinx.coroutines.delay(3_000)
            controlsVisible = false
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(ComposeColor.Black)
            .clickable { if (controlsVisible) controlsVisible = false else reveal() }
    ) {
        ExternalVideoSurface(player, scale, Modifier.fillMaxSize(), cornerRadius = 0)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(animationSpec = tween(BugeMotion.Short4)) +
                scaleIn(initialScale = .96f, animationSpec = tween(BugeMotion.Medium2)),
            exit = fadeOut(animationSpec = tween(BugeMotion.Short4))
        ) {
            Box(Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(24.dp).fillMaxWidth(),
                    color = ComposeColor.Black.copy(alpha = .62f),
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            title,
                            modifier = Modifier.weight(1f),
                            color = ComposeColor.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(onClick = onExit) {
                            Icon(Icons.Filled.Close, stringResource(R.string.exit_fullscreen), tint = ComposeColor.White)
                        }
                    }
                }
                FilledIconButton(
                    onClick = { onTogglePlay(); reveal() },
                    modifier = Modifier.align(Alignment.Center).size(76.dp)
                ) {
                    Icon(
                        if (snapshot.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        null,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(start = 24.dp, end = 24.dp, bottom = 24.dp).fillMaxWidth(),
                    color = ComposeColor.Black.copy(alpha = .68f),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        ExternalProgress(snapshot) { onSeek(it); reveal() }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(externalFormatTime(snapshot.positionMs), color = ComposeColor.White, style = MaterialTheme.typography.labelMedium)
                            Text(
                                if (snapshot.durationMs > 0) externalFormatTime(snapshot.durationMs) else stringResource(R.string.live),
                                color = ComposeColor.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onSeekBy(-10_000); reveal() }) {
                                Icon(Icons.Outlined.Replay10, stringResource(R.string.back_10_seconds), tint = ComposeColor.White)
                            }
                            val scaleOptions = listOf(
                                VideoScale.FIT to "Fit",
                                VideoScale.FILL to "Fill",
                                VideoScale.ZOOM to "Zoom"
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
                                Icon(Icons.Outlined.Forward10, stringResource(R.string.forward_10_seconds), tint = ComposeColor.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun externalFormatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val total = ms / 1_000
    val hours = total / 3_600
    val minutes = (total % 3_600) / 60
    val seconds = total % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}
