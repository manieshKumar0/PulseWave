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
import androidx.compose.runtime.remember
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
    val heroHeightPx = remember(density) { with(density) { 310.dp.toPx() } }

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

    val visibleTracks = state.tracks

    val isArtistPlaying = remember(isPlaying, activeTrackId, state.tracks) {
        isPlaying && activeTrackId != null && state.tracks.any { it.id == activeTrackId }
    }

    val listTracks = visibleTracks

    var visibleListLimit by remember(displayArtist) {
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
                    trackCount = state.tracks.size,
                    isLoading = state.isLoading,
                    isArtistPlaying = isArtistPlaying,
                    parallaxOffsetPx = parallaxOffsetPx,
                    heroScrollFraction = heroScrollFraction
                )
            }

            item(key = "artist_control_dock", contentType = "artist_controls") {
                ArtistControlDock(
                    tracksEmpty = state.tracks.isEmpty(),
                    isArtistPlaying = isArtistPlaying,
                    onPlayAll = {
                        val queue = visibleTracks
                        val first = queue.firstOrNull() ?: return@ArtistControlDock
                        onPlayTrack(first, queue)
                    },
                    onShuffleAll = {
                        val queue = visibleTracks
                        if (queue.isEmpty()) return@ArtistControlDock
                        val shuffled = queue.shuffled()
                        onPlayTrack(shuffled.first(), shuffled)
                    }
                )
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
                            text = "Catalog",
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
                        ArtistEditorialTrackRow(
                            indexNumber = idx + 1,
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
    }
}
