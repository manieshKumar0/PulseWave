package com.example.ui.screens

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.media3.common.Player
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.example.data.model.LyricLine
import com.example.data.model.LyricNoteDoc
import com.example.data.model.PulseRoomDoc
import com.example.data.model.SoundscapePreset
import com.example.data.model.Track
import com.example.data.model.UserProfile
import com.example.data.remote.YouTubeMusicClient
import com.example.media.PlaybackUiState
import com.example.ui.components.BeatReactiveLyricState
import com.example.ui.components.BeatReactiveWaveformCanvas
import com.example.ui.components.ContinuousDownloadIndicator
import com.example.ui.components.CreatePulseRoomDialog
import com.example.ui.components.DownloadShimmerProgressBar
import com.example.ui.components.EqualizerControlPanel
import com.example.ui.components.NeonSkylineBackgroundOverlay
import com.example.ui.components.ObsidianGlassCard
import com.example.ui.components.PulseRoomStatusBadge
import com.example.ui.components.PulseWaveBrandLogo
import com.example.ui.components.SwipeToDismissMusicCard
import com.example.ui.components.SyncedLyricsDisplay
import com.example.ui.components.TrackArtworkThumb
import com.example.ui.components.VisualizerRenderConfig
import com.example.ui.components.VisualizerStyle
import com.example.ui.components.dynamicAmbientGlow
import com.example.ui.components.formatMillis
import com.example.ui.theme.CoralWave
import com.example.ui.theme.LocalThemeLightFraction
import com.example.ui.theme.MintElectric
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.UltravioletPulse
import com.example.ui.viewmodel.UiState
import kotlin.math.roundToInt

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackUiState,
    parsedLyrics: List<LyricLine>,
    isLoadingLyrics: Boolean = false,
    aiTrackStory: UiState<String>?,
    lyricNotes: List<LyricNoteDoc>,
    albumAccent: Color?,
    dynamicGlowEnabled: Boolean = true,
    downloadProgress: Float?,
    visualizerStyleIndex: Int = 2,
    visualizerHeightDp: Int = 0,
    visualizerVerticalPaddingDp: Int = 4,
    visualizerHorizontalPaddingDp: Int = 0,
    visualizerParticleMotionScale: Float = 1.0f,
    visualizerIntensityScale: Float = 1.0f,
    activePulseRoom: PulseRoomDoc? = null,
    currentUserId: String = "",
    isSignedIn: Boolean = true,
    knownUsers: List<UserProfile> = emptyList(),
    defaultRoomName: String = "My Listening Room",
    containerCornerDp: Dp = 0.dp,
    onPredictiveBackProgress: (progress: Float, edge: Int, isActive: Boolean) -> Unit = { _, _, _ -> },
    onRequestSignIn: (String) -> Unit = {},
    onConnectYouTube: () -> Unit = {},
    onRetryPlayback: () -> Unit = {},
    onOpenPulseRoom: (PulseRoomDoc) -> Unit = {},
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: (Track) -> Unit,
    onDownloadClick: (Track) -> Unit,
    onShareClick: (Track) -> Unit,
    onStartPulseRoom: (roomName: String, moodTag: String, track: Track) -> Unit,
    onRetryLyrics: (Track, String?, String?) -> Unit = { _, _, _ -> },
    onGenerateAiStory: (Track) -> Unit,
    onAddLyricNote: (Track, Long, String) -> Unit,
    onPlayQueueTrack: (Track) -> Unit = {},
    onRemoveQueueTrack: (Int) -> Unit = {},
    onMoveQueueTrack: (Int, Int) -> Unit = { _, _ -> },
    onStartSleepTimer: (Int) -> Unit = {},
    onCancelSleepTimer: () -> Unit = {},
    onToggleEqEnabled: (Boolean) -> Unit = {},
    onSelectEqPreset: (SoundscapePreset) -> Unit = {},
    onUpdateEqBand: (Int, Int) -> Unit = { _, _ -> },
    onUpdateEqBassBoost: (Int) -> Unit = {},
    onUpdateEqReverb: (Int) -> Unit = {},
    onResetEqualizer: () -> Unit = {},
    onOpenVisualizerSettings: () -> Unit = {},
    onArtistClick: (String) -> Unit = {}
) {
    val track = playbackState.currentTrack ?: return
    val glowPrimary = albumAccent ?: MaterialTheme.colorScheme.primary
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val headerScope = rememberCoroutineScope()
    val visualizerStyle = VisualizerStyle.fromIndex(visualizerStyleIndex)
    val visualizerConfig = remember(
        visualizerStyle,
        visualizerHeightDp,
        visualizerVerticalPaddingDp,
        visualizerHorizontalPaddingDp
    ) {
        VisualizerRenderConfig(
            height = if (visualizerHeightDp > 0) visualizerHeightDp.dp else visualizerStyle.preferredHeightDp,
            horizontalPadding = visualizerHorizontalPaddingDp.dp,
            verticalPadding = visualizerVerticalPaddingDp.dp
        )
    }
    var selectedStudioTab by remember { mutableIntStateOf(0) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showCreateRoomDialog by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }
    val studioTabs = listOf("Player", "Lyrics")

    var backSwipeProgress by remember { mutableFloatStateOf(0f) }
    var backSwipeEdge by remember { mutableIntStateOf(0) }

    val chevronDipOffsetY = remember { Animatable(0f) }
    val chevronPressScale = remember { Animatable(1f) }
    val triggerMinimizeWithFeedback: () -> Unit = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        headerScope.launch {
            launch {
                chevronPressScale.snapTo(0.80f)
                chevronPressScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.48f, stiffness = 520f)
                )
            }
            chevronDipOffsetY.snapTo(0f)
            chevronDipOffsetY.animateTo(
                targetValue = 9f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 700f)
            )
            chevronDipOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 180)
            )
        }
        onClose()
    }

    PredictiveBackHandler(
        enabled = !showQueueSheet && !showSleepTimerSheet && !showEqualizerSheet && !showCreateRoomDialog && !showMoreMenu
    ) { progressFlow ->
        onPredictiveBackProgress(backSwipeProgress, backSwipeEdge, true)
        try {
            progressFlow.collect { backEvent ->
                backSwipeProgress = backEvent.progress.coerceIn(0f, 1f)
                backSwipeEdge = backEvent.swipeEdge
                onPredictiveBackProgress(backSwipeProgress, backSwipeEdge, true)
            }
            onPredictiveBackProgress(backSwipeProgress, backSwipeEdge, false)
            backSwipeProgress = 0f
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClose()
        } catch (_: CancellationException) {
            backSwipeProgress = 0f
            onPredictiveBackProgress(0f, backSwipeEdge, false)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (containerCornerDp > 0.dp) {
                    Modifier.clip(RoundedCornerShape(containerCornerDp))
                } else {
                    Modifier
                }
            )
            .background(MaterialTheme.colorScheme.background)
            .then(
                if (dynamicGlowEnabled) {
                    Modifier.dynamicAmbientGlow(glowPrimary, UltravioletPulse, intensity = 0.42f)
                } else {
                    Modifier
                }
            )
    ) {
        if (visualizerStyle == VisualizerStyle.NEON_SKYLINE && selectedStudioTab == 0) {
            NeonSkylineBackgroundOverlay(
                energy = playbackState.beatPulseEnergy,
                isPlaying = playbackState.isPlaying,
                positionMs = playbackState.positionMs,
                bpm = track.bpm,
                primaryColor = glowPrimary,
                secondaryColor = UltravioletPulse,
                dynamicGlowEnabled = dynamicGlowEnabled,
                config = visualizerConfig,
                particleMotionScale = visualizerParticleMotionScale,
                skylineIntensityScale = visualizerIntensityScale,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("neon_skyline_background_visualizer")
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
        // Header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = triggerMinimizeWithFeedback,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .minimumInteractiveComponentSize()
                    .graphicsLayer {
                        scaleX = chevronPressScale.value
                        scaleY = chevronPressScale.value
                        translationY = chevronDipOffsetY.value * density.density
                    }
                    .testTag("collapse_now_playing")
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse player")
            }

            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                PulseWaveBrandLogo(
                    size = 34.dp,
                    showBackdrop = false
                )
                Text(
                    text = "ulseWave",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Normal,
                        fontSize = 23.sp,
                        lineHeight = 26.sp,
                        letterSpacing = 0.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.offset(x = (-3).dp, y = (-0.5).dp)
                )
            }

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onShareClick(track) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("now_playing_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share track")
                }

                Box {
                    IconButton(
                        onClick = { showMoreMenu = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("now_playing_more_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More player options"
                        )
                    }

                    val sleepRemaining = playbackState.sleepTimerRemainingMs
                    val isSleepActive = sleepRemaining != null && sleepRemaining > 0L
                    val isRoomActive = activePulseRoom != null && activePulseRoom.active
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.widthIn(min = 224.dp)
                    ) {
                        val isDownloadingTrack = downloadProgress != null
                        DropdownMenuItem(
                            text = {
                                if (isDownloadingTrack) {
                                    val progressValue = downloadProgress ?: 0f
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (progressValue < 0.04f) "Preparing…" else "Downloading",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${(progressValue * 100).roundToInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MintElectric
                                            )
                                        }
                                        DownloadShimmerProgressBar(
                                            progress = progressValue,
                                            accentColor = MintElectric
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (track.isDownloaded) "Remove Offline Download" else "Download Offline"
                                    )
                                }
                            },
                            leadingIcon = {
                                if (isDownloadingTrack) {
                                    ContinuousDownloadIndicator(
                                        progress = downloadProgress ?: 0f,
                                        size = 22.dp,
                                        accentColor = MintElectric
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (track.isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = if (track.isDownloaded) MintElectric else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            },
                            colors = MenuDefaults.itemColors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledLeadingIconColor = MintElectric
                            ),
                            enabled = !isDownloadingTrack,
                            onClick = {
                                showMoreMenu = false
                                onDownloadClick(track)
                            },
                            modifier = Modifier.testTag("more_menu_download")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (playbackState.queue.isNotEmpty()) {
                                        "Up Next Queue (${playbackState.queue.size})"
                                    } else {
                                        "Up Next Queue"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                showQueueSheet = true
                            },
                            modifier = Modifier.testTag("more_menu_queue")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (playbackState.eqEnabled) {
                                        "Equalizer · ${playbackState.activeSoundscape.name}"
                                    } else {
                                        "Equalizer · Off"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Equalizer,
                                    contentDescription = null,
                                    tint = if (playbackState.eqEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                showEqualizerSheet = true
                            },
                            modifier = Modifier.testTag("more_menu_equalizer")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isSleepActive) {
                                        "Sleep Timer · ${formatMillis(sleepRemaining!!)}"
                                    } else {
                                        "Sleep Timer"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bedtime,
                                    contentDescription = null,
                                    tint = if (isSleepActive) MintElectric else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                showSleepTimerSheet = true
                            },
                            modifier = Modifier.testTag("more_menu_sleep_timer")
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )

                        DropdownMenuItem(
                            text = { Text("Visualizer Studio") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                onOpenVisualizerSettings()
                            },
                            modifier = Modifier.testTag("more_menu_visualizer")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isRoomActive) "Open PulseRoom" else "Start PulseRoom"
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Radio,
                                    contentDescription = null,
                                    tint = if (isRoomActive) MintElectric else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                if (!isSignedIn) {
                                    onRequestSignIn("PulseRooms co-listening")
                                } else if (activePulseRoom != null && activePulseRoom.active) {
                                    onOpenPulseRoom(activePulseRoom)
                                } else {
                                    showCreateRoomDialog = true
                                }
                            },
                            modifier = Modifier.testTag("more_menu_pulseroom")
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = activePulseRoom != null && activePulseRoom.active,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            activePulseRoom?.let { room ->
                PulseRoomStatusBadge(
                    room = room,
                    currentUserId = currentUserId,
                    knownUsers = knownUsers,
                    onOpenRoom = { onOpenPulseRoom(room) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedStudioTab,
            containerColor = Color.Transparent
        ) {
            studioTabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedStudioTab == idx,
                    onClick = { selectedStudioTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    modifier = Modifier.testTag("studio_tab_${title.lowercase()}")
                )
            }
        }

        when (selectedStudioTab) {
            0 -> PlayerTab(
                track = track,
                playbackState = playbackState,
                glowPrimary = glowPrimary,
                visualizerStyle = visualizerStyle,
                visualizerConfig = visualizerConfig,
                visualizerParticleMotionScale = visualizerParticleMotionScale,
                visualizerIntensityScale = visualizerIntensityScale,
                onTogglePlayPause = onTogglePlayPause,
                onSeekTo = onSeekTo,
                onSkipNext = onSkipNext,
                onSkipPrevious = onSkipPrevious,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onToggleLike = { onToggleLike(track) },
                onConnectYouTube = onConnectYouTube,
                onRetryPlayback = onRetryPlayback,
                onArtistClick = onArtistClick
            )
            else -> LyricCanvasTab(
                track = track,
                playbackState = playbackState,
                parsedLyrics = parsedLyrics,
                isLoadingLyrics = isLoadingLyrics,
                aiTrackStory = aiTrackStory,
                lyricNotes = lyricNotes,
                glowPrimary = glowPrimary,
                dynamicGlowEnabled = dynamicGlowEnabled,
                visualizerStyle = visualizerStyle,
                visualizerParticleMotionScale = visualizerParticleMotionScale,
                visualizerIntensityScale = visualizerIntensityScale,
                isSignedIn = isSignedIn,
                onRequestSignIn = onRequestSignIn,
                onSeekTo = onSeekTo,
                onRetryLyrics = { customTitle, customArtist ->
                    onRetryLyrics(track, customTitle, customArtist)
                },
                onGenerateAiStory = { onGenerateAiStory(track) },
                onAddLyricNote = { note -> onAddLyricNote(track, playbackState.positionMs, note) }
            )
        }
    }
    }

    if (showCreateRoomDialog) {
        CreatePulseRoomDialog(
            defaultRoomName = defaultRoomName,
            seedTrack = track,
            onDismiss = { showCreateRoomDialog = false },
            onConfirmCreate = { roomName, moodTag ->
                showCreateRoomDialog = false
                onStartPulseRoom(roomName, moodTag, track)
            }
        )
    }

    if (showQueueSheet) {
        UpNextQueueSheet(
            queue = playbackState.queue,
            activeTrackId = track.id,
            glowPrimary = glowPrimary,
            onSelectTrack = { queuedTrack ->
                showQueueSheet = false
                onPlayQueueTrack(queuedTrack)
            },
            onRemoveTrack = onRemoveQueueTrack,
            onMoveTrack = onMoveQueueTrack,
            onArtistClick = { artist ->
                showQueueSheet = false
                onArtistClick(artist)
            },
            onDismiss = { showQueueSheet = false }
        )
    }

    if (showSleepTimerSheet) {
        QuickSleepTimerSheet(
            remainingMs = playbackState.sleepTimerRemainingMs,
            glowPrimary = glowPrimary,
            onStartTimer = { mins ->
                onStartSleepTimer(mins)
                showSleepTimerSheet = false
            },
            onCancelTimer = {
                onCancelSleepTimer()
                showSleepTimerSheet = false
            },
            onDismiss = { showSleepTimerSheet = false }
        )
    }

    if (showEqualizerSheet) {
        QuickEqualizerSheet(
            playbackState = playbackState,
            onToggleEqEnabled = onToggleEqEnabled,
            onSelectPreset = onSelectEqPreset,
            onUpdateBand = onUpdateEqBand,
            onUpdateBassBoost = onUpdateEqBassBoost,
            onUpdateReverbPreset = onUpdateEqReverb,
            onResetEqualizer = onResetEqualizer,
            onDismiss = { showEqualizerSheet = false }
        )
    }
}

@Composable
private fun PlayerTab(
    track: Track,
    playbackState: PlaybackUiState,
    glowPrimary: Color,
    visualizerStyle: VisualizerStyle,
    visualizerConfig: VisualizerRenderConfig,
    visualizerParticleMotionScale: Float,
    visualizerIntensityScale: Float,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: () -> Unit,
    onConnectYouTube: () -> Unit,
    onRetryPlayback: () -> Unit,
    onArtistClick: (String) -> Unit
) {
    val targetHeight = visualizerConfig.height ?: visualizerStyle.preferredHeightDp
    val visualizerHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = spring(stiffness = 380f),
        label = "now_playing_visualizer_height"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val haptics = LocalHapticFeedback.current
            val likeScale by animateFloatAsState(
                targetValue = if (track.isLiked) 1.16f else 1.0f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
                label = "now_playing_like_scale"
            )
            val posterShape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(254.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = posterShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.70f),
                        spotColor = Color.Black.copy(alpha = 0.90f)
                    )
            ) {
                TrackArtworkThumb(
                    artworkUrl = track.displayArtworkUri,
                    title = track.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("now_playing_album_poster"),
                    cornerRadius = 18.dp
                )

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleLike()
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("now_playing_like_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.44f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (track.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (track.isLiked) "Unlike track" else "Like track",
                                tint = if (track.isLiked) CoralWave else Color.White.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        scaleX = likeScale
                                        scaleY = likeScale
                                    }
                            )
                        }
                    }
                }
            }

        if (visualizerStyle != VisualizerStyle.NEON_SKYLINE) {
            BeatReactiveWaveformCanvas(
                energy = playbackState.beatPulseEnergy,
                isPlaying = playbackState.isPlaying,
                primaryColor = glowPrimary,
                secondaryColor = UltravioletPulse,
                positionMs = playbackState.positionMs,
                bpm = track.bpm,
                style = visualizerStyle,
                config = visualizerConfig,
                particleMotionScale = visualizerParticleMotionScale,
                skylineIntensityScale = visualizerIntensityScale,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(visualizerHeight)
                    .testTag("now_playing_visualizer")
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val clickableTrackArtist = YouTubeMusicClient.extractPrimaryArtistName(track.artist)
            if (clickableTrackArtist.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onArtistClick(clickableTrackArtist) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("now_playing_artist_button")
                ) {
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.titleMedium.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open artist page",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                        modifier = Modifier
                            .size(18.dp)
                            .offset(y = (-1).dp)
                    )
                }
            } else {
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedVisibility(
            visible = playbackState.playbackError != null,
            enter = fadeIn(tween(180)) + expandVertically(),
            exit = fadeOut(tween(140)) + shrinkVertically()
        ) {
            val errorText = playbackState.playbackError.orEmpty()
            val isConnectivityIssue = errorText.contains("offline", ignoreCase = true) ||
                errorText.contains("Network error", ignoreCase = true) ||
                errorText.contains("timed out", ignoreCase = true) ||
                errorText.contains("connection", ignoreCase = true)
            val needsSignIn = YouTubeMusicClient.isYouTubeSignInSuggestionError(errorText)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("now_playing_error_banner")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isConnectivityIssue) Icons.Rounded.WifiOff else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (needsSignIn) {
                            Button(
                                onClick = onConnectYouTube,
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("now_playing_connect_youtube_button")
                            ) {
                                Text("Connect YouTube")
                            }
                        }
                        OutlinedButton(
                            onClick = onRetryPlayback,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("now_playing_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Retry",
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        val duration = playbackState.durationMs.coerceAtLeast(1L)
        var draggingPos by remember(track.id) { mutableStateOf<Float?>(null) }
        val sliderValue = draggingPos ?: playbackState.positionMs.toFloat().coerceIn(0f, duration.toFloat())

        Column(modifier = Modifier.fillMaxWidth()) {
            PulseSeekBar(
                value = sliderValue,
                maxValue = duration.toFloat(),
                onValueChange = { draggingPos = it },
                onValueChangeFinished = {
                    draggingPos?.let { onSeekTo(it.toLong()) }
                    draggingPos = null
                },
                activeColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_seek_slider")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatMillis(sliderValue.toLong()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatMillis(duration),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Transport Controls
        val transportScope = rememberCoroutineScope()
        val playInteractionSource = remember { MutableInteractionSource() }
        val isPlayPressed by playInteractionSource.collectIsPressedAsState()
        val playHoldScale by animateFloatAsState(
            targetValue = if (isPlayPressed) 0.90f else 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
            label = "play_hold_scale"
        )
        val playElevation by animateDpAsState(
            targetValue = if (isPlayPressed) 3.dp else 10.dp,
            animationSpec = spring(stiffness = 700f),
            label = "play_elevation"
        )
        val playTapKick = remember { Animatable(1f) }
        val playHaloAlpha = remember { Animatable(0f) }
        val playHaloScale = remember { Animatable(1f) }
        val visualPlayScale = if (isPlayPressed) playHoldScale else playTapKick.value

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleShuffle,
                modifier = Modifier
                    .offset(x = (-8).dp)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (playbackState.shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(27.dp)
                )
            }
            IconButton(
                onClick = onSkipPrevious,
                modifier = Modifier
                    .offset(x = (-5).dp)
                    .minimumInteractiveComponentSize()
                    .testTag("player_prev_button")
            ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", modifier = Modifier.size(38.dp))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            scaleX = playHaloScale.value
                            scaleY = playHaloScale.value
                            alpha = playHaloAlpha.value
                        }
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        transportScope.launch {
                            playTapKick.snapTo(0.88f)
                            playTapKick.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = 0.42f, stiffness = 500f)
                            )
                        }
                        transportScope.launch {
                            playHaloAlpha.snapTo(0.50f)
                            playHaloScale.snapTo(0.94f)
                            launch {
                                playHaloScale.animateTo(
                                    targetValue = 1.36f,
                                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                                )
                            }
                            playHaloAlpha.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 320)
                            )
                        }
                        onTogglePlayPause()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = playElevation,
                    interactionSource = playInteractionSource,
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            scaleX = visualPlayScale
                            scaleY = visualPlayScale
                        }
                        .testTag("player_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = playbackState.isBuffering to playbackState.isPlaying,
                            transitionSpec = {
                                (scaleIn(
                                    initialScale = 0.72f,
                                    animationSpec = spring(dampingRatio = 0.52f, stiffness = 620f)
                                ) + fadeIn(tween(110))) togetherWith
                                    (scaleOut(targetScale = 0.72f, animationSpec = tween(90)) + fadeOut(tween(90)))
                            },
                            label = "play_pause_icon_morph"
                        ) { (buffering, playing) ->
                            if (buffering) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.6.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }
                }
            }
            IconButton(
                onClick = onSkipNext,
                modifier = Modifier
                    .offset(x = 5.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("player_next_button")
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", modifier = Modifier.size(38.dp))
            }
            IconButton(
                onClick = onCycleRepeat,
                modifier = Modifier
                    .offset(x = 8.dp)
                    .minimumInteractiveComponentSize()
            ) {
                val icon = if (playbackState.repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Rounded.RepeatOne
                } else {
                    Icons.Rounded.Repeat
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Repeat mode",
                    tint = if (playbackState.repeatMode != Player.REPEAT_MODE_OFF) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(27.dp)
                )
            }
        }
        }
    }
}

@Composable
private fun PulseSeekBar(
    value: Float,
    maxValue: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val safeMax = maxValue.coerceAtLeast(1f)
    val fraction = (value / safeMax).coerceIn(0f, 1f)
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val lightFraction = LocalThemeLightFraction.current
    val inactiveTrackColor = lerp(
        Color.Black.copy(alpha = 0.36f),
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
        lightFraction
    )

    var trackWidthPx by remember { mutableIntStateOf(0) }
    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    val isInteracting = isPressed || isDragging

    val thumbWidthDp by animateDpAsState(
        targetValue = if (isInteracting) 7.dp else 5.5.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "seekbar_thumb_width"
    )
    val thumbHeightDp by animateDpAsState(
        targetValue = if (isInteracting) 29.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "seekbar_thumb_height"
    )

    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val latestMax by rememberUpdatedState(safeMax)

    fun valueForX(x: Float): Float {
        val totalW = trackWidthPx.toFloat().coerceAtLeast(1f)
        val thumbPx = with(density) { thumbWidthDp.toPx() }
        val usable = (totalW - thumbPx).coerceAtLeast(1f)
        val frac = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
        return frac * latestMax
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .onSizeChanged { trackWidthPx = it.width }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(0f, safeMax),
                    range = 0f..safeMax
                )
                setProgress { targetValue ->
                    latestOnValueChange(targetValue.coerceIn(0f, safeMax))
                    latestOnFinished()
                    true
                }
            }
            .pointerInput(safeMax) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { offset ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnValueChange(valueForX(offset.x))
                        latestOnFinished()
                    }
                )
            }
            .pointerInput(safeMax) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnValueChange(valueForX(offset.x))
                    },
                    onDragEnd = {
                        isDragging = false
                        latestOnFinished()
                    },
                    onDragCancel = {
                        isDragging = false
                        latestOnFinished()
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        latestOnValueChange(valueForX(change.position.x))
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackH = 11.dp.toPx()
            val trackTop = (size.height - trackH) / 2f
            val trackRadius = trackH / 2f
            val thumbW = thumbWidthDp.toPx()
            val thumbH = thumbHeightDp.toPx()
            val thumbHalfW = thumbW / 2f
            val thumbRadius = thumbW / 2f
            val thumbCenterX = (thumbHalfW + fraction * (size.width - thumbW))
                .coerceIn(thumbHalfW, (size.width - thumbHalfW).coerceAtLeast(thumbHalfW))

            val trackPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = trackTop,
                        right = size.width,
                        bottom = trackTop + trackH,
                        cornerRadius = CornerRadius(trackRadius, trackRadius)
                    )
                )
            }

            // Full inactive bar
            drawPath(
                path = trackPath,
                color = inactiveTrackColor
            )

            // Active progress bar clipped cleanly inside outer pill caps, flush with thumb center
            clipPath(trackPath) {
                drawRect(
                    color = activeColor,
                    topLeft = Offset(0f, trackTop),
                    size = Size(width = thumbCenterX, height = trackH)
                )
            }

            val thumbLeft = thumbCenterX - thumbHalfW
            val thumbTop = (size.height - thumbH) / 2f

            // Subtle lifted drop shadow behind vertical pill thumb
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(thumbLeft - 1.dp.toPx(), thumbTop + 1.dp.toPx()),
                size = Size(thumbW + 2.dp.toPx(), thumbH + 1.dp.toPx()),
                cornerRadius = CornerRadius(thumbRadius + 1.dp.toPx(), thumbRadius + 1.dp.toPx())
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(thumbLeft - 0.5.dp.toPx(), thumbTop + 0.5.dp.toPx()),
                size = Size(thumbW + 1.dp.toPx(), thumbH + 0.5.dp.toPx()),
                cornerRadius = CornerRadius(thumbRadius + 0.5.dp.toPx(), thumbRadius + 0.5.dp.toPx())
            )

            // Vertical rounded-pill thumb
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbRadius, thumbRadius)
            )
        }
    }
}

@Composable
private fun LyricCanvasTab(
    track: Track,
    playbackState: PlaybackUiState,
    parsedLyrics: List<LyricLine>,
    isLoadingLyrics: Boolean,
    aiTrackStory: UiState<String>?,
    lyricNotes: List<LyricNoteDoc>,
    glowPrimary: Color,
    dynamicGlowEnabled: Boolean,
    visualizerStyle: VisualizerStyle,
    visualizerParticleMotionScale: Float,
    visualizerIntensityScale: Float,
    isSignedIn: Boolean,
    onRequestSignIn: (String) -> Unit,
    onSeekTo: (Long) -> Unit,
    onRetryLyrics: (String?, String?) -> Unit,
    onGenerateAiStory: () -> Unit,
    onAddLyricNote: (String) -> Unit
) {
    val beatState = remember(
        playbackState.positionMs,
        playbackState.durationMs,
        playbackState.isPlaying,
        track.bpm,
        playbackState.beatPulseEnergy,
        playbackState.beatPhase,
        glowPrimary
    ) {
        BeatReactiveLyricState(
            positionMs = playbackState.positionMs,
            durationMs = playbackState.durationMs,
            isPlaying = playbackState.isPlaying,
            bpm = track.bpm,
            beatEnergy = playbackState.beatPulseEnergy,
            beatPhase = playbackState.beatPhase,
            primaryAccent = glowPrimary,
            secondaryAccent = UltravioletPulse
        )
    }

    var noteDraft by remember { mutableStateOf("") }
    var showManualLyricsSearch by remember(track.id) { mutableStateOf(false) }
    var customTitleQuery by remember(track.id) { mutableStateOf(track.title) }
    var customArtistQuery by remember(track.id) {
        val defaultArtist = if (track.artist.equals("Local Device", true) || track.artist.equals("Cloud Drive", true)) "" else track.artist
        mutableStateOf(defaultArtist)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BeatReactiveWaveformCanvas(
            energy = playbackState.beatPulseEnergy,
            isPlaying = playbackState.isPlaying,
            primaryColor = glowPrimary,
            secondaryColor = UltravioletPulse,
            positionMs = playbackState.positionMs,
            bpm = track.bpm,
            dynamicGlowEnabled = dynamicGlowEnabled,
            style = visualizerStyle,
            particleMotionScale = visualizerParticleMotionScale,
            skylineIntensityScale = visualizerIntensityScale,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        )

        ObsidianGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            cornerRadius = 22.dp,
            accentTint = glowPrimary
        ) {
            SyncedLyricsDisplay(
                lines = parsedLyrics,
                beatState = beatState,
                lyricNotes = lyricNotes,
                onSeekTo = onSeekTo,
                emptyContent = {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isLoadingLyrics) {
                            CircularProgressIndicator()
                            Text(
                                text = "Fetching synced lyrics for \"${track.title}\"...",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "No synced LRC lyrics found yet for \"${track.title}\"",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Device files with missing ID3 tags can be matched by entering the song title & artist below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onRetryLyrics(null, null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("retry_fetch_lyrics_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Fetch Lyrics", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { showManualLyricsSearch = !showManualLyricsSearch },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("toggle_manual_lyrics_search")
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Match Song", maxLines = 1)
                                }
                            }

                            if (showManualLyricsSearch) {
                                OutlinedTextField(
                                    value = customTitleQuery,
                                    onValueChange = { customTitleQuery = it },
                                    label = { Text("Song Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("lyrics_custom_title_input")
                                )
                                OutlinedTextField(
                                    value = customArtistQuery,
                                    onValueChange = { customArtistQuery = it },
                                    label = { Text("Artist (Optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("lyrics_custom_artist_input")
                                )
                                Button(
                                    onClick = {
                                        onRetryLyrics(customTitleQuery, customArtistQuery)
                                    },
                                    enabled = customTitleQuery.isNotBlank(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("search_custom_lyrics_button")
                                ) {
                                    Text("Search Lyrics Online")
                                }
                            }

                            Button(
                                onClick = onGenerateAiStory,
                                modifier = Modifier.height(48.dp).testTag("generate_ai_vibe_story_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Generate AI Vibe Liner Notes")
                            }
                        }

                        when (aiTrackStory) {
                            is UiState.Loading -> CircularProgressIndicator()
                            is UiState.Success -> {
                                Text(
                                    text = aiTrackStory.data,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            is UiState.Error -> {
                                Text(aiTrackStory.message, color = MaterialTheme.colorScheme.error)
                            }
                            null -> Unit
                        }
                    }
                }
            )
        }

        if (isSignedIn) {
            // Shared Friend Lyric Notes
            if (lyricNotes.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(lyricNotes, key = { it.id }) { note ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.clickable { onSeekTo(note.timestampMs) }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "${note.authorName} @ ${formatMillis(note.timestampMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(note.noteText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("Pin friend note @ ${formatMillis(playbackState.positionMs)}") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("lyric_note_input")
                )
                Button(
                    onClick = {
                        if (noteDraft.isNotBlank()) {
                            onAddLyricNote(noteDraft)
                            noteDraft = ""
                        }
                    },
                    modifier = Modifier.height(50.dp).testTag("pin_lyric_note_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Pin lyric note")
                }
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Sign in with Google to view & pin friend lyric notes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onRequestSignIn("Friend lyric notes") },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("lyric_notes_sign_in_button")
                    ) {
                        Text("Sign in")
                    }
                }
            }
        }
    }
}

private data class QueueSheetEntry(
    val originalIndex: Int,
    val key: String,
    val track: Track
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpNextQueueSheet(
    queue: List<Track>,
    activeTrackId: String,
    glowPrimary: Color,
    onSelectTrack: (Track) -> Unit,
    onRemoveTrack: (Int) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onArtistClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val queueListState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    var visibleLimit by remember { mutableIntStateOf(50) }

    val baseQueue = remember(queue, visibleLimit) {
        val capped = queue.take(visibleLimit)
        val seenCounts = mutableMapOf<String, Int>()
        capped.mapIndexed { idx, item ->
            val occurrence = seenCounts[item.id] ?: 0
            seenCounts[item.id] = occurrence + 1
            QueueSheetEntry(
                originalIndex = idx,
                key = "${item.id}_$occurrence",
                track = item
            )
        }
    }

    var draggingKey by remember { mutableStateOf<String?>(null) }
    var draggingOffsetY by remember { mutableFloatStateOf(0f) }
    var dragStartIndex by remember { mutableIntStateOf(-1) }
    var dragDirection by remember { mutableIntStateOf(0) }
    var workingQueue by remember { mutableStateOf(baseQueue) }

    LaunchedEffect(baseQueue, draggingKey) {
        if (draggingKey == null) {
            workingQueue = baseQueue
        }
    }

    val latestWorkingQueue by rememberUpdatedState(workingQueue)
    val latestOnMoveTrack by rememberUpdatedState(onMoveTrack)

    fun clampDragOffset(entryKey: String) {
        val list = latestWorkingQueue
        val currentIdx = list.indexOfFirst { it.key == entryKey }
        if (currentIdx < 0) return

        val layoutInfo = queueListState.layoutInfo
        val visibleInfos = layoutInfo.visibleItemsInfo
        val draggedInfo = visibleInfos.firstOrNull { it.key == entryKey } ?: return
        if (draggedInfo.index != currentIdx) return

        val queueVisibleInfos = visibleInfos.filter { it.index in list.indices }
        val firstVisible = queueVisibleInfos.firstOrNull() ?: return
        val lastVisible = queueVisibleInfos.lastOrNull() ?: return

        val minTop = if (!queueListState.canScrollBackward) {
            firstVisible.offset.toFloat()
        } else {
            layoutInfo.viewportStartOffset.toFloat()
        }
        val maxBottom = if (!queueListState.canScrollForward) {
            (lastVisible.offset + lastVisible.size).toFloat()
        } else {
            layoutInfo.viewportEndOffset.toFloat()
        }
        val maxTop = (maxBottom - draggedInfo.size).coerceAtLeast(minTop)
        val clampedTop = (draggedInfo.offset + draggingOffsetY).coerceIn(minTop, maxTop)
        draggingOffsetY = clampedTop - draggedInfo.offset
    }

    fun trySwapDraggedItem(entryKey: String): Boolean {
        val list = latestWorkingQueue
        val currentIdx = list.indexOfFirst { it.key == entryKey }
        if (currentIdx < 0) return false

        val visibleInfos = queueListState.layoutInfo.visibleItemsInfo
        val draggedInfo = visibleInfos.firstOrNull { it.key == entryKey } ?: return false
        // Wait until LazyColumn finishes laying out any previous swap
        if (draggedInfo.index != currentIdx) return false

        val draggedTop = draggedInfo.offset + draggingOffsetY
        val draggedBottom = draggedTop + draggedInfo.size

        if (draggingOffsetY > 0f && currentIdx < list.lastIndex) {
            val nextKey = list[currentIdx + 1].key
            val nextInfo = visibleInfos.firstOrNull { it.key == nextKey }
            if (nextInfo != null &&
                nextInfo.index == currentIdx + 1 &&
                draggedBottom > nextInfo.offset + (nextInfo.size * 0.5f)
            ) {
                val mutable = list.toMutableList()
                val moved = mutable.removeAt(currentIdx)
                mutable.add(currentIdx + 1, moved)
                workingQueue = mutable
                queueListState.requestScrollToItem(
                    index = queueListState.firstVisibleItemIndex,
                    scrollOffset = queueListState.firstVisibleItemScrollOffset
                )
                draggingOffsetY -= (nextInfo.offset - draggedInfo.offset).toFloat()
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                return true
            }
        } else if (draggingOffsetY < 0f && currentIdx > 0) {
            val prevKey = list[currentIdx - 1].key
            val prevInfo = visibleInfos.firstOrNull { it.key == prevKey }
            if (prevInfo != null &&
                prevInfo.index == currentIdx - 1 &&
                draggedTop < prevInfo.offset + (prevInfo.size * 0.5f)
            ) {
                val mutable = list.toMutableList()
                val moved = mutable.removeAt(currentIdx)
                mutable.add(currentIdx - 1, moved)
                workingQueue = mutable
                queueListState.requestScrollToItem(
                    index = queueListState.firstVisibleItemIndex,
                    scrollOffset = queueListState.firstVisibleItemScrollOffset
                )
                draggingOffsetY += (draggedInfo.offset - prevInfo.offset).toFloat()
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                return true
            }
        }
        return false
    }

    LaunchedEffect(draggingKey) {
        val activeKey = draggingKey ?: return@LaunchedEffect
        val edgeZonePx = with(density) { 64.dp.toPx() }
        val maxSpeedPxPerSec = with(density) { 680.dp.toPx() }
        var lastFrameNanos = withFrameNanos { it }
        while (isActive && draggingKey == activeKey) {
            val frameNanos = withFrameNanos { it }
            val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastFrameNanos = frameNanos

            val list = latestWorkingQueue
            val currentIdx = list.indexOfFirst { it.key == activeKey }
            val layoutInfo = queueListState.layoutInfo
            val draggedInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == activeKey }
            if (draggedInfo != null && currentIdx >= 0 && draggedInfo.index == currentIdx && dt > 0f) {
                val visualTop = draggedInfo.offset + draggingOffsetY
                val visualBottom = visualTop + draggedInfo.size
                val topThreshold = layoutInfo.viewportStartOffset + edgeZonePx
                val bottomThreshold = layoutInfo.viewportEndOffset - edgeZonePx

                val scrollDelta = when {
                    dragDirection < 0 && visualTop < topThreshold && queueListState.canScrollBackward -> {
                        val intensity = ((topThreshold - visualTop) / edgeZonePx).coerceIn(0.25f, 1f)
                        -maxSpeedPxPerSec * dt * intensity
                    }
                    dragDirection > 0 && visualBottom > bottomThreshold && queueListState.canScrollForward -> {
                        val intensity = ((visualBottom - bottomThreshold) / edgeZonePx).coerceIn(0.25f, 1f)
                        maxSpeedPxPerSec * dt * intensity
                    }
                    else -> 0f
                }

                if (scrollDelta != 0f) {
                    val consumed = queueListState.scrollBy(scrollDelta)
                    if (consumed != 0f) {
                        draggingOffsetY += consumed
                        clampDragOffset(activeKey)
                    }
                }
                trySwapDraggedItem(activeKey)
            }
        }
    }

    LaunchedEffect(queueListState, baseQueue.size, queue.size) {
        if (baseQueue.size >= queue.size) return@LaunchedEffect
        snapshotFlow {
            val info = queueListState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .collect { (lastVisible, total) ->
                if (total > 0 && lastVisible >= total - 4 && visibleLimit < queue.size) {
                    visibleLimit = (visibleLimit + 50).coerceAtMost(queue.size)
                }
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val handleColor = lerp(
                    Color.White.copy(alpha = 0.88f),
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                    LocalThemeLightFraction.current
                )
                Surface(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .testTag("queue_sheet_drag_handle"),
                    shape = RoundedCornerShape(999.dp),
                    color = handleColor
                ) {}
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Up Next",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_queue_sheet_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close queue")
                }
            }

            if (queue.isEmpty()) {
                Text(
                    text = "Queue is currently empty.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                LazyColumn(
                    state = queueListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(workingQueue, key = { it.key }) { entry ->
                        val queued = entry.track
                        val isActive = queued.id == activeTrackId
                        val isDragging = draggingKey == entry.key
                        SwipeToDismissMusicCard(
                            itemKey = entry.key,
                            enabled = draggingKey == null,
                            cornerRadius = 14.dp,
                            dismissLabel = "Remove",
                            onDismiss = {
                                val currentIdx = latestWorkingQueue
                                    .indexOfFirst { it.key == entry.key }
                                    .takeIf { it >= 0 } ?: entry.originalIndex
                                onRemoveTrack(currentIdx)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(if (isDragging) 1f else 0f)
                                .graphicsLayer {
                                    if (isDragging) {
                                        translationY = draggingOffsetY
                                    }
                                }
                                .animateItem(
                                    placementSpec = if (isDragging) null else spring(
                                        dampingRatio = 1f,
                                        stiffness = 1800f
                                    )
                                )
                                .testTag("queue_item_swipe_${queued.id}")
                        ) {
                            val sheetSurface = MaterialTheme.colorScheme.surface
                            val cardColor = if (isActive) {
                                glowPrimary.copy(alpha = 0.16f).compositeOver(sheetSurface)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f).compositeOver(sheetSurface)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cardColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectTrack(queued) }
                                    .minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TrackArtworkThumb(
                                        artworkUrl = queued.displayArtworkUri,
                                        title = queued.title,
                                        modifier = Modifier.size(44.dp),
                                        cornerRadius = 10.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = queued.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isActive) glowPrimary else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = queued.artist,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = "Now playing",
                                            tint = glowPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("queue_drag_handle_${queued.id}")
                                            .pointerInput(entry.key) {
                                                awaitEachGesture {
                                                    val down = awaitFirstDown(requireUnconsumed = false)
                                                    down.consume()
                                                    val startIdx = latestWorkingQueue.indexOfFirst { it.key == entry.key }
                                                    if (startIdx < 0) return@awaitEachGesture

                                                    draggingKey = entry.key
                                                    dragStartIndex = startIdx
                                                    draggingOffsetY = 0f
                                                    dragDirection = 0
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                                                    fun finishDrag() {
                                                        val finalIdx = latestWorkingQueue.indexOfFirst { it.key == entry.key }
                                                        val from = dragStartIndex
                                                        draggingKey = null
                                                        draggingOffsetY = 0f
                                                        dragStartIndex = -1
                                                        dragDirection = 0
                                                        if (from >= 0 && finalIdx >= 0 && from != finalIdx) {
                                                            latestOnMoveTrack(from, finalIdx)
                                                        }
                                                    }

                                                    try {
                                                        drag(down.id) { change ->
                                                            val deltaY = change.positionChange().y
                                                            change.consume()
                                                            if (draggingKey != entry.key || deltaY == 0f) return@drag
                                                            if (deltaY < -0.5f) {
                                                                dragDirection = -1
                                                            } else if (deltaY > 0.5f) {
                                                                dragDirection = 1
                                                            }
                                                            draggingOffsetY += deltaY
                                                            clampDragOffset(entry.key)
                                                            trySwapDraggedItem(entry.key)
                                                        }
                                                    } finally {
                                                        if (draggingKey == entry.key) {
                                                            finishDrag()
                                                        }
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DragHandle,
                                            contentDescription = "Reorder ${queued.title} in queue",
                                            tint = if (isDragging) glowPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (baseQueue.size < queue.size) {
                        item(key = "up_next_loading_more") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp)
                                    .testTag("queue_loading_more_row"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Loading more songs (${baseQueue.size}/${queue.size})...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickSleepTimerSheet(
    remainingMs: Long?,
    glowPrimary: Color,
    onStartTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presets = listOf(15, 30, 45, 60)
    val isActive = remainingMs != null && remainingMs > 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = if (isActive) MintElectric else glowPrimary
                    )
                    Column {
                        Text(
                            text = "Sleep Timer",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isActive) {
                                "Time remaining: ${formatMillis(remainingMs!!)}"
                            } else {
                                "Pause playback automatically after"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isActive) MintElectric else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close sleep timer")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                presets.forEach { mins ->
                    OutlinedButton(
                        onClick = { onStartTimer(mins) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("now_playing_sleep_${mins}m")
                    ) {
                        Text("${mins}m", maxLines = 1)
                    }
                }
            }

            if (isActive) {
                Button(
                    onClick = onCancelTimer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("now_playing_cancel_sleep_timer")
                ) {
                    Text("Turn Off Sleep Timer")
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickEqualizerSheet(
    playbackState: PlaybackUiState,
    onToggleEqEnabled: (Boolean) -> Unit,
    onSelectPreset: (SoundscapePreset) -> Unit,
    onUpdateBand: (Int, Int) -> Unit,
    onUpdateBassBoost: (Int) -> Unit,
    onUpdateReverbPreset: (Int) -> Unit,
    onResetEqualizer: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Equalizer & Sound",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close equalizer")
                }
            }

            EqualizerControlPanel(
                eqEnabled = playbackState.eqEnabled,
                activePreset = playbackState.activeSoundscape,
                bandLevels = playbackState.bandLevels,
                bassBoost = playbackState.bassBoost,
                reverbPreset = playbackState.reverbPreset,
                onToggleEqEnabled = onToggleEqEnabled,
                onSelectPreset = onSelectPreset,
                onUpdateBand = onUpdateBand,
                onUpdateBassBoost = onUpdateBassBoost,
                onUpdateReverbPreset = onUpdateReverbPreset,
                onResetEqualizer = onResetEqualizer
            )

            Spacer(Modifier.height(14.dp))
        }
    }
}
