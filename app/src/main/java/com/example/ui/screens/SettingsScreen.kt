package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflineCacheSummary
import com.example.data.local.UserAppSettings
import com.example.data.model.SoundscapePreset
import com.example.data.model.Track
import com.example.data.model.TrackSourceType
import com.example.data.model.UserProfile
import com.example.ui.components.EqualizerControlPanel
import com.example.ui.components.GoogleGLogo
import com.example.ui.components.ObsidianGlassCard
import com.example.ui.components.PulseScreenHeader
import com.example.ui.components.VisualizerStyle
import com.example.ui.theme.LocalThemeLightFraction
import com.example.ui.theme.MintElectric
import com.example.ui.theme.THEME_TRANSITION_DURATION_MS
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemeTransitionEasing
import com.example.ui.theme.UltravioletPulse
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SettingsScreen(
    currentUserProfile: UserProfile,
    settings: UserAppSettings,
    tracks: List<Track>,
    syncedCount: Int,
    eqEnabled: Boolean,
    activeEqPreset: SoundscapePreset,
    eqBandLevels: List<Int>,
    eqBassBoost: Int,
    eqReverbPreset: Int,
    offlineCacheSummary: OfflineCacheSummary = OfflineCacheSummary(),
    isSyncingLocalLyrics: Boolean = false,
    isSignedIn: Boolean = true,
    isSigningIn: Boolean = false,
    onSignInWithGoogle: () -> Unit = {},
    onRequireSignIn: (String) -> Unit = { _ -> onSignInWithGoogle() },
    onToggleOfflineMode: (Boolean) -> Unit,
    onToggleHighResStreaming: (Boolean) -> Unit,
    onToggleEqEnabled: (Boolean) -> Unit,
    onSelectEqPreset: (SoundscapePreset) -> Unit,
    onUpdateEqBand: (Int, Int) -> Unit,
    onUpdateEqBassBoost: (Int) -> Unit,
    onUpdateEqReverb: (Int) -> Unit,
    onResetEqualizer: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectThemeModeWithOrigin: ((ThemeMode, Offset) -> Unit)? = null,
    onToggleDynamicGlow: (Boolean) -> Unit,
    onOpenVisualizerSettings: () -> Unit = {},
    onImportSafAudio: (List<Uri>, Boolean) -> Unit,
    onSyncLocalLyrics: () -> Unit = {},
    onClearMetadataCache: () -> Unit = {},
    onConnectYouTube: () -> Unit = {},
    onDisconnectYouTube: () -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deviceAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportSafAudio(uris, false)
    }

    val cloudAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportSafAudio(uris, true)
    }

    val downloadedCount = remember(tracks) { tracks.count { it.isDownloaded } }
    val deviceCount = remember(tracks) { tracks.count { it.sourceType == TrackSourceType.LOCAL_SAF } }
    val cloudCount = remember(tracks) { tracks.count { it.sourceType == TrackSourceType.CLOUD_SAF } }
    val localTracks = remember(tracks) {
        tracks.filter {
            it.sourceType == TrackSourceType.LOCAL_SAF || it.sourceType == TrackSourceType.CLOUD_SAF || it.isDownloaded
        }
    }
    val localWithLyricsCount = remember(localTracks) {
        localTracks.count {
            it.syncedLrcText.isNotBlank() || it.plainLyrics.isNotBlank()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PulseScreenHeader(
                title = "Settings",
                titleTestTag = "settings_header_title"
            )
        }

        // 1. Account & Sync Summary
        item {
            ObsidianGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                accentTint = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isSignedIn) {
                                    Text(
                                        text = currentUserProfile.displayName.take(1).uppercase().ifBlank { "P" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonOutline,
                                        contentDescription = "Guest listener",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isSignedIn) currentUserProfile.displayName else "Guest Mode",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isSignedIn) {
                                    "@${currentUserProfile.handle} · $syncedCount cloud synced"
                                } else {
                                    "Local vault & streaming · Cloud features locked"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    if (isSignedIn) {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out")
                        }
                    } else {
                        Button(
                            onClick = onSignInWithGoogle,
                            enabled = !isSigningIn,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Signing in...")
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        GoogleGLogo(modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("Sign In", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 2. Playback & Offline Mode
        item {
            ObsidianGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                accentTint = if (settings.offlineMode) MintElectric else UltravioletPulse
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Playback & Offline",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = if (settings.offlineMode) MintElectric else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text("Offline Mode", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (settings.offlineMode) {
                                        "Playing downloaded, device & cloud-cached audio only"
                                    } else {
                                        "Online streaming + offline vault active"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.offlineMode,
                            onCheckedChange = onToggleOfflineMode,
                            modifier = Modifier.testTag("offline_mode_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HighQuality,
                                contentDescription = null,
                                tint = if (settings.highResStreaming) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text("High-Quality Audio Streaming", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Prefer highest available stream bitrate",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.highResStreaming,
                            onCheckedChange = onToggleHighResStreaming,
                            modifier = Modifier.testTag("high_res_streaming_switch")
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = if (settings.isYouTubeConnected) MintElectric else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text("YouTube Playback Session", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (settings.isYouTubeConnected) {
                                        settings.youtubeAccountLabel.ifBlank { "Connected · signed-in YouTube session saved" }
                                    } else {
                                        "Optional sign-in for age-restricted or network-gated playback"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (settings.isYouTubeConnected) {
                            OutlinedButton(
                                onClick = onDisconnectYouTube,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("disconnect_youtube_button")
                            ) {
                                Text("Disconnect", maxLines = 1)
                            }
                        } else {
                            Button(
                                onClick = onConnectYouTube,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("connect_youtube_button")
                            ) {
                                Text("Connect", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 3. 5-Band Equalizer & Audio DSP
        item {
            EqualizerControlPanel(
                eqEnabled = eqEnabled,
                activePreset = activeEqPreset,
                bandLevels = eqBandLevels,
                bassBoost = eqBassBoost,
                reverbPreset = eqReverbPreset,
                onToggleEqEnabled = onToggleEqEnabled,
                onSelectPreset = onSelectEqPreset,
                onUpdateBand = onUpdateEqBand,
                onUpdateBassBoost = onUpdateEqBassBoost,
                onUpdateReverbPreset = onUpdateEqReverb,
                onResetEqualizer = onResetEqualizer
            )
        }

        // 4. Appearance & Theme
        item {
            val isSystemDark = isSystemInDarkTheme()
            val isDarkTheme = when (settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemDark
            }
            ObsidianGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                accentTint = UltravioletPulse
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Appearance & Theme", style = MaterialTheme.typography.titleLarge)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val lightFraction = LocalThemeLightFraction.current
                        val themeIconTint = lerp(
                            MaterialTheme.colorScheme.primary,
                            Color(0xFFE08B1F),
                            lightFraction
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            AnimatedContent(
                                targetState = isDarkTheme,
                                transitionSpec = {
                                    (fadeIn(tween(THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing)) +
                                        scaleIn(
                                            initialScale = 0.84f,
                                            animationSpec = tween(THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing)
                                        ))
                                        .togetherWith(
                                            fadeOut(tween(THEME_TRANSITION_DURATION_MS / 2, easing = ThemeTransitionEasing)) +
                                                scaleOut(
                                                    targetScale = 0.84f,
                                                    animationSpec = tween(THEME_TRANSITION_DURATION_MS / 2, easing = ThemeTransitionEasing)
                                                )
                                        )
                                },
                                label = "settings_theme_icon_anim"
                            ) { dark ->
                                Icon(
                                    imageVector = if (dark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    tint = themeIconTint
                                )
                            }
                            Column {
                                Text("Dark Theme", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (isDarkTheme) "Obsidian Dark mode active" else "Frosted Light mode active",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        CelestialThemeToggle(
                            isDarkTheme = isDarkTheme,
                            onToggle = { enabled, centerInRoot ->
                                val targetMode = if (enabled) ThemeMode.DARK else ThemeMode.LIGHT
                                if (onSelectThemeModeWithOrigin != null) {
                                    onSelectThemeModeWithOrigin(targetMode, centerInRoot)
                                } else {
                                    onSelectThemeMode(targetMode)
                                }
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (settings.dynamicAlbumGlow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                Text("Dynamic Album Glow", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tints UI aura from active cover art",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.dynamicAlbumGlow,
                            onCheckedChange = onToggleDynamicGlow,
                            modifier = Modifier.testTag("dynamic_glow_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    val activeVisualizer = VisualizerStyle.fromIndex(settings.visualizerStyleIndex)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenVisualizerSettings)
                            .minimumInteractiveComponentSize()
                            .testTag("open_visualizer_settings_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Visualizer Studio",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${activeVisualizer.number}/3 · ${activeVisualizer.title} · Preview & controls",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open Visualizer Studio",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4. Audio Sources & Cloud Providers
        item {
            ObsidianGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                accentTint = MintElectric
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Audio Sources & Cloud Sync",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "$downloadedCount downloaded · $deviceCount device · $cloudCount cloud drive",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val cacheMb = offlineCacheSummary.totalBytesUsed / (1024f * 1024f)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Room Cache: ${offlineCacheSummary.cachedTrackCount} songs cached · " +
                                "${offlineCacheSummary.downloadedCount} offline (${"%.1f".format(cacheMb)} MB)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("room_cache_summary_text")
                        )
                    }
                    Text(
                        text = "Synchronized lyrics cached for $localWithLyricsCount of ${localTracks.size} local/offline tracks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { deviceAudioLauncher.launch(arrayOf("audio/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("import_device_audio_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Device Audio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                if (isSignedIn) {
                                    cloudAudioLauncher.launch(arrayOf("audio/*"))
                                } else {
                                    onRequireSignIn("Cloud Drive sync")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sync_cloud_drive_button")
                        ) {
                            Icon(
                                imageVector = if (isSignedIn) Icons.Rounded.CloudSync else Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Cloud Drive", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (!isSignedIn) {
                        Text(
                            text = "Cloud Drive import & cross-device library sync require Google Sign-In.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = onSyncLocalLyrics,
                        enabled = !isSyncingLocalLyrics && !settings.offlineMode && localTracks.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sync_local_lyrics_button")
                    ) {
                        if (isSyncingLocalLyrics) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Fetching Local Metadata & Lyrics...")
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Fetch Lyrics for Device Songs")
                        }
                    }

                    val hasClearableMetadata = offlineCacheSummary.cachedTrackCount >
                        (offlineCacheSummary.downloadedCount + offlineCacheSummary.localImportedCount)
                    OutlinedButton(
                        onClick = onClearMetadataCache,
                        enabled = hasClearableMetadata,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_metadata_cache_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Clear Cached Stream Metadata")
                    }
                }
            }
        }
    }
}

@Composable
private fun CelestialThemeToggle(
    isDarkTheme: Boolean,
    onToggle: (Boolean, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var centerInRoot by remember { mutableStateOf(Offset.Zero) }
    var visualDark by remember { mutableStateOf(isDarkTheme) }
    androidx.compose.runtime.LaunchedEffect(isDarkTheme) {
        visualDark = isDarkTheme
    }

    val darkProgress by animateFloatAsState(
        targetValue = if (visualDark) 1f else 0f,
        animationSpec = tween(durationMillis = THEME_TRANSITION_DURATION_MS, easing = ThemeTransitionEasing),
        label = "celestial_dark_progress"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    centerInRoot = coords.positionInRoot() + Offset(
                        coords.size.width / 2f,
                        coords.size.height / 2f
                    )
                }
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val nextDark = !visualDark
                visualDark = nextDark
                onToggle(nextDark, centerInRoot)
            }
            .semantics {
                contentDescription = if (visualDark) "Dark theme enabled" else "Light theme enabled"
                toggleableState = if (visualDark) ToggleableState.On else ToggleableState.Off
            }
            .testTag("theme_mode_switch"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 34.dp)
                .clip(CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = darkProgress.coerceIn(0f, 1f)
                val trackStart = lerp(Color(0xFFAAD8FF), Color(0xFF171E2E), t)
                val trackEnd = lerp(Color(0xFFFDE4A6), Color(0xFF313C58), t)
                val borderColor = lerp(
                    Color.White.copy(alpha = 0.78f),
                    Color.White.copy(alpha = 0.22f),
                    t
                )
                val corner = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(trackStart, trackEnd)),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                if (t > 0.02f) {
                    drawCircle(
                        color = Color(0xFFDFD0B8).copy(alpha = 0.85f * t),
                        radius = 1.6.dp.toPx(),
                        center = Offset(size.width * 0.22f, size.height * 0.30f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.70f * t),
                        radius = 1.1.dp.toPx(),
                        center = Offset(size.width * 0.38f, size.height * 0.64f)
                    )
                    drawCircle(
                        color = Color(0xFFDFD0B8).copy(alpha = 0.65f * t),
                        radius = 1.3.dp.toPx(),
                        center = Offset(size.width * 0.16f, size.height * 0.72f)
                    )
                }
                val lightProgress = 1f - t
                if (lightProgress > 0.02f) {
                    val cloudColor = Color.White.copy(alpha = 0.76f * lightProgress)
                    drawCircle(
                        color = cloudColor,
                        radius = 4.2.dp.toPx(),
                        center = Offset(size.width * 0.72f, size.height * 0.56f)
                    )
                    drawCircle(
                        color = cloudColor,
                        radius = 3.2.dp.toPx(),
                        center = Offset(size.width * 0.80f, size.height * 0.60f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset {
                        val travelPx = (30.dp).roundToPx()
                        val startPx = 4.dp.roundToPx()
                        IntOffset(x = startPx + (travelPx * darkProgress).roundToInt(), y = 0)
                    }
                    .size(26.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sunAlpha = (1f - darkProgress).coerceIn(0f, 1f)
                    val moonAlpha = darkProgress.coerceIn(0f, 1f)
                    val orbCenter = Offset(size.width / 2f, size.height / 2f)

                    if (sunAlpha > 0.01f) {
                        drawCircle(
                            color = Color(0xFFFFD166).copy(alpha = 0.34f * sunAlpha),
                            radius = size.minDimension * 0.50f,
                            center = orbCenter
                        )
                        rotate(degrees = (1f - darkProgress) * 90f, pivot = orbCenter) {
                            val rayInner = size.minDimension * 0.30f
                            val rayOuter = size.minDimension * 0.44f
                            for (i in 0 until 8) {
                                val angle = (i * PI / 4.0)
                                val sx = orbCenter.x + cos(angle).toFloat() * rayInner
                                val sy = orbCenter.y + sin(angle).toFloat() * rayInner
                                val ex = orbCenter.x + cos(angle).toFloat() * rayOuter
                                val ey = orbCenter.y + sin(angle).toFloat() * rayOuter
                                drawLine(
                                    color = Color(0xFFFFA62B).copy(alpha = sunAlpha),
                                    start = Offset(sx, sy),
                                    end = Offset(ex, ey),
                                    strokeWidth = 1.6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        drawCircle(
                            color = Color(0xFFFFB703).copy(alpha = sunAlpha),
                            radius = size.minDimension * 0.24f,
                            center = orbCenter
                        )
                    }

                    if (moonAlpha > 0.01f) {
                        rotate(degrees = -24f + (darkProgress * 24f), pivot = orbCenter) {
                            drawCircle(
                                color = Color(0xFFDFD0B8).copy(alpha = 0.22f * moonAlpha),
                                radius = size.minDimension * 0.48f,
                                center = orbCenter
                            )
                            val moonRadius = size.minDimension * 0.34f
                            drawCircle(
                                color = Color(0xFFF5ECD9).copy(alpha = moonAlpha),
                                radius = moonRadius,
                                center = orbCenter
                            )
                            drawCircle(
                                color = Color(0xFF28324A).copy(alpha = moonAlpha),
                                radius = moonRadius * 0.80f,
                                center = Offset(
                                    orbCenter.x + moonRadius * 0.46f,
                                    orbCenter.y - moonRadius * 0.32f
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
