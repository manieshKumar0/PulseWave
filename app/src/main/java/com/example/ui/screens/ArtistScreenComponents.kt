package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.components.MiniWaveformBars
import com.example.ui.components.ObsidianGlassCard
import com.example.ui.components.TrackArtworkThumb
import com.example.ui.theme.CoralWave
import com.example.ui.theme.LocalThemeLightFraction
import com.example.ui.theme.MintElectric
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.UltravioletPulse
import kotlin.math.roundToInt

enum class ArtistFilterMode(val label: String) {
    ALL("All"),
    LIKED("Favorites"),
    OFFLINE("Offline")
}

enum class ArtistSortMode(val label: String) {
    FEATURED("Featured"),
    TITLE_AZ("A–Z"),
    SHORTEST("Shortest")
}

@Composable
internal fun ArtistFloatingTopBar(
    displayArtist: String,
    artworkUrl: String,
    collapseFraction: Float,
    isLoading: Boolean,
    offlineMode: Boolean,
    isArtistPlaying: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onQuickPlay: () -> Unit,
    canQuickPlay: Boolean,
    modifier: Modifier = Modifier
) {
    val pillAlpha by animateFloatAsState(
        targetValue = collapseFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "artist_sticky_pill_alpha"
    )
    val bgGlass = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f + (0.20f * pillAlpha))
    val borderGlass = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f + (0.18f * pillAlpha))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = CircleShape,
            color = bgGlass,
            border = BorderStroke(1.dp, borderGlass),
            tonalElevation = 4.dp,
            modifier = Modifier.size(48.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("artist_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        AnimatedVisibility(
            visible = collapseFraction > 0.42f,
            enter = fadeIn(tween(190)) + slideInVertically(tween(220)) { -it / 3 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(160)) { -it / 3 },
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(enabled = canQuickPlay, onClick = onQuickPlay)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                        if (artworkUrl.isNotBlank()) {
                            AsyncImage(
                                model = artworkUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Text(
                        text = displayArtist,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isArtistPlaying) {
                        MiniWaveformBars(
                            isPlaying = true,
                            positionMs = 0L,
                            bpm = 120,
                            beatEnergy = 0.65f,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else if (canQuickPlay) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play $displayArtist",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = bgGlass,
            border = BorderStroke(1.dp, borderGlass),
            tonalElevation = 4.dp,
            modifier = Modifier.size(48.dp)
        ) {
            IconButton(
                onClick = onRefresh,
                enabled = !isLoading && !offlineMode,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("artist_refresh_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh artist songs",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
internal fun ArtistHeroStage(
    displayArtist: String,
    artworkUrl: String,
    subtitle: String,
    tracks: List<Track>,
    isLoading: Boolean,
    offlineMode: Boolean,
    isArtistPlaying: Boolean,
    parallaxOffsetPx: Float,
    heroScrollFraction: Float,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    val lightFraction = LocalThemeLightFraction.current

    val vinylRotation = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isArtistPlaying) {
        if (!isArtistPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    vinylRotation.value = (vinylRotation.value + dtSec * 36f) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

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

    val likedCount = remember(tracks) { tracks.count { it.isLiked } }
    val offlineCount = remember(tracks) { tracks.count { it.isDownloaded } }
    val totalMinutes = remember(tracks) {
        (tracks.sumOf { it.durationMs.coerceAtLeast(0L) } / 60_000L).toInt()
    }
    val topGenre = remember(tracks) {
        tracks
            .map { it.genre.trim() }
            .filter { it.isNotBlank() && !it.equals("Stream", ignoreCase = true) }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
            .orEmpty()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(332.dp)
    ) {
        // Parallax atmospheric artwork backdrop bleeding seamlessly into background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.22f),
                            UltravioletPulse.copy(alpha = 0.14f),
                            bgColor
                        )
                    )
                )
        ) {
            if (artworkUrl.isNotBlank()) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = parallaxOffsetPx * 0.42f
                            val scale = 1.04f + (0.06f * (1f - heroScrollFraction))
                            scaleX = scale
                            scaleY = scale
                            alpha = (0.58f - (0.35f * heroScrollFraction)).coerceIn(0.15f, 0.65f)
                        }
                )
            }

            // Acoustic contour wave rings & editorial gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val ringCenter = Offset(size.width * 0.78f, size.height * 0.38f)
                        val pulseShift = if (isArtistPlaying) auraPulse * 10.dp.toPx() else auraPulse * 4.dp.toPx()
                        listOf(64.dp, 106.dp, 152.dp).forEachIndexed { idx, radiusDp ->
                            drawCircle(
                                color = primaryColor.copy(
                                    alpha = ((0.18f - idx * 0.045f) * (1f - heroScrollFraction * 0.6f)).coerceAtLeast(0.02f)
                                ),
                                radius = radiusDp.toPx() + pulseShift * (idx + 1) * 0.45f,
                                center = ringCenter,
                                style = Stroke(width = 1.1.dp.toPx())
                            )
                        }
                    }
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to bgColor.copy(alpha = 0.28f + 0.14f * lightFraction),
                                0.36f to bgColor.copy(alpha = 0.42f),
                                0.74f to bgColor.copy(alpha = 0.88f),
                                1.00f to bgColor
                            )
                        )
                    )
            )
        }

        // Grid-breaking editorial identity anchored bottom-left
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 12.dp)
                .graphicsLayer {
                    alpha = (1f - heroScrollFraction * 0.85f).coerceIn(0.15f, 1f)
                    translationY = -parallaxOffsetPx * 0.12f
                },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Sculpted square-rounded portrait + peeking spinning vinyl record
                Box(
                    modifier = Modifier.width(136.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Grooved vinyl disc peeking from behind the portrait sleeve
                    Canvas(
                        modifier = Modifier
                            .offset(x = 38.dp)
                            .size(92.dp)
                            .graphicsLayer { rotationZ = vinylRotation.value }
                    ) {
                        val r = size.minDimension / 2f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF14171C),
                                    Color(0xFF282E38),
                                    Color(0xFF12151A),
                                    Color(0xFF2B323D),
                                    Color(0xFF14171C)
                                ),
                                center = c
                            ),
                            radius = r,
                            center = c
                        )
                        listOf(0.84f, 0.70f, 0.56f).forEach { factor ->
                            drawCircle(
                                color = Color.White.copy(alpha = 0.10f),
                                radius = r * factor,
                                center = c,
                                style = Stroke(width = 0.9.dp.toPx())
                            )
                        }
                        drawCircle(
                            color = primaryColor,
                            radius = r * 0.30f,
                            center = c
                        )
                        drawCircle(
                            color = bgColor,
                            radius = r * 0.08f,
                            center = c
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = 1.6.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.85f),
                                    MintElectric.copy(alpha = 0.55f),
                                    UltravioletPulse.copy(alpha = 0.55f)
                                )
                            )
                        ),
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f),
                                modifier = Modifier.size(40.dp)
                            )
                            if (artworkUrl.isNotBlank()) {
                                AsyncImage(
                                    model = artworkUrl,
                                    contentDescription = "$displayArtist portrait",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val eyebrowText = when {
                        subtitle.isNotBlank() -> subtitle.uppercase()
                        isArtistPlaying -> "NOW SPINNING"
                        else -> "ARTIST CATALOG"
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = primaryColor.copy(alpha = 0.16f),
                        border = BorderStroke(0.75.dp, primaryColor.copy(alpha = 0.34f))
                    ) {
                        Text(
                            text = eyebrowText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = primaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = displayArtist,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Normal,
                            fontSize = 31.sp,
                            lineHeight = 35.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("artist_header_name")
                    )
                }
            }

            // Sonic Signature Metadata Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val trackCountLabel = when (val c = tracks.size) {
                    0 -> if (isLoading) "Syncing catalog..." else "0 tracks"
                    1 -> "1 track"
                    else -> "$c tracks"
                }
                ArtistMetaChip(text = trackCountLabel, accent = primaryColor)
                if (totalMinutes > 0) {
                    val runtimeText = if (totalMinutes >= 60) {
                        "${totalMinutes / 60}h ${totalMinutes % 60}m"
                    } else {
                        "${totalMinutes}m runtime"
                    }
                    ArtistMetaChip(text = runtimeText)
                }
                if (topGenre.isNotBlank()) {
                    ArtistMetaChip(text = topGenre)
                }
                if (likedCount > 0) {
                    ArtistMetaChip(text = "$likedCount liked", accent = CoralWave)
                }
                if (offlineCount > 0) {
                    ArtistMetaChip(text = "$offlineCount offline", accent = MintElectric)
                }
                if (offlineMode) {
                    ArtistMetaChip(text = "Offline mode")
                }
            }
        }
    }
}

@Composable
private fun ArtistMetaChip(
    text: String,
    accent: Color? = null
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = (accent ?: MaterialTheme.colorScheme.surface).copy(
            alpha = if (accent != null) 0.14f else 0.78f
        ),
        border = BorderStroke(
            width = 0.8.dp,
            color = (accent ?: MaterialTheme.colorScheme.outline).copy(alpha = 0.34f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = accent ?: MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

@Composable
internal fun ArtistControlDock(
    tracksEmpty: Boolean,
    isArtistPlaying: Boolean,
    activeFilter: ArtistFilterMode,
    activeSort: ArtistSortMode,
    hasLiked: Boolean,
    hasOffline: Boolean,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onSelectFilter: (ArtistFilterMode) -> Unit,
    onCycleSort: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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

        if (!tracksEmpty) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterChoices = buildList {
                    add(ArtistFilterMode.ALL)
                    if (hasLiked) add(ArtistFilterMode.LIKED)
                    if (hasOffline) add(ArtistFilterMode.OFFLINE)
                }
                if (filterChoices.size > 1) {
                    filterChoices.forEach { mode ->
                        val selected = activeFilter == mode
                        val chipBg by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(200),
                            label = "artist_filter_bg"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            },
                            animationSpec = tween(200),
                            label = "artist_filter_border"
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = chipBg,
                            border = BorderStroke(1.dp, chipBorder),
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectFilter(mode) }
                                .testTag("artist_filter_${mode.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onCycleSort)
                        .testTag("artist_sort_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sort tracks",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        AnimatedContent(
                            targetState = activeSort.label,
                            transitionSpec = { fadeIn(tween(150)).togetherWith(fadeOut(tween(120))) },
                            label = "artist_sort_label"
                        ) { label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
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
internal fun ArtistSpotlightCard(
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    downloadProgress: Float?,
    onPlay: () -> Unit,
    onToggleLike: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    ObsidianGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("artist_spotlight_card"),
        cornerRadius = 24.dp,
        accentTint = if (isActive) primaryColor else UltravioletPulse,
        onClick = onPlay
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = if (isActive) 0.22f else 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.3f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = primaryColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.75.dp, primaryColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = if (isActive && isPlaying) "SPINNING SPOTLIGHT" else "FEATURED PICK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = formatTrackDuration(track.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(68.dp)) {
                    TrackArtworkThumb(
                        artworkUrl = track.displayArtworkUri,
                        title = track.title,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 18.dp
                    )
                    if (isActive && isPlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.Black.copy(alpha = 0.44f)),
                            contentAlignment = Alignment.Center
                        ) {
                            MiniWaveformBars(
                                isPlaying = true,
                                positionMs = 0L,
                                bpm = track.bpm,
                                beatEnergy = 0.75f,
                                color = Color.White
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = if (isActive) primaryColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = primaryColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onPlay)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${track.title}",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isActive && isPlaying) "Playing" else "Play Now",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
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
                        CircularProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.2.dp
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
                    else -> "Try switching filters or refreshing to search again."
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
