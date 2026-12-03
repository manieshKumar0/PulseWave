package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DiscoveryFeedBundle
import com.example.data.model.RecommendedPick
import com.example.data.model.Track
import com.example.data.model.TrackSourceType
import com.example.data.remote.YouTubeMusicClient
import com.example.domain.RecommendationEngine
import com.example.ui.components.MosaicTileSpecs
import com.example.ui.components.MusicMosaicDarkSection
import com.example.ui.components.MusicMosaicSkeletonSection
import com.example.ui.components.ObsidianGlassCard
import com.example.ui.components.PulseScreenHeader
import com.example.ui.components.TrackArtworkThumb
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.LocalThemeLightFraction
import com.example.ui.theme.MintElectric
import com.example.ui.theme.UltravioletPulse
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun ForYouScreen(
    discoveryState: UiState<DiscoveryFeedBundle>,
    activeTrackId: String?,
    isPlaying: Boolean,
    downloadProgress: Map<String, Float>,
    offlineMode: Boolean,
    isLoadingMoreHero: Boolean = false,
    hasMoreHeroPicks: Boolean = true,
    onLoadMoreHeroPicks: () -> Unit = {},
    isLoadingMoreDiscovery: Boolean = false,
    hasMoreDiscovery: Boolean = true,
    onLoadMoreDiscovery: () -> Unit = {},
    isRefreshing: Boolean = false,
    onRefreshWithMood: (String?) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDownloadClick: (Track) -> Unit,
    onShareClick: (Track) -> Unit,
    onRecordDwell: (Track, Long) -> Unit,
    onDismissDiscoveryTrack: (Track) -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val verticalListState = rememberLazyListState()
    val heroRowState = rememberLazyListState()
    var visibleExploreLimit by rememberSaveable { mutableIntStateOf(RecommendationEngine.DISCOVERY_PAGE_SIZE) }

    val loadedExploreCount = (discoveryState as? UiState.Success)?.data?.explorePicks?.size ?: 0
    val loadedHeroCount = (discoveryState as? UiState.Success)?.data?.heroPicks?.size ?: 0

    var wasRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(discoveryState) {
        if (discoveryState is UiState.Loading) {
            visibleExploreLimit = RecommendationEngine.DISCOVERY_PAGE_SIZE
        }
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            wasRefreshing = true
        } else if (wasRefreshing) {
            wasRefreshing = false
            visibleExploreLimit = RecommendationEngine.DISCOVERY_PAGE_SIZE
            if (heroRowState.firstVisibleItemIndex > 0) {
                heroRowState.scrollToItem(0)
            }
            if (verticalListState.firstVisibleItemIndex > 0) {
                verticalListState.scrollToItem(0)
            }
        }
    }

    LaunchedEffect(heroRowState, loadedHeroCount, isLoadingMoreHero, hasMoreHeroPicks) {
        if (loadedHeroCount == 0) return@LaunchedEffect
        snapshotFlow {
            val info = heroRowState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .collect { (lastVisible, total) ->
                if (total > 0 && lastVisible >= total - 3 && !isLoadingMoreHero && hasMoreHeroPicks) {
                    onLoadMoreHeroPicks()
                }
            }
    }

    LaunchedEffect(verticalListState, loadedExploreCount, visibleExploreLimit, isLoadingMoreDiscovery, hasMoreDiscovery) {
        if (loadedExploreCount == 0) return@LaunchedEffect
        snapshotFlow {
            val info = verticalListState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .collect { (lastVisible, total) ->
                if (total > 0 && lastVisible >= total - 4) {
                    if (visibleExploreLimit < loadedExploreCount) {
                        visibleExploreLimit = (visibleExploreLimit + RecommendationEngine.DISCOVERY_PAGE_SIZE)
                            .coerceAtMost(loadedExploreCount + RecommendationEngine.DISCOVERY_PAGE_SIZE)
                    } else if (!isLoadingMoreDiscovery && hasMoreDiscovery) {
                        visibleExploreLimit = loadedExploreCount + RecommendationEngine.DISCOVERY_PAGE_SIZE
                        onLoadMoreDiscovery()
                    }
                }
            }
    }

    val loadingShimmerBrush = if (discoveryState is UiState.Loading) {
        rememberForYouShimmerBrush()
    } else {
        null
    }

    LazyColumn(
        state = verticalListState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val isSpinning = isRefreshing || discoveryState is UiState.Loading
            val refreshSpin = remember { Animatable(0f) }
            LaunchedEffect(isSpinning) {
                if (isSpinning) {
                    while (true) {
                        val target = refreshSpin.value + 360f
                        refreshSpin.animateTo(
                            targetValue = target,
                            animationSpec = tween(durationMillis = 750, easing = LinearEasing)
                        )
                    }
                } else {
                    refreshSpin.snapTo(0f)
                }
            }
            PulseScreenHeader(
                title = "For You",
                titleTestTag = "for_you_header_title",
                trailingAction = {
                    IconButton(
                        onClick = { onRefreshWithMood(null) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("refresh_recommendations_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh recommendations",
                            tint = if (isSpinning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.graphicsLayer { rotationZ = refreshSpin.value }
                        )
                    }
                }
            )
        }

        when (discoveryState) {
            is UiState.Loading -> {
                val shimmerBrush = loadingShimmerBrush!!
                item(key = "for_you_loading_mosaic") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("for_you_loading_skeleton"),
                        contentAlignment = Alignment.Center
                    ) {
                        MusicMosaicSkeletonSection(shimmerBrush = shimmerBrush)
                    }
                }
                item(key = "for_you_loading_hero_title") {
                    Box(
                        modifier = Modifier
                            .width(215.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(shimmerBrush)
                    )
                }
                item(key = "for_you_loading_hero_row") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            count = RecommendationEngine.INITIAL_HERO_PAGE_SIZE,
                            key = { "hero_skel_$it" }
                        ) {
                            HeroRecommendationSkeletonCard(shimmerBrush = shimmerBrush)
                        }
                    }
                }
                item(key = "for_you_loading_discovery_title") {
                    Box(
                        modifier = Modifier
                            .width(195.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(shimmerBrush)
                    )
                }
                items(
                    count = RecommendationEngine.DISCOVERY_PAGE_SIZE,
                    key = { "discovery_skel_$it" }
                ) { idx ->
                    DiscoveryTrackSkeletonRow(index = idx, shimmerBrush = shimmerBrush)
                }
            }
            is UiState.Error -> {
                item {
                    val isOfflineErr = discoveryState.message.contains("offline", ignoreCase = true) ||
                        discoveryState.message.contains("Network error", ignoreCase = true) ||
                        discoveryState.message.contains("timed out", ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isOfflineErr) Icons.Rounded.WifiOff else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isOfflineErr) "You're offline" else "Couldn't refresh feed",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = discoveryState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Button(
                                onClick = { onRefreshWithMood(null) },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Retry")
                            }
                        }
                    }
                }
            }
            is UiState.Success -> {
                val bundle = discoveryState.data
                val allQueue = (bundle.heroPicks + bundle.explorePicks)
                    .map { it.track }
                    .distinctBy { it.id }

                val ytMosaicPool = (bundle.youtubeLikedRecs + allQueue)
                    .filter { it.sourceType == TrackSourceType.YOUTUBE }
                    .distinctBy { it.id }
                val mosaicTracks = ytMosaicPool
                    .ifEmpty { allQueue }
                    .take(MosaicTileSpecs.size)

                if (bundle.heroPicks.isEmpty() && mosaicTracks.isEmpty()) {
                    item {
                        ObsidianGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_empty_library),
                                    contentDescription = "Empty discovery",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Text("No tracks ready in this mode", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Download tracks for offline playback or import device/cloud audio in Library.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    val mosaicQueue = (mosaicTracks + allQueue).distinctBy { it.id }
                    item(key = "music_mosaic_dark") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            MusicMosaicDarkSection(
                                tracks = mosaicTracks,
                                activeTrackId = activeTrackId,
                                isPlaying = isPlaying,
                                onPlayTrack = { track -> onPlayTrack(track, mosaicQueue) }
                            )
                        }
                    }

                    if (bundle.heroPicks.isNotEmpty()) {
                        item {
                            Text(
                                text = "Top Personalized Picks",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    item {
                        LazyRow(
                            state = heroRowState,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(bundle.heroPicks, key = { it.track.id }) { pick ->
                                HeroRecommendationCard(
                                    pick = pick,
                                    isActive = pick.track.id == activeTrackId,
                                    onPlay = { onPlayTrack(pick.track, allQueue) },
                                    onShare = { onShareClick(pick.track) },
                                    onArtistClick = onArtistClick,
                                    onRecordDwell = { dwell -> onRecordDwell(pick.track, dwell) }
                                )
                            }
                            if (isLoadingMoreHero) {
                                item(key = "hero_loading_more") {
                                    HeroLoadingMoreCard()
                                }
                            }
                        }
                    }

                    if (bundle.explorePicks.isNotEmpty()) {
                        val visibleExplore = bundle.explorePicks.take(visibleExploreLimit)
                        item {
                            Text("Deep Discovery Queue", style = MaterialTheme.typography.titleLarge)
                        }
                        items(visibleExplore, key = { "explore_${it.track.id}" }) { pick ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .testTag("discovery_item_${pick.track.id}")
                            ) {
                                TrackRowItem(
                                    track = pick.track,
                                    isActive = pick.track.id == activeTrackId,
                                    downloadProgress = downloadProgress[pick.track.id],
                                    onPlay = { onPlayTrack(pick.track, allQueue) },
                                    onToggleLike = { onToggleLike(pick.track) },
                                    onDownloadClick = { onDownloadClick(pick.track) },
                                    onShareClick = { onShareClick(pick.track) },
                                    onArtistClick = null
                                )
                            }
                        }
                        if (isLoadingMoreDiscovery || visibleExplore.size < bundle.explorePicks.size) {
                            item(key = "discovery_loading_more") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp)
                                        .testTag("discovery_loading_more_row"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Loading more personalized tracks...",
                                        style = MaterialTheme.typography.bodyMedium,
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
}

@Composable
private fun HeroLoadingMoreCard() {
    ObsidianGlassCard(
        modifier = Modifier
            .width(164.dp)
            .height(260.dp)
            .testTag("hero_loading_more_card"),
        cornerRadius = 22.dp,
        accentTint = UltravioletPulse
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 2.4.dp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Loading picks...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HeroRecommendationCard(
    pick: RecommendedPick,
    isActive: Boolean,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onArtistClick: (String) -> Unit,
    onRecordDwell: (Long) -> Unit
) {
    DisposableEffect(pick.track.id) {
        val startMs = System.currentTimeMillis()
        onDispose {
            onRecordDwell(System.currentTimeMillis() - startMs)
        }
    }

    ObsidianGlassCard(
        modifier = Modifier
            .width(248.dp)
            .testTag("hero_pick_${pick.track.id}"),
        cornerRadius = 22.dp,
        accentTint = if (isActive) MintElectric else UltravioletPulse,
        onClick = onPlay
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                TrackArtworkThumb(
                    artworkUrl = pick.track.displayArtworkUri,
                    title = pick.track.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp),
                    cornerRadius = 16.dp
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isActive) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                            contentDescription = "Play ${pick.track.title}",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = pick.track.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = pick.track.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (pick.track.genre.isNotBlank()) {
                        Text(
                            text = " · ${pick.track.genre}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share track", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun rememberForYouShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "for_you_shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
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
private fun HeroRecommendationSkeletonCard(shimmerBrush: Brush) {
    Surface(
        modifier = Modifier.width(248.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.52f)
                        .height(15.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(shimmerBrush)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = 15.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(shimmerBrush)
                )
            }
        }
    }
}

@Composable
private fun DiscoveryTrackSkeletonRow(
    index: Int,
    shimmerBrush: Brush
) {
    val titleFractions = listOf(0.74f, 0.60f, 0.82f, 0.66f, 0.70f)
    val artistFractions = listOf(0.46f, 0.54f, 0.40f, 0.50f, 0.44f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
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
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(shimmerBrush)
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(titleFractions[index % titleFractions.size])
                        .height(16.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(artistFractions[index % artistFractions.size])
                        .height(13.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
            }
            Spacer(Modifier.width(10.dp))
            Row(
                modifier = Modifier.padding(end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(shimmerBrush)
                    )
                }
            }
        }
    }
}
