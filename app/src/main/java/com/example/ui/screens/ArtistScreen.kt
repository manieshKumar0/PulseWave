package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.data.remote.YouTubeMusicClient
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.viewmodel.ArtistPageUiState

@Composable
fun ArtistScreen(
    artistName: String,
    state: ArtistPageUiState,
    activeTrackId: String?,
    isPlaying: Boolean = false,
    hasActiveTrack: Boolean,
    downloadProgress: Map<String, Float>,
    offlineMode: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onDownloadClick: (Track) -> Unit,
    onShareClick: (Track) -> Unit,
    onArtistClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayArtist = state.artistName.ifBlank { artistName }
    val heroArtwork = remember(state.artworkUrl, state.tracks) {
        state.artworkUrl.ifBlank {
            state.tracks.firstOrNull { it.displayArtworkUri.isNotBlank() }?.displayArtworkUri.orEmpty()
        }
    }
    val shimmerBrush = rememberArtistShimmerBrush()
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val heroHeightPx = remember(density) { with(density) { 290.dp.toPx() } }

    val parallaxOffsetPx by remember {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex == 0 -> listState.firstVisibleItemScrollOffset.toFloat()
                else -> heroHeightPx
            }.coerceIn(0f, heroHeightPx)
        }
    }
    val heroScrollFraction by remember {
        derivedStateOf { (parallaxOffsetPx / heroHeightPx).coerceIn(0f, 1f) }
    }
    val collapseFraction by remember {
        derivedStateOf { (heroScrollFraction * 1.25f).coerceIn(0f, 1f) }
    }

    var activeFilter by rememberSaveable(artistName) { mutableStateOf(ArtistFilterMode.ALL) }
    var activeSort by rememberSaveable(artistName) { mutableStateOf(ArtistSortMode.FEATURED) }

    val hasLiked = remember(state.tracks) { state.tracks.any { it.isLiked } }
    val hasOffline = remember(state.tracks) { state.tracks.any { it.isDownloaded } }

    // Reset filter back to ALL cleanly if the last liked/offline track was toggled off
    val effectiveFilter = when (activeFilter) {
        ArtistFilterMode.LIKED -> if (hasLiked) ArtistFilterMode.LIKED else ArtistFilterMode.ALL
        ArtistFilterMode.OFFLINE -> if (hasOffline) ArtistFilterMode.OFFLINE else ArtistFilterMode.ALL
        ArtistFilterMode.ALL -> ArtistFilterMode.ALL
    }

    val visibleTracks = remember(state.tracks, effectiveFilter, activeSort) {
        val filtered = when (effectiveFilter) {
            ArtistFilterMode.ALL -> state.tracks
            ArtistFilterMode.LIKED -> state.tracks.filter { it.isLiked }
            ArtistFilterMode.OFFLINE -> state.tracks.filter { it.isDownloaded }
        }
        when (activeSort) {
            ArtistSortMode.FEATURED -> filtered
            ArtistSortMode.TITLE_AZ -> filtered.sortedBy { it.title.lowercase() }
            ArtistSortMode.SHORTEST -> filtered.sortedBy {
                it.durationMs.takeIf { d -> d > 0L } ?: Long.MAX_VALUE
            }
        }
    }

    val isArtistPlaying = remember(isPlaying, activeTrackId, state.tracks) {
        isPlaying && activeTrackId != null && state.tracks.any { it.id == activeTrackId }
    }

    val showSpotlight = effectiveFilter == ArtistFilterMode.ALL &&
        activeSort == ArtistSortMode.FEATURED &&
        visibleTracks.isNotEmpty()
    val spotlightTrack = if (showSpotlight) visibleTracks.first() else null
    val listTracks = if (showSpotlight) visibleTracks.drop(1) else visibleTracks

    var visibleListLimit by remember(displayArtist, effectiveFilter, activeSort) {
        mutableIntStateOf(15)
    }
    LaunchedEffect(listState, listTracks.size, visibleListLimit) {
        if (listTracks.size <= visibleListLimit) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .collect { (lastVisible, total) ->
                if (total > 0 && lastVisible >= total - 4 && visibleListLimit < listTracks.size) {
                    visibleListLimit = (visibleListLimit + 15).coerceAtMost(listTracks.size)
                }
            }
    }

    val bottomClearance = if (hasActiveTrack) 110.dp else 28.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomClearance),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "artist_hero_stage", contentType = "artist_hero") {
                ArtistHeroStage(
                    displayArtist = displayArtist,
                    artworkUrl = heroArtwork,
                    subtitle = state.subtitle,
                    tracks = state.tracks,
                    isLoading = state.isLoading,
                    offlineMode = offlineMode,
                    isArtistPlaying = isArtistPlaying,
                    parallaxOffsetPx = parallaxOffsetPx,
                    heroScrollFraction = heroScrollFraction
                )
            }

            item(key = "artist_control_dock", contentType = "artist_controls") {
                ArtistControlDock(
                    tracksEmpty = state.tracks.isEmpty(),
                    isArtistPlaying = isArtistPlaying,
                    activeFilter = effectiveFilter,
                    activeSort = activeSort,
                    hasLiked = hasLiked,
                    hasOffline = hasOffline,
                    onPlayAll = {
                        val queue = visibleTracks.ifEmpty { state.tracks }
                        val first = queue.firstOrNull() ?: return@ArtistControlDock
                        onPlayTrack(first, queue)
                    },
                    onShuffleAll = {
                        val queue = visibleTracks.ifEmpty { state.tracks }
                        if (queue.isEmpty()) return@ArtistControlDock
                        val shuffled = queue.shuffled()
                        onPlayTrack(shuffled.first(), shuffled)
                    },
                    onSelectFilter = { activeFilter = it },
                    onCycleSort = {
                        val values = ArtistSortMode.entries
                        activeSort = values[(activeSort.ordinal + 1) % values.size]
                    }
                )
            }

            if (spotlightTrack != null) {
                item(key = "artist_spotlight_${spotlightTrack.id}", contentType = "artist_spotlight") {
                    ArtistSpotlightCard(
                        track = spotlightTrack,
                        isActive = spotlightTrack.id == activeTrackId,
                        isPlaying = isPlaying,
                        downloadProgress = downloadProgress[spotlightTrack.id],
                        onPlay = { onPlayTrack(spotlightTrack, visibleTracks) },
                        onToggleLike = { onToggleLike(spotlightTrack) },
                        onDownloadClick = { onDownloadClick(spotlightTrack) },
                        onShareClick = { onShareClick(spotlightTrack) }
                    )
                }
            }

            if (listTracks.isNotEmpty() || (state.tracks.isNotEmpty() && state.isLoading)) {
                item(key = "artist_songs_header", contentType = "section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (spotlightTrack != null) {
                                "Catalog"
                            } else {
                                "Songs by $displayArtist"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedVisibility(visible = state.isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Syncing...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            when {
                state.isLoading && state.tracks.isEmpty() -> {
                    items(6, key = { "artist_skel_$it" }, contentType = { "skeleton" }) { idx ->
                        ArtistTrackSkeletonRow(index = idx, shimmerBrush = shimmerBrush)
                    }
                }

                visibleTracks.isEmpty() -> {
                    item(key = "artist_empty_state", contentType = "empty_state") {
                        ArtistEmptyOrErrorCard(
                            displayArtist = displayArtist,
                            offlineMode = offlineMode,
                            errorMessage = state.errorMessage,
                            onRefresh = onRefresh
                        )
                    }
                }

                else -> {
                    val displayedListTracks = listTracks.take(visibleListLimit)
                    itemsIndexed(
                        items = displayedListTracks,
                        key = { _, track -> "artist_track_${track.id}" },
                        contentType = { _, _ -> "track_row" }
                    ) { idx, track ->
                        val displayIndex = if (spotlightTrack != null) idx + 2 else idx + 1
                        ArtistEditorialTrackRow(
                            indexNumber = displayIndex,
                            track = track,
                            isActive = track.id == activeTrackId,
                            isPlaying = isPlaying,
                            downloadProgress = downloadProgress[track.id],
                            onPlay = { onPlayTrack(track, visibleTracks) },
                            onToggleLike = { onToggleLike(track) },
                            onDownloadClick = { onDownloadClick(track) },
                            onShareClick = { onShareClick(track) },
                            onArtistClick = null,
                            modifier = Modifier.animateItem()
                        )
                    }
                    if (displayedListTracks.size < listTracks.size) {
                        item(key = "artist_loading_more") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Loading more songs...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pinned translucent glass top bar with smooth scroll-reactive collapsing artist pill
        ArtistFloatingTopBar(
            displayArtist = displayArtist,
            artworkUrl = heroArtwork,
            collapseFraction = collapseFraction,
            isLoading = state.isLoading,
            offlineMode = offlineMode,
            isArtistPlaying = isArtistPlaying,
            onBack = onBack,
            onRefresh = onRefresh,
            canQuickPlay = state.tracks.isNotEmpty(),
            onQuickPlay = {
                val queue = visibleTracks.ifEmpty { state.tracks }
                val first = queue.firstOrNull() ?: return@ArtistFloatingTopBar
                onPlayTrack(first, queue)
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
