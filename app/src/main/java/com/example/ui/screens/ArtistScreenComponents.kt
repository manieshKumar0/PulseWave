package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Track
import com.example.data.remote.YouTubeMusicClient
import com.example.ui.components.ContinuousDownloadIndicator
import com.example.ui.components.MiniWaveformBars
import com.example.ui.components.ObsidianGlassCard
import com.example.ui.components.TrackArtworkThumb
import com.example.ui.theme.CoralWave
import com.example.ui.theme.LocalThemeLightFraction
import com.example.ui.theme.MintElectric
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.UltravioletPulse

@Composable
internal fun ArtistHeroStage(
    displayArtist: String,
    artworkUrl: String,
    subtitle: String,
    trackCount: Int,
    isLoading: Boolean,
    isArtistPlaying: Boolean,
    parallaxOffsetPx: Float,
    heroScrollFraction: Float,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    val ringPulseTransition = rememberInfiniteTransition(label = "artist_stage_aura")
    val auraPulse by ringPulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "artist_aura_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(332.dp)
    ) {
        // Full-bleed edge-to-edge artist image extending all the way under the status bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .then(
                    if (artworkUrl.isBlank()) {
                        Modifier.background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.28f),
                                    UltravioletPulse.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            if (artworkUrl.isNotBlank()) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = parallaxOffsetPx * 0.36f
                            alpha = (0.98f - (0.36f * heroScrollFraction)).coerceIn(0.32f, 0.98f)
                        }
                )
            }

            // Subtle contour rings + minimal low-opacity black scrim ONLY at the very bottom for artist name contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val ringCenter = Offset(size.width * 0.78f, size.height * 0.36f)
                        val pulseShift = if (isArtistPlaying) auraPulse * 10.dp.toPx() else auraPulse * 4.dp.toPx()
                        listOf(64.dp, 106.dp, 152.dp).forEachIndexed { idx, radiusDp ->
                            drawCircle(
                                color = primaryColor.copy(
                                    alpha = ((0.14f - idx * 0.035f) * (1f - heroScrollFraction * 0.6f)).coerceAtLeast(0.02f)
                                ),
                                radius = radiusDp.toPx() + pulseShift * (idx + 1) * 0.45f,
                                center = ringCenter,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.Transparent,
                                0.62f to Color.Transparent,
                                0.78f to Color.Black.copy(alpha = 0.20f),
                                0.91f to Color.Black.copy(alpha = 0.46f),
                                1.00f to Color.Black.copy(alpha = 0.64f)
                            )
                        )
                    )
            )
        }

        // Editorial identity anchored bottom-left
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 14.dp)
                .graphicsLayer {
                    alpha = (1f - heroScrollFraction * 0.85f).coerceIn(0.15f, 1f)
                    translationY = -parallaxOffsetPx * 0.12f
                },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = displayArtist,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Normal,
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.72f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 10f
                    )
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("artist_header_name")
            )

            val eyebrowText = when {
                subtitle.isNotBlank() -> subtitle.uppercase()
                isArtistPlaying -> "NOW SPINNING"
                else -> "ARTIST CATALOG"
            }
            val totalTracksLabel = when {
                trackCount > 0 -> if (trackCount == 1) "1 TRACK" else "$trackCount TRACKS"
                !isLoading -> "0 TRACKS"
                else -> null
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.44f),
                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = eyebrowText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }

                if (totalTracksLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.44f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.24f))
                    ) {
                        Text(
                            text = totalTracksLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ArtistControlDock(
    tracksEmpty: Boolean,
    isArtistPlaying: Boolean,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MagneticActionPill(
            text = if (isArtistPlaying) "Playing Artist" else "Play All",
            icon = Icons.Rounded.PlayArrow,
            filled = true,
            enabled = !tracksEmpty,
            showWaveform = isArtistPlaying,
            onClick = onPlayAll,
            modifier = Modifier
                .weight(1.25f)
                .testTag("artist_play_all_button")
        )

        MagneticActionPill(
            text = "Shuffle",
            icon = Icons.Rounded.Shuffle,
            filled = false,
            enabled = !tracksEmpty,
            showWaveform = false,
            onClick = onShuffleAll,
            modifier = Modifier
                .weight(1f)
                .testTag("artist_shuffle_button")
        )
    }
}

@Composable
private fun MagneticActionPill(
    text: String,
    icon: ImageVector,
    filled: Boolean,
    enabled: Boolean,
    showWaveform: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 620f),
        label = "artist_pill_scale"
    )
    val bgColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        filled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
    }
    val fgColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        filled -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val border = if (filled) {
        null
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        contentColor = fgColor,
        border = border,
        tonalElevation = if (filled) 6.dp else 2.dp,
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = true),
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showWaveform) {
                MiniWaveformBars(
                    isPlaying = true,
                    positionMs = 0L,
                    bpm = 120,
                    beatEnergy = 0.70f,
                    color = fgColor
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(7.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun ArtistEditorialTrackRow(
    indexNumber: Int,
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    downloadProgress: Float?,
    onPlay: () -> Unit,
    onToggleLike: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit,
    onArtistClick: ((String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    ObsidianGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("track_row_${track.id}"),
        cornerRadius = 18.dp,
        accentTint = if (isActive) primaryColor else MaterialTheme.colorScheme.outline,
        onClick = onPlay
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.width(26.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isActive && isPlaying) {
                    MiniWaveformBars(
                        isPlaying = true,
                        positionMs = 0L,
                        bpm = track.bpm,
                        beatEnergy = 0.7f,
                        color = primaryColor
                    )
                } else {
                    Text(
                        text = indexNumber.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = if (isActive) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            TrackArtworkThumb(
                artworkUrl = track.displayArtworkUri,
                title = track.title,
                modifier = Modifier.size(50.dp),
                cornerRadius = 13.dp
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = if (isActive) primaryColor else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val clickableArtist = YouTubeMusicClient.extractPrimaryArtistName(track.artist)
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (onArtistClick != null && clickableArtist.isNotBlank()) {
                            Modifier
                                .weight(1f, fill = false)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onArtistClick(clickableArtist) }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("track_artist_${track.id}")
                        } else {
                            Modifier.weight(1f, fill = false)
                        }
                    )
                    Text(
                        text = "· ${formatTrackDuration(track.durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1
                    )
                }
            }

            TrackActionCluster(
                track = track,
                downloadProgress = downloadProgress,
                onToggleLike = onToggleLike,
                onDownloadClick = onDownloadClick,
                onShareClick = onShareClick
            )
        }
    }
}

@Composable
private fun TrackActionCluster(
    track: Track,
    downloadProgress: Float?,
    onToggleLike: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val likeScale by animateFloatAsState(
        targetValue = if (track.isLiked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "artist_track_like_scale"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onToggleLike,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("like_track_${track.id}")
        ) {
            Icon(
                imageVector = if (track.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (track.isLiked) "Unlike" else "Like",
                tint = if (track.isLiked) CoralWave else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = likeScale
                        scaleY = likeScale
                    }
            )
        }

        if (track.canDownloadOffline || track.isDownloaded) {
            IconButton(
                onClick = onDownloadClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("download_track_${track.id}")
            ) {
                when {
                    downloadProgress != null -> {
                        ContinuousDownloadIndicator(
                            progress = downloadProgress,
                            size = 20.dp
                        )
                    }
                    track.isDownloaded -> {
                        Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = "Downloaded offline",
                            tint = MintElectric,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Download offline",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onShareClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("share_track_${track.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = "Share track",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
internal fun ArtistEmptyOrErrorCard(
    displayArtist: String,
    offlineMode: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errText = errorMessage.orEmpty()
    val isOfflineErr = offlineMode ||
        errText.contains("offline", ignoreCase = true) ||
        errText.contains("Network error", ignoreCase = true) ||
        errText.contains("timed out", ignoreCase = true)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (errorMessage != null) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
        },
        border = BorderStroke(
            1.dp,
            if (errorMessage != null) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("artist_empty_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = when {
                    isOfflineErr -> Icons.Rounded.WifiOff
                    errorMessage != null -> Icons.Rounded.ErrorOutline
                    else -> Icons.Rounded.MusicNote
                },
                contentDescription = null,
                tint = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = when {
                    offlineMode -> "No offline songs by $displayArtist"
                    errorMessage != null -> "Couldn't load songs by $displayArtist"
                    else -> "No matching tracks found"
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    offlineMode -> "Turn off Offline Mode to fetch $displayArtist's catalog from YouTube Music."
                    errorMessage != null -> errorMessage
                    else -> "Try refreshing to search again."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!offlineMode) {
                Button(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
internal fun rememberArtistShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "artist_shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "artist_shimmer_offset"
    )
    val lightFraction = LocalThemeLightFraction.current
    val baseColor = lerp(
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        lightFraction
    )
    val highlightColor = lerp(
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        lightFraction
    )
    return Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 380f, 260f)
    )
}

@Composable
internal fun ArtistTrackSkeletonRow(index: Int, shimmerBrush: Brush) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("artist_track_skeleton_$index"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(shimmerBrush)
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(15.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
            }
        }
    }
}

private fun formatTrackDuration(durationMs: Long): String {
    val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
    if (totalSec <= 0L) return "--:--"
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "$mins:${secs.toString().padStart(2, '0')}"
}
