package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ListeningSignalEntity
import com.example.data.local.LocalLibraryRepository
import com.example.data.local.OfflineCacheSummary
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserAppSettings
import com.example.data.model.DiscoveryFeedBundle
import com.example.data.model.FeedPostDoc
import com.example.data.model.LyricLine
import com.example.data.model.RecommendedPick
import com.example.data.model.SonicDnaProfile
import com.example.data.model.SoundscapePreset
import com.example.data.model.Track
import com.example.data.model.TrackSourceType
import com.example.data.remote.LocalTrackMetadataResolver
import com.example.data.remote.LrclibClient
import com.example.data.remote.LyricsPayload
import com.example.data.remote.OfflineDownloadManager
import com.example.data.remote.YouTubeMusicClient
import com.example.domain.AlbumColorExtractor
import com.example.domain.RecommendationEngine
import com.example.domain.SafMusicImporter
import com.example.media.PlaybackController
import com.example.media.PlaybackUiState
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ArtistPageUiState(
    val artistName: String = "",
    val artworkUrl: String = "",
    val subtitle: String = "",
    val tracks: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PulseViewModel(
    private val appContext: Context,
    private val libraryRepo: LocalLibraryRepository,
    private val prefsRepo: PreferencesRepository,
    private val lrclibClient: LrclibClient,
    private val downloadManager: OfflineDownloadManager,
    private val safImporter: SafMusicImporter,
    private val recommendationEngine: RecommendationEngine,
    val playbackController: PlaybackController,
    private val metadataResolver: LocalTrackMetadataResolver = LocalTrackMetadataResolver(),
    private val youTubeClient: YouTubeMusicClient = YouTubeMusicClient.shared
) : ViewModel() {

    val settings: StateFlow<UserAppSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, prefsRepo.getInitialSettingsSnapshot())

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state

    val downloadProgress: StateFlow<Map<String, Float>> = downloadManager.downloadProgress

    private val _remoteCatalog = MutableStateFlow<List<Track>>(emptyList())

    val offlineCacheSummary: StateFlow<OfflineCacheSummary> = libraryRepo.cacheSummary
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), OfflineCacheSummary())

    val allLibraryTracks: StateFlow<List<Track>> = combine(
        libraryRepo.allTracks,
        _remoteCatalog,
        settings
    ) { localTracks, remoteTracks, currentSettings ->
        val localMap = localTracks.associateBy { it.id }
        if (currentSettings.offlineMode) {
            localMap.values.filter {
                it.isDownloaded ||
                    it.sourceType == TrackSourceType.LOCAL_SAF ||
                    it.sourceType == TrackSourceType.CLOUD_SAF
            }
        } else {
            val merged = LinkedHashMap<String, Track>()
            remoteTracks.forEach { r ->
                merged[r.id] = mergeSavedFlags(r, localMap[r.id])
            }
            localMap.values.forEach { local ->
                merged.putIfAbsent(local.id, local)
            }
            merged.values.toList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val onlineCatalogTracks: StateFlow<List<Track>> = combine(
        libraryRepo.allTracks,
        _remoteCatalog,
        settings
    ) { localTracks, remoteTracks, currentSettings ->
        val localMap = localTracks.associateBy { it.id }
        if (currentSettings.offlineMode) {
            localTracks.filter {
                it.isDownloaded &&
                    it.sourceType != TrackSourceType.LOCAL_SAF &&
                    it.sourceType != TrackSourceType.CLOUD_SAF
            }
        } else if (remoteTracks.isNotEmpty()) {
            remoteTracks.map { r -> mergeSavedFlags(r, localMap[r.id]) }
        } else {
            localTracks.filter {
                it.sourceType != TrackSourceType.LOCAL_SAF &&
                    it.sourceType != TrackSourceType.CLOUD_SAF
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val sonicDnaProfile: StateFlow<SonicDnaProfile> = combine(
        libraryRepo.recentSignals,
        allLibraryTracks
    ) { signals, tracks ->
        recommendationEngine.computeSonicDna(signals, tracks)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SonicDnaProfile())

    private val _discoveryState = MutableStateFlow<UiState<DiscoveryFeedBundle>>(UiState.Loading)
    val discoveryState: StateFlow<UiState<DiscoveryFeedBundle>> = _discoveryState.asStateFlow()

    private val _isRefreshingDiscovery = MutableStateFlow(false)
    val isRefreshingDiscovery: StateFlow<Boolean> = _isRefreshingDiscovery.asStateFlow()

    private val _isLoadingMoreHero = MutableStateFlow(false)
    val isLoadingMoreHero: StateFlow<Boolean> = _isLoadingMoreHero.asStateFlow()

    private val _hasMoreHeroPicks = MutableStateFlow(true)
    val hasMoreHeroPicks: StateFlow<Boolean> = _hasMoreHeroPicks.asStateFlow()

    private val _isLoadingMoreDiscovery = MutableStateFlow(false)
    val isLoadingMoreDiscovery: StateFlow<Boolean> = _isLoadingMoreDiscovery.asStateFlow()

    private val _hasMoreDiscovery = MutableStateFlow(true)
    val hasMoreDiscovery: StateFlow<Boolean> = _hasMoreDiscovery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Track>>(emptyList())
    val searchResults: StateFlow<List<Track>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private val _parsedLyrics = MutableStateFlow<List<LyricLine>>(emptyList())
    val parsedLyrics: StateFlow<List<LyricLine>> = _parsedLyrics.asStateFlow()

    private val _isLoadingLyrics = MutableStateFlow(false)
    val isLoadingLyrics: StateFlow<Boolean> = _isLoadingLyrics.asStateFlow()

    private val _isSyncingLocalLyrics = MutableStateFlow(false)
    val isSyncingLocalLyrics: StateFlow<Boolean> = _isSyncingLocalLyrics.asStateFlow()

    private val _isScanningDeviceMusic = MutableStateFlow(false)
    val isScanningDeviceMusic: StateFlow<Boolean> = _isScanningDeviceMusic.asStateFlow()

    private val _isRefreshingAllLibrary = MutableStateFlow(false)
    val isRefreshingAllLibrary: StateFlow<Boolean> = _isRefreshingAllLibrary.asStateFlow()

    private val _isLoadingMoreAllLibrary = MutableStateFlow(false)
    val isLoadingMoreAllLibrary: StateFlow<Boolean> = _isLoadingMoreAllLibrary.asStateFlow()

    private val _hasMoreAllLibrary = MutableStateFlow(true)
    val hasMoreAllLibrary: StateFlow<Boolean> = _hasMoreAllLibrary.asStateFlow()

    private val _isRefreshingDownloadedLibrary = MutableStateFlow(false)
    val isRefreshingDownloadedLibrary: StateFlow<Boolean> = _isRefreshingDownloadedLibrary.asStateFlow()

    private val _aiTrackStory = MutableStateFlow<UiState<String>?>(null)
    val aiTrackStory: StateFlow<UiState<String>?> = _aiTrackStory.asStateFlow()

    private val _albumAccent = MutableStateFlow<Color?>(null)
    val albumAccent: StateFlow<Color?> = _albumAccent.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _artistPageState = MutableStateFlow(ArtistPageUiState())
    val artistPageState: StateFlow<ArtistPageUiState> = _artistPageState.asStateFlow()

    private var lastLoadedTrackId: String? = null
    private var lastReportedError: String? = null
    private var isNowPlayingOpen: Boolean = false
    private var lastMoodPrompt: String? = null
    private var latestFriendPosts: List<FeedPostDoc> = emptyList()
    private var heroPage: Int = 0
    private var discoveryPage: Int = 0
    private var heroOverflowPool: List<RecommendedPick> = emptyList()
    private var discoveryOverflowPool: List<RecommendedPick> = emptyList()
    private val dismissedDiscoveryIds = mutableSetOf<String>()
    private val searchSeq = java.util.concurrent.atomic.AtomicLong(0L)
    private var searchJob: Job? = null
    private val artistLoadSeq = java.util.concurrent.atomic.AtomicLong(0L)
    private var artistLoadJob: Job? = null
    private val artistCatalogCache = LinkedHashMap<String, ArtistPageUiState>()
    private var likedRecsJob: Job? = null
    private var heroLoadMoreJob: Job? = null
    private var discoveryLoadMoreJob: Job? = null
    private var refreshJob: Job? = null
    private var allTabRefreshJob: Job? = null
    private var allTabLoadMoreJob: Job? = null
    private var downloadedTabRefreshJob: Job? = null
    private var stage2Job: Job? = null
    private var manualRefreshCount: Int = 0
    private var allTabRefreshCount: Int = 0
    private var allTabPage: Int = 0

    private var hasRestoredEqFromPrefs = false

    init {
        refreshCatalogAndRecommendations()
        viewModelScope.launch {
            libraryRepo.purgeLegacyAudiusCache()
            libraryRepo.verifyOfflineCacheIntegrity()
            if (SafMusicImporter.hasDeviceAudioPermission(appContext)) {
                scanDeviceAudioTracks(silentIfNoPermission = true)
            }
        }
        observeActiveTrackChanges()
        observePlaybackPreferences()
        backfillMissingLocalArtwork()
    }

    private var hasLoggedInitialAuthSync = false

    private fun observePlaybackPreferences() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { current ->
                playbackController.setCrossfadeSeconds(current.crossfadeSeconds)
                playbackController.setSmartFadeOutEnabled(true)
                youTubeClient.preferHighQuality = current.highResStreaming
                val syncSource = if (!hasLoggedInitialAuthSync) "prefs_startup_restore" else "prefs_update"
                youTubeClient.setYouTubeAuthSession(
                    cookie = current.youtubeCookie,
                    visitorData = current.youtubeVisitorData,
                    source = syncSource
                )
                val diag = youTubeClient.getAuthDiagnostics()
                if (!hasLoggedInitialAuthSync) {
                    hasLoggedInitialAuthSync = true
                    Log.i(
                        "PULSE_YT_RESOLVER",
                        "vm_auth_restored isConnected=${current.isYouTubeConnected} authState=${diag.state} cookieCount=${diag.cookieCount} hasSapisid=${diag.hasSapisid} hasSid=${diag.hasSid} hasVisitorData=${diag.hasVisitorData}"
                    )
                }
                if (!hasRestoredEqFromPrefs) {
                    hasRestoredEqFromPrefs = true
                    playbackController.restoreEqualizerState(
                        enabled = current.eqEnabled,
                        soundscapeId = current.activeSoundscapeId,
                        bands = current.eqBandLevels,
                        bass = current.eqBassBoost,
                        reverb = current.eqReverbPreset
                    )
                }
            }
        }
    }

    fun saveYouTubeSession(cookie: String, visitorData: String, accountLabel: String) {
        viewModelScope.launch {
            val components = YouTubeMusicClient.inspectCookieComponents(cookie)
            Log.i(
                "PULSE_YT_RESOLVER",
                "vm_save_youtube_session isValid=${components.isAuthenticated} cookieCount=${components.cookieCount} hasSapisid=${components.hasSapisid} hasSid=${components.hasSid} hasVisitorData=${visitorData.isNotBlank()}"
            )
            if (!components.isAuthenticated) {
                _statusMessage.value = "YouTube sign-in did not provide an authenticated session. Please try again."
                return@launch
            }
            prefsRepo.setYouTubeSession(cookie, visitorData, accountLabel)
            youTubeClient.setYouTubeAuthSession(
                cookie = cookie,
                visitorData = visitorData,
                source = "dialog_save"
            )
            _statusMessage.value = "YouTube account connected for streaming"
            if (playbackController.state.value.playbackError != null) {
                playbackController.retryActiveTrack()
            }
        }
    }

    fun disconnectYouTubeSession() {
        viewModelScope.launch {
            withTimeoutOrNull(1_500L) {
                runCatching {
                    suspendCancellableCoroutine { cont ->
                        val cm = android.webkit.CookieManager.getInstance()
                        cm.removeAllCookies {
                            runCatching { cm.flush() }
                            if (cont.isActive) cont.resume(Unit)
                        }
                    }
                }
            }
            prefsRepo.clearYouTubeSession()
            youTubeClient.setYouTubeAuthSession("", "", source = "disconnect")
            Log.i("PULSE_YT_RESOLVER", "vm_disconnect_youtube_session complete")
            _statusMessage.value = "YouTube playback session disconnected"
        }
    }

    fun setNowPlayingVisible(visible: Boolean) {
        isNowPlayingOpen = visible
        if (visible && _statusMessage.value != null && _statusMessage.value == lastReportedError) {
            _statusMessage.value = null
        }
    }

    private fun observeActiveTrackChanges() {
        viewModelScope.launch {
            playbackState.collect { state ->
                val err = state.playbackError
                if (!err.isNullOrBlank() && err != lastReportedError) {
                    lastReportedError = err
                    if (!isNowPlayingOpen) {
                        _statusMessage.value = err
                    }
                } else if (err.isNullOrBlank()) {
                    if (_statusMessage.value != null && _statusMessage.value == lastReportedError) {
                        _statusMessage.value = null
                    }
                    lastReportedError = null
                }

                val track = state.currentTrack ?: return@collect
                if (track.id != lastLoadedTrackId) {
                    lastLoadedTrackId = track.id
                    loadLyricsForTrack(track)
                    extractAccentForTrack(track)
                }
            }
        }
    }

    fun updateFriendPostsContext(posts: List<FeedPostDoc>) {
        latestFriendPosts = posts
    }

    fun refreshCatalogAndRecommendations(
        moodPrompt: String? = lastMoodPrompt,
        showLoading: Boolean = true
    ) {
        lastMoodPrompt = moodPrompt
        refreshJob?.cancel()
        stage2Job?.cancel()
        heroLoadMoreJob?.cancel()
        discoveryLoadMoreJob?.cancel()
        heroPage = 0
        discoveryPage = 0
        heroOverflowPool = emptyList()
        discoveryOverflowPool = emptyList()
        _isLoadingMoreHero.value = false
        _isLoadingMoreDiscovery.value = false

        refreshJob = viewModelScope.launch {
            val hadSuccessContent = _discoveryState.value is UiState.Success
            if (showLoading && !hadSuccessContent) {
                _discoveryState.value = UiState.Loading
            } else if (showLoading) {
                _isRefreshingDiscovery.value = true
            }

            try {
                val offline = settings.value.offlineMode
                val (signals, roomSnapshot) = coroutineScope {
                    val s = async { libraryRepo.getRecentSignals() }
                    val r = async { libraryRepo.getAllTracksSnapshot() }
                    s.await() to r.await()
                }
                val roomById = roomSnapshot.associateBy { it.id }

                // Instant cache-first Stage-1 hydration so returning users see songs in <30ms
                if (!hadSuccessContent && !offline && roomSnapshot.isNotEmpty()) {
                    val cachedCandidates = (roomSnapshot + allLibraryTracks.value + _remoteCatalog.value)
                        .distinctBy { it.id }
                        .filterNot { it.id in dismissedDiscoveryIds }
                    if (cachedCandidates.isNotEmpty()) {
                        val cachedBundle = recommendationEngine.buildStage1Recommendations(
                            candidates = cachedCandidates,
                            signals = signals,
                            friendFeedPosts = latestFriendPosts,
                            moodPrompt = moodPrompt,
                            offlineMode = false
                        )
                        val cachedYtBento = cachedCandidates
                            .filter { it.sourceType == TrackSourceType.YOUTUBE }
                            .distinctBy { it.id }
                            .take(24)
                        _discoveryState.value = UiState.Success(
                            cachedBundle.copy(youtubeLikedRecs = cachedYtBento)
                        )
                        _isRefreshingDiscovery.value = true
                    }
                }

                val liveDna = recommendationEngine.computeSonicDna(signals, roomSnapshot)
                val likedTracks = collectLikedSeedTracks(roomSnapshot, signals)

                var fetchedLive = emptyList<Track>()
                var fetchedYtLikedRecs = emptyList<Track>()
                if (!offline) {
                    val preferredGenres = liveDna.topGenres
                    val recentArtists = collectRecentArtistSeeds(likedTracks, roomSnapshot)
                    val queryPage = if (hadSuccessContent && showLoading && moodPrompt.isNullOrBlank()) {
                        ++manualRefreshCount
                    } else {
                        0
                    }

                    coroutineScope {
                        val ytDeferred = async {
                            withTimeoutOrNull(7_500L) {
                                try {
                                    youTubeClient.fetchDiscoveryCatalog(
                                        moodPrompt = moodPrompt,
                                        preferredGenres = preferredGenres,
                                        recentArtists = recentArtists,
                                        limit = 20,
                                        page = queryPage
                                    )
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.w("PulseVM", "YouTube discovery error: ${e.message}")
                                    emptyList()
                                }
                            }.orEmpty()
                        }
                        val ytLikedDeferred = async {
                            withTimeoutOrNull(7_500L) {
                                try {
                                    youTubeClient.fetchLikedBasedRecommendations(
                                        likedTracks = likedTracks,
                                        preferredGenres = preferredGenres,
                                        limit = 20,
                                        page = queryPage
                                    )
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.w("PulseVM", "YouTube liked recommendations error: ${e.message}")
                                    emptyList()
                                }
                            }.orEmpty()
                        }
                        fetchedYtLikedRecs = ytLikedDeferred.await()
                            .filter { it.sourceType == TrackSourceType.YOUTUBE }
                            .distinctBy { it.id }
                        fetchedLive = (ytDeferred.await() + fetchedYtLikedRecs)
                            .distinctBy { it.id }
                    }
                    if (fetchedLive.isNotEmpty()) {
                        val mergedLive = fetchedLive.map { mergeSavedFlags(it, roomById[it.id]) }
                        _remoteCatalog.value = mergedLive
                        allTabPage = queryPage
                        _hasMoreAllLibrary.value = true
                        viewModelScope.launch(Dispatchers.IO) {
                            runCatching { libraryRepo.replaceRemoteCatalogCache(mergedLive) }
                        }
                    }
                }

                val isManualRefresh = hadSuccessContent && showLoading
                val pinnedRoomTracks = roomSnapshot.filter {
                    it.isLiked ||
                        it.isDownloaded ||
                        it.playCount > 0 ||
                        it.sourceType == TrackSourceType.LOCAL_SAF ||
                        it.sourceType == TrackSourceType.CLOUD_SAF
                }
                val candidates = when {
                    offline -> libraryRepo.getOfflinePlayableSnapshot()
                    fetchedLive.isNotEmpty() -> {
                        val liveMerged = fetchedLive.map { mergeSavedFlags(it, roomById[it.id]) }
                        val supplemental = if (isManualRefresh) pinnedRoomTracks else roomSnapshot + allLibraryTracks.value
                        (liveMerged + supplemental).distinctBy { it.id }
                    }
                    else -> (roomSnapshot + allLibraryTracks.value + _remoteCatalog.value)
                        .distinctBy { it.id }
                        .ifEmpty { libraryRepo.getOfflinePlayableSnapshot() }
                }.filterNot { it.id in dismissedDiscoveryIds }

                // Immediate Stage-1 ranking (<5ms, zero Gemini blocking!)
                val stage1Bundle = recommendationEngine.buildStage1Recommendations(
                    candidates = candidates,
                    signals = signals,
                    friendFeedPosts = latestFriendPosts,
                    moodPrompt = moodPrompt,
                    offlineMode = offline
                )

                val allScored = recommendationEngine.scoreCandidatesStage1(
                    candidates = candidates,
                    signals = signals,
                    friendFeedPosts = latestFriendPosts,
                    sonicDna = stage1Bundle.sonicDna,
                    moodFilter = moodPrompt
                )
                val shownHeroIds = stage1Bundle.heroPicks.mapTo(HashSet()) { it.track.id }
                val shownExploreIds = stage1Bundle.explorePicks.mapTo(HashSet()) { it.track.id }
                heroOverflowPool = allScored.filter { it.track.id !in shownHeroIds && it.track.id !in dismissedDiscoveryIds }
                discoveryOverflowPool = allScored.filter {
                    it.track.id !in shownHeroIds &&
                        it.track.id !in shownExploreIds &&
                        it.track.id !in dismissedDiscoveryIds
                }

                _hasMoreHeroPicks.value = !offline || heroOverflowPool.isNotEmpty()
                _hasMoreDiscovery.value = !offline || discoveryOverflowPool.isNotEmpty()

                val ytOnlyBento = (fetchedYtLikedRecs.map { mergeSavedFlags(it, roomById[it.id]) } +
                    (stage1Bundle.heroPicks + stage1Bundle.replayPicks + stage1Bundle.explorePicks).map { it.track }
                        .filter { it.sourceType == TrackSourceType.YOUTUBE })
                    .filter { it.sourceType == TrackSourceType.YOUTUBE }
                    .distinctBy { it.id }
                    .take(24)

                _discoveryState.value = UiState.Success(
                    stage1Bundle.copy(youtubeLikedRecs = ytOnlyBento)
                )
                _isRefreshingDiscovery.value = false

                // Non-blocking background Gemini Stage-2 enrichment (updates headlines & reasons cleanly in-place)
                if (!offline && candidates.isNotEmpty()) {
                    stage2Job = viewModelScope.launch {
                        val enriched = runCatching {
                            recommendationEngine.buildRecommendations(
                                candidates = candidates,
                                signals = signals,
                                friendFeedPosts = latestFriendPosts,
                                moodPrompt = moodPrompt,
                                offlineMode = false
                            )
                        }.getOrNull() ?: return@launch

                        if (!enriched.poweredByGemini) return@launch
                        val reasonMap = (enriched.heroPicks + enriched.replayPicks + enriched.explorePicks)
                            .associateBy { it.track.id }

                        _discoveryState.update { state ->
                            if (state is UiState.Success) {
                                fun List<RecommendedPick>.enrichPicks(): List<RecommendedPick> = map { pick ->
                                    val aiPick = reasonMap[pick.track.id]
                                    if (aiPick != null) {
                                        pick.copy(
                                            category = aiPick.category,
                                            reasonTag = aiPick.reasonTag,
                                            explanation = aiPick.explanation
                                        )
                                    } else pick
                                }
                                state.copy(
                                    data = state.data.copy(
                                        djHeadline = enriched.djHeadline,
                                        djSubheadline = enriched.djSubheadline,
                                        poweredByGemini = true,
                                        heroPicks = state.data.heroPicks.enrichPicks(),
                                        replayPicks = state.data.replayPicks.enrichPicks(),
                                        explorePicks = state.data.explorePicks.enrichPicks()
                                    )
                                )
                            } else state
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_discoveryState.value !is UiState.Success) {
                    _discoveryState.value = UiState.Error(
                        YouTubeMusicClient.humanReadableError(
                            error = e,
                            fallback = "Couldn't load your personalized feed right now."
                        )
                    )
                }
            } finally {
                _isRefreshingDiscovery.value = false
            }
        }
    }

    fun loadMoreHeroPicks() {
        val currentState = _discoveryState.value as? UiState.Success ?: return
        if (_isLoadingMoreHero.value || !_hasMoreHeroPicks.value) return
        if (heroLoadMoreJob?.isActive == true) return

        heroLoadMoreJob = viewModelScope.launch {
            _isLoadingMoreHero.value = true
            try {
                val pageBatchSize = RecommendationEngine.INITIAL_HERO_PAGE_SIZE
                val currentHeroIds = currentState.data.heroPicks.mapTo(HashSet()) { it.track.id }
                val collected = mutableListOf<RecommendedPick>()

                val remainingOverflow = mutableListOf<RecommendedPick>()
                for (pick in heroOverflowPool) {
                    if (pick.track.id in currentHeroIds || pick.track.id in dismissedDiscoveryIds) continue
                    if (collected.size < pageBatchSize) {
                        collected.add(pick)
                        currentHeroIds.add(pick.track.id)
                    } else {
                        remainingOverflow.add(pick)
                    }
                }
                heroOverflowPool = remainingOverflow

                val offline = settings.value.offlineMode
                if (collected.size < pageBatchSize && !offline) {
                    heroPage += 1
                    val roomSnapshot = libraryRepo.getAllTracksSnapshot()
                    val signals = libraryRepo.getRecentSignals()
                    val liveDna = recommendationEngine.computeSonicDna(signals, roomSnapshot)
                    val likedTracks = collectLikedSeedTracks(roomSnapshot, signals)
                    val recentArtists = collectRecentArtistSeeds(likedTracks, roomSnapshot)
                    val excluded = currentHeroIds + dismissedDiscoveryIds

                    val fetched = youTubeClient.fetchPaginatedDiscoveryBatch(
                        page = heroPage,
                        moodPrompt = lastMoodPrompt,
                        preferredGenres = liveDna.topGenres,
                        likedTracks = likedTracks,
                        recentArtists = recentArtists,
                        excludedIds = excluded,
                        targetCount = 14
                    )

                    if (fetched.isNotEmpty()) {
                        val roomById = roomSnapshot.associateBy { it.id }
                        val merged = fetched.map { mergeSavedFlags(it, roomById[it.id]) }
                        libraryRepo.cacheRemoteCatalog(merged)
                        _remoteCatalog.update { existing -> (existing + merged).distinctBy { it.id } }

                        val scored = recommendationEngine.scoreCandidatesStage1(
                            candidates = merged,
                            signals = signals,
                            friendFeedPosts = latestFriendPosts,
                            sonicDna = liveDna,
                            moodFilter = lastMoodPrompt
                        )
                        val extraForPool = mutableListOf<RecommendedPick>()
                        for (pick in scored) {
                            if (!currentHeroIds.add(pick.track.id)) continue
                            if (collected.size < pageBatchSize) {
                                collected.add(pick)
                            } else {
                                extraForPool.add(pick)
                            }
                        }
                        if (extraForPool.isNotEmpty()) {
                            heroOverflowPool = heroOverflowPool + extraForPool
                        }
                    }
                }

                if (collected.isNotEmpty()) {
                    _discoveryState.update { state ->
                        if (state is UiState.Success) {
                            val updatedHero = (state.data.heroPicks + collected).distinctBy { it.track.id }
                            state.copy(data = state.data.copy(heroPicks = updatedHero))
                        } else state
                    }
                }

                if (offline && heroOverflowPool.isEmpty()) {
                    _hasMoreHeroPicks.value = false
                } else if (!offline && collected.isEmpty() && heroPage >= 6) {
                    _hasMoreHeroPicks.value = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PulseVM", "loadMoreHeroPicks failed: ${e.message}")
            } finally {
                _isLoadingMoreHero.value = false
            }
        }
    }

    fun loadMoreDiscoveryTracks() {
        val currentState = _discoveryState.value as? UiState.Success ?: return
        if (_isLoadingMoreDiscovery.value || !_hasMoreDiscovery.value) return
        if (discoveryLoadMoreJob?.isActive == true) return

        discoveryLoadMoreJob = viewModelScope.launch {
            _isLoadingMoreDiscovery.value = true
            try {
                val pageBatchSize = RecommendationEngine.DISCOVERY_PAGE_SIZE
                val currentShownIds = (currentState.data.heroPicks + currentState.data.explorePicks)
                    .mapTo(HashSet()) { it.track.id }
                val collected = mutableListOf<RecommendedPick>()

                val remainingOverflow = mutableListOf<RecommendedPick>()
                for (pick in discoveryOverflowPool) {
                    if (pick.track.id in currentShownIds || pick.track.id in dismissedDiscoveryIds) continue
                    if (collected.size < pageBatchSize) {
                        collected.add(pick)
                        currentShownIds.add(pick.track.id)
                    } else {
                        remainingOverflow.add(pick)
                    }
                }
                discoveryOverflowPool = remainingOverflow

                val offline = settings.value.offlineMode
                if (collected.size < pageBatchSize && !offline) {
                    discoveryPage += 1
                    val needed = pageBatchSize - collected.size
                    val roomSnapshot = libraryRepo.getAllTracksSnapshot()
                    val signals = libraryRepo.getRecentSignals()
                    val liveDna = recommendationEngine.computeSonicDna(signals, roomSnapshot)
                    val likedTracks = collectLikedSeedTracks(roomSnapshot, signals)
                    val recentArtists = collectRecentArtistSeeds(likedTracks, roomSnapshot)
                    val excluded = currentShownIds + dismissedDiscoveryIds

                    val fetched = youTubeClient.fetchPaginatedDiscoveryBatch(
                        page = discoveryPage,
                        moodPrompt = lastMoodPrompt,
                        preferredGenres = liveDna.topGenres,
                        likedTracks = likedTracks,
                        recentArtists = recentArtists,
                        excludedIds = excluded,
                        targetCount = needed + 6
                    )

                    if (fetched.isNotEmpty()) {
                        val roomById = roomSnapshot.associateBy { it.id }
                        val merged = fetched.map { mergeSavedFlags(it, roomById[it.id]) }
                        libraryRepo.cacheRemoteCatalog(merged)
                        _remoteCatalog.update { existing -> (existing + merged).distinctBy { it.id } }

                        val scored = recommendationEngine.scoreCandidatesStage1(
                            candidates = merged,
                            signals = signals,
                            friendFeedPosts = latestFriendPosts,
                            sonicDna = liveDna,
                            moodFilter = lastMoodPrompt
                        )
                        val extraForPool = mutableListOf<RecommendedPick>()
                        for (pick in scored) {
                            if (!currentShownIds.add(pick.track.id)) continue
                            if (collected.size < pageBatchSize) {
                                collected.add(pick)
                            } else {
                                extraForPool.add(pick)
                            }
                        }
                        if (extraForPool.isNotEmpty()) {
                            discoveryOverflowPool = discoveryOverflowPool + extraForPool
                        }
                    }
                }

                if (collected.isNotEmpty()) {
                    _discoveryState.update { state ->
                        if (state is UiState.Success) {
                            val updatedExplore = (state.data.explorePicks + collected).distinctBy { it.track.id }
                            state.copy(data = state.data.copy(explorePicks = updatedExplore))
                        } else state
                    }
                }

                if (offline && discoveryOverflowPool.isEmpty()) {
                    _hasMoreDiscovery.value = false
                } else if (!offline && collected.isEmpty() && discoveryPage >= 8) {
                    _hasMoreDiscovery.value = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PulseVM", "loadMoreDiscoveryTracks failed: ${e.message}")
            } finally {
                _isLoadingMoreDiscovery.value = false
            }
        }
    }

    private fun collectRecentArtistSeeds(
        likedTracks: List<Track>,
        roomSnapshot: List<Track>
    ): List<String> {
        return (likedTracks + roomSnapshot
            .filter { it.lastPlayedAt > 0L || it.isLiked }
            .sortedByDescending { maxOf(it.lastPlayedAt, if (it.isLiked) 1L else 0L) })
            .map { it.artist }
            .filter {
                it.isNotBlank() &&
                    !it.equals("YouTube Music", true) &&
                    !it.equals("Local Device", true) &&
                    !it.equals("Cloud Drive", true)
            }
            .distinct()
            .take(5)
    }

    private fun collectLikedSeedTracks(
        roomSnapshot: List<Track>,
        signals: List<ListeningSignalEntity>
    ): List<Track> {
        val likedIdsFromSignals = signals.filter { it.liked }.map { it.trackId }.toSet()
        return (roomSnapshot + allLibraryTracks.value)
            .distinctBy { it.id }
            .filter { it.isLiked || it.id in likedIdsFromSignals }
            .sortedWith(
                compareByDescending<Track> { it.isLiked }
                    .thenByDescending { it.lastPlayedAt }
                    .thenByDescending { it.playCount }
            )
    }

    private fun refreshYouTubeLikedRecommendationsInBackground() {
        if (settings.value.offlineMode) return
        likedRecsJob?.cancel()
        likedRecsJob = viewModelScope.launch {
            delay(120L)
            runCatching {
                val roomSnapshot = libraryRepo.getAllTracksSnapshot()
                val signals = libraryRepo.getRecentSignals()
                val liveDna = recommendationEngine.computeSonicDna(signals, roomSnapshot)
                val likedTracks = collectLikedSeedTracks(roomSnapshot, signals)
                val roomById = roomSnapshot.associateBy { it.id }
                val freshYtRecs = youTubeClient.fetchLikedBasedRecommendations(
                    likedTracks = likedTracks,
                    preferredGenres = liveDna.topGenres,
                    limit = 24
                )
                    .filter { it.sourceType == TrackSourceType.YOUTUBE }
                    .distinctBy { it.id }
                    .map { mergeSavedFlags(it, roomById[it.id]) }

                if (freshYtRecs.isNotEmpty()) {
                    freshYtRecs.take(3).forEach { youTubeClient.registerTrackHint(it) }
                    _discoveryState.update { state ->
                        if (state is UiState.Success) {
                            state.copy(data = state.data.copy(youtubeLikedRecs = freshYtRecs))
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    fun searchTracks(query: String) {
        val trimmed = query.trim()
        val seq = searchSeq.incrementAndGet()
        searchJob?.cancel()
        _searchError.value = null
        if (trimmed.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            try {
                val isOffline = settings.value.offlineMode
                val localMatches = allLibraryTracks.value.filter {
                    it.title.contains(trimmed, true) ||
                        it.artist.contains(trimmed, true) ||
                        it.genre.contains(trimmed, true)
                }
                val roomMatches = libraryRepo.searchCachedTracks(trimmed).let { cached ->
                    if (isOffline) {
                        cached.filter {
                            it.isDownloaded ||
                                it.sourceType == TrackSourceType.LOCAL_SAF ||
                                it.sourceType == TrackSourceType.CLOUD_SAF
                        }
                    } else cached
                }

                if (isOffline) {
                    if (seq == searchSeq.get()) {
                        _searchResults.value = (localMatches + roomMatches).distinctBy { it.id }
                        _searchError.value = null
                    }
                    return@launch
                }

                // Publish local hits immediately while debouncing live YouTube Music query
                if (seq == searchSeq.get()) {
                    _searchResults.value = (localMatches + roomMatches).distinctBy { it.id }
                }
                delay(260L)

                val isDirectLink = YouTubeMusicClient.extractVideoId(trimmed) != null
                val ytOutcome = try {
                    youTubeClient.searchMusicChecked(trimmed, limit = 25)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("PulseVM", "YouTube search error: ${e.message}")
                    com.example.data.remote.YouTubeSearchOutcome(
                        tracks = emptyList(),
                        errorMessage = YouTubeMusicClient.humanReadableSearchError(e)
                    )
                }

                val ytMatches = ytOutcome.tracks
                val combined = if (isDirectLink) {
                    ytMatches + localMatches + roomMatches
                } else {
                    val downloadedFirst = (localMatches + roomMatches).filter {
                        it.isDownloaded ||
                            it.sourceType == TrackSourceType.LOCAL_SAF ||
                            it.sourceType == TrackSourceType.CLOUD_SAF
                    }
                    downloadedFirst + ytMatches + localMatches + roomMatches
                }
                val savedById = allLibraryTracks.value.associateBy { it.id } +
                    libraryRepo.getAllTracksSnapshot().associateBy { it.id }
                val deduped = combined
                    .distinctBy { it.id }
                    .map { mergeSavedFlags(it, savedById[it.id]) }
                if (seq == searchSeq.get()) {
                    _searchResults.value = deduped
                    _searchError.value = ytOutcome.errorMessage
                }
            } finally {
                if (seq == searchSeq.get()) {
                    _isSearching.value = false
                }
            }
        }
    }

    fun openArtistPage(rawArtistName: String, forceRefresh: Boolean = false) {
        val resolvedArtist = YouTubeMusicClient.extractPrimaryArtistName(rawArtistName)
            .ifBlank { rawArtistName.trim() }
        if (resolvedArtist.isBlank()) return

        val cacheKey = resolvedArtist.lowercase()
        val seq = artistLoadSeq.incrementAndGet()
        artistLoadJob?.cancel()

        artistLoadJob = viewModelScope.launch {
            val isOffline = settings.value.offlineMode
            val discoveryTracks = (_discoveryState.value as? UiState.Success)?.data?.let { bundle ->
                (bundle.heroPicks.map { it.track } +
                    bundle.replayPicks.map { it.track } +
                    bundle.explorePicks.map { it.track } +
                    bundle.youtubeLikedRecs)
            }.orEmpty()
            val dbSnapshot = libraryRepo.getAllTracksSnapshot()
            val savedById = (allLibraryTracks.value + dbSnapshot).associateBy { it.id }

            val localMatches = (allLibraryTracks.value + dbSnapshot + discoveryTracks)
                .asSequence()
                .filter { track ->
                    val offlineOk = !isOffline ||
                        track.isDownloaded ||
                        track.sourceType == TrackSourceType.LOCAL_SAF ||
                        track.sourceType == TrackSourceType.CLOUD_SAF
                    offlineOk && YouTubeMusicClient.isTrackByArtist(track.artist, resolvedArtist)
                }
                .distinctBy { it.id }
                .map { mergeSavedFlags(it, savedById[it.id]) }
                .toList()

            val cached = if (!forceRefresh) artistCatalogCache[cacheKey] else null
            if (cached != null && !isOffline && cached.tracks.isNotEmpty()) {
                val mergedCached = (cached.tracks + localMatches)
                    .distinctBy { it.id }
                    .map { mergeSavedFlags(it, savedById[it.id]) }
                if (seq == artistLoadSeq.get()) {
                    _artistPageState.value = cached.copy(
                        tracks = mergedCached,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                return@launch
            }

            if (isOffline) {
                if (seq == artistLoadSeq.get()) {
                    _artistPageState.value = ArtistPageUiState(
                        artistName = resolvedArtist,
                        artworkUrl = localMatches.firstOrNull { it.displayArtworkUri.isNotBlank() }?.displayArtworkUri.orEmpty(),
                        subtitle = "Offline Vault",
                        tracks = localMatches,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                return@launch
            }

            if (seq == artistLoadSeq.get()) {
                _artistPageState.value = ArtistPageUiState(
                    artistName = resolvedArtist,
                    artworkUrl = cached?.artworkUrl?.takeIf { it.isNotBlank() }
                        ?: localMatches.firstOrNull { it.displayArtworkUri.isNotBlank() }?.displayArtworkUri.orEmpty(),
                    subtitle = cached?.subtitle.orEmpty(),
                    tracks = localMatches,
                    isLoading = true,
                    errorMessage = null
                )
            }

            val catalog = try {
                youTubeClient.fetchArtistCatalog(resolvedArtist, limit = 45)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PulseVM", "Artist catalog load failed for $resolvedArtist: ${e.message}")
                com.example.data.remote.ArtistCatalogResult(
                    artistName = resolvedArtist,
                    errorMessage = YouTubeMusicClient.humanReadableSearchError(e)
                )
            }

            val latestSaved = (allLibraryTracks.value + libraryRepo.getAllTracksSnapshot()).associateBy { it.id }
            val offlineFirstLocal = localMatches.filter {
                it.isDownloaded ||
                    it.sourceType == TrackSourceType.LOCAL_SAF ||
                    it.sourceType == TrackSourceType.CLOUD_SAF
            }
            val strictRemote = catalog.tracks.filter {
                YouTubeMusicClient.isTrackByArtist(it.artist, resolvedArtist)
            }
            val mergedTracks = (offlineFirstLocal + strictRemote + localMatches)
                .distinctBy { it.id }
                .map { mergeSavedFlags(it, latestSaved[it.id]) }

            val resolvedArt = catalog.artworkUrl.takeIf { it.isNotBlank() }
                ?: mergedTracks.firstOrNull { it.displayArtworkUri.isNotBlank() }?.displayArtworkUri.orEmpty()

            val nextState = ArtistPageUiState(
                artistName = catalog.artistName.ifBlank { resolvedArtist },
                artworkUrl = resolvedArt,
                subtitle = catalog.subtitle,
                tracks = mergedTracks,
                isLoading = false,
                errorMessage = if (mergedTracks.isEmpty()) catalog.errorMessage else null
            )

            if (mergedTracks.isNotEmpty()) {
                artistCatalogCache[cacheKey] = nextState
            }
            if (seq == artistLoadSeq.get()) {
                _artistPageState.value = nextState
            }
        }
    }

    fun playTrack(track: Track, queue: List<Track> = allLibraryTracks.value) {
        startPlaybackInternal(track, queue)
    }

    private fun startPlaybackInternal(track: Track, queue: List<Track>) {
        val safeQueue = queue.ifEmpty { listOf(track) }
        playbackController.playTrack(track, safeQueue)
        viewModelScope.launch(Dispatchers.IO) {
            val persisted = libraryRepo.recordTrackPlayed(track)
            if (persisted != track) {
                syncTrackStateAcrossUi(persisted)
            }
        }
    }

    fun recordFeedCardDwell(track: Track, dwellMs: Long) {
        if (dwellMs < 2_500L) return
        viewModelScope.launch(Dispatchers.IO) {
            libraryRepo.insertSignal(
                ListeningSignalEntity(
                    trackId = track.id,
                    genre = track.genre,
                    mood = track.mood,
                    bpm = track.bpm,
                    completionRatio = 0.5f,
                    earlySkip = false,
                    replayCount = 0,
                    seekBackCount = 0,
                    dwellMs = dwellMs,
                    liked = track.isLiked,
                    savedOffline = track.isDownloaded,
                    sharedInDm = false,
                    timeBucket = recommendationEngine.currentTimeBucket()
                )
            )
        }
    }

    fun toggleLikeTrack(track: Track) {
        val nextLiked = !track.isLiked
        // Optimistically update every UI surface (Now Playing, Search, For You, Library) immediately
        syncTrackStateAcrossUi(track.copy(isLiked = nextLiked))

        viewModelScope.launch {
            val updated = libraryRepo.setLiked(track, nextLiked)
            syncTrackStateAcrossUi(updated)
            if (nextLiked) {
                libraryRepo.insertSignal(
                    ListeningSignalEntity(
                        trackId = updated.id,
                        genre = updated.genre,
                        mood = updated.mood,
                        bpm = updated.bpm,
                        completionRatio = 1.0f,
                        earlySkip = false,
                        replayCount = 0,
                        seekBackCount = 0,
                        dwellMs = 15_000L,
                        liked = true,
                        savedOffline = updated.isDownloaded,
                        sharedInDm = false,
                        timeBucket = recommendationEngine.currentTimeBucket()
                    )
                )
            }
            refreshYouTubeLikedRecommendationsInBackground()
        }
    }

    fun downloadTrackOffline(track: Track) {
        if (track.isDownloaded || downloadProgress.value.containsKey(track.id)) return
        viewModelScope.launch {
            _statusMessage.value = "Downloading ${track.title}…"
            val res = downloadManager.downloadTrack(track)
            res.onSuccess { saved ->
                syncTrackStateAcrossUi(saved)
                _statusMessage.value = "Saved \"${saved.title}\" to Downloaded"
            }.onFailure { err ->
                _statusMessage.value = YouTubeMusicClient.humanReadablePlaybackError(
                    error = err,
                    isYouTubeTrack = track.youtubeVideoId != null
                )
            }
        }
    }

    fun removeOfflineTrack(track: Track) {
        viewModelScope.launch {
            downloadManager.removeOfflineDownload(track)
            val updated = libraryRepo.getTrackById(track.id) ?: track.copy(
                isDownloaded = false,
                downloadedFilePath = "",
                cachedArtworkPath = ""
            )
            syncTrackStateAcrossUi(updated)
            _statusMessage.value = "Removed offline file for ${track.title}"
        }
    }

    private fun mergeSavedFlags(candidate: Track, saved: Track?): Track {
        if (saved == null) return candidate
        return candidate.copy(
            isDownloaded = saved.isDownloaded || candidate.isDownloaded,
            downloadedFilePath = saved.downloadedFilePath.ifBlank { candidate.downloadedFilePath },
            cachedArtworkPath = saved.cachedArtworkPath.ifBlank { candidate.cachedArtworkPath },
            isLiked = saved.isLiked || candidate.isLiked,
            syncedLrcText = saved.syncedLrcText.ifBlank { candidate.syncedLrcText },
            plainLyrics = saved.plainLyrics.ifBlank { candidate.plainLyrics },
            playCount = maxOf(saved.playCount, candidate.playCount),
            lastPlayedAt = maxOf(saved.lastPlayedAt, candidate.lastPlayedAt)
        )
    }

    private fun syncTrackStateAcrossUi(updated: Track) {
        _remoteCatalog.update { list ->
            list.map { if (it.id == updated.id) updated else it }
        }
        _searchResults.update { list ->
            list.map { if (it.id == updated.id) updated else it }
        }
        _artistPageState.update { state ->
            if (state.tracks.any { it.id == updated.id }) {
                state.copy(
                    tracks = state.tracks.map { if (it.id == updated.id) updated else it }
                )
            } else {
                state
            }
        }
        _discoveryState.update { state ->
            if (state is UiState.Success) {
                val bundle = state.data
                state.copy(
                    data = bundle.copy(
                        heroPicks = bundle.heroPicks.map { pick ->
                            if (pick.track.id == updated.id) pick.copy(track = updated) else pick
                        },
                        replayPicks = bundle.replayPicks.map { pick ->
                            if (pick.track.id == updated.id) pick.copy(track = updated) else pick
                        },
                        explorePicks = bundle.explorePicks.map { pick ->
                            if (pick.track.id == updated.id) pick.copy(track = updated) else pick
                        },
                        youtubeLikedRecs = bundle.youtubeLikedRecs.map { rec ->
                            if (rec.id == updated.id) updated else rec
                        }
                    )
                )
            } else {
                state
            }
        }
        playbackController.updateTrackMetadata(updated)
    }

    fun dismissDiscoveryTrack(track: Track) {
        dismissedDiscoveryIds.add(track.id)
        heroOverflowPool = heroOverflowPool.filterNot { it.track.id == track.id }
        discoveryOverflowPool = discoveryOverflowPool.filterNot { it.track.id == track.id }
        _discoveryState.update { state ->
            if (state is UiState.Success) {
                val bundle = state.data
                state.copy(
                    data = bundle.copy(
                        explorePicks = bundle.explorePicks.filterNot { it.track.id == track.id },
                        youtubeLikedRecs = bundle.youtubeLikedRecs.filterNot { it.id == track.id }
                    )
                )
            } else {
                state
            }
        }
        _statusMessage.value = "Removed ${track.title} from Deep Discovery Queue"
    }

    fun importSafAudio(uris: List<Uri>, isCloudProvider: Boolean) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = safImporter.importAudioUris(uris, isCloudProvider)
            if (imported.isNotEmpty()) {
                val enriched = if (!settings.value.offlineMode) {
                    imported.map { enrichLocalTrackMetadataAndLyrics(it) }
                } else imported
                libraryRepo.upsertAll(enriched)
                val withLyricsCount = enriched.count { it.syncedLrcText.isNotBlank() || it.plainLyrics.isNotBlank() }
                _statusMessage.value = if (withLyricsCount > 0) {
                    "Imported ${enriched.size} track(s) · synced lyrics fetched for $withLyricsCount"
                } else {
                    "Imported ${enriched.size} ${if (isCloudProvider) "cloud" else "device"} track(s)"
                }
                refreshCatalogAndRecommendations()
            } else {
                _statusMessage.value = "No readable audio files found in selection"
            }
        }
    }

    fun scanDeviceAudioTracks(silentIfNoPermission: Boolean = false) {
        if (_isScanningDeviceMusic.value) return
        if (!SafMusicImporter.hasDeviceAudioPermission(appContext)) {
            if (!silentIfNoPermission) {
                _statusMessage.value = "Allow audio permission to auto-load songs from your device"
            }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _isScanningDeviceMusic.value = true
            try {
                val scanned = safImporter.scanDeviceAudio(
                    minDurationMs = SafMusicImporter.DEFAULT_MIN_DURATION_MS
                )
                libraryRepo.syncScannedDeviceTracks(scanned)
                if (!silentIfNoPermission) {
                    _statusMessage.value = if (scanned.isNotEmpty()) {
                        "Loaded ${scanned.size} Songs"
                    } else {
                        "No songs found on device"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PulseVM", "Device audio scan failed: ${e.message}")
                if (!silentIfNoPermission) {
                    _statusMessage.value = "Could not scan device audio files"
                }
            } finally {
                _isScanningDeviceMusic.value = false
            }
        }
    }

    fun refreshAllLibraryTab(activeSearchQuery: String = "") {
        val trimmedQuery = activeSearchQuery.trim()
        if (trimmedQuery.isNotBlank()) {
            searchTracks(trimmedQuery)
            return
        }
        if (settings.value.offlineMode) {
            _statusMessage.value = "Turn off Offline Mode to refresh online songs"
            return
        }
        allTabLoadMoreJob?.cancel()
        _isLoadingMoreAllLibrary.value = false
        allTabRefreshJob?.cancel()
        allTabRefreshJob = viewModelScope.launch {
            _isRefreshingAllLibrary.value = true
            try {
                val (signals, roomSnapshot) = coroutineScope {
                    val s = async { libraryRepo.getRecentSignals() }
                    val r = async { libraryRepo.getAllTracksSnapshot() }
                    s.await() to r.await()
                }
                val roomById = roomSnapshot.associateBy { it.id }
                val liveDna = recommendationEngine.computeSonicDna(signals, roomSnapshot)
                val likedTracks = collectLikedSeedTracks(roomSnapshot, signals)
                val recentArtists = collectRecentArtistSeeds(likedTracks, roomSnapshot)
                val queryPage = ++allTabRefreshCount
                allTabPage = queryPage

                val fetchedCatalog = withTimeoutOrNull(7_500L) {
                    try {
                        youTubeClient.fetchDiscoveryCatalog(
                            moodPrompt = null,
                            preferredGenres = liveDna.topGenres,
                            recentArtists = recentArtists,
                            limit = 18,
                            page = queryPage
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w("PulseVM", "All tab refresh error: ${e.message}")
                        emptyList()
                    }
                }.orEmpty()

                if (fetchedCatalog.isNotEmpty()) {
                    val mergedLive = fetchedCatalog
                        .distinctBy { it.id }
                        .map { mergeSavedFlags(it, roomById[it.id]) }
                    _remoteCatalog.value = mergedLive
                    _hasMoreAllLibrary.value = true
                    withContext(Dispatchers.IO) {
                        runCatching { libraryRepo.replaceRemoteCatalogCache(mergedLive) }
                    }
                } else {
                    _statusMessage.value = "Could not fetch fresh online tracks right now"
                }
            } finally {
                _isRefreshingAllLibrary.value = false
            }
        }
    }

    fun loadMoreAllLibraryTab() {
        if (settings.value.offlineMode) {
            _hasMoreAllLibrary.value = false
            return
        }
        if (_isLoadingMoreAllLibrary.value || !_hasMoreAllLibrary.value) return
        if (allTabLoadMoreJob?.isActive == true || allTabRefreshJob?.isActive == true) return

        allTabLoadMoreJob = viewModelScope.launch {
            _isLoadingMoreAllLibrary.value = true
            try {
                val existingIds = _remoteCatalog.value.mapTo(HashSet()) { it.id }
                allTabPage += 1
                val (signals, roomSnapshot) = coroutineScope {
                    val s = async { libraryRepo.getRecentSignals() }
                    val r = async { libraryRepo.getAllTracksSnapshot() }
                    s.await() to r.await()
                }
                val roomById = roomSnapshot.associateBy { it.id }
                val liveDna = recommendationEngine.computeSonicDna(signals, roomSnapshot)
                val likedTracks = collectLikedSeedTracks(roomSnapshot, signals)
                val recentArtists = collectRecentArtistSeeds(likedTracks, roomSnapshot)

                val fetched = withTimeoutOrNull(7_500L) {
                    runCatching {
                        youTubeClient.fetchPaginatedDiscoveryBatch(
                            page = allTabPage,
                            moodPrompt = null,
                            preferredGenres = liveDna.topGenres,
                            likedTracks = likedTracks,
                            recentArtists = recentArtists,
                            excludedIds = existingIds,
                            targetCount = 16
                        )
                    }.getOrDefault(emptyList())
                }.orEmpty()

                val freshNew = fetched
                    .distinctBy { it.id }
                    .filter { it.id !in existingIds }
                    .take(18)
                    .map { mergeSavedFlags(it, roomById[it.id]) }

                if (freshNew.isNotEmpty()) {
                    _remoteCatalog.update { existing -> (existing + freshNew).distinctBy { it.id } }
                    withContext(Dispatchers.IO) {
                        runCatching { libraryRepo.cacheRemoteCatalog(freshNew) }
                    }
                }

                if (freshNew.isEmpty() && allTabPage >= allTabRefreshCount + 8) {
                    _hasMoreAllLibrary.value = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PulseVM", "All tab loadMore error: ${e.message}")
            } finally {
                _isLoadingMoreAllLibrary.value = false
            }
        }
    }

    fun refreshDownloadedLibraryTab() {
        if (_isRefreshingDownloadedLibrary.value) return
        downloadedTabRefreshJob?.cancel()
        downloadedTabRefreshJob = viewModelScope.launch(Dispatchers.IO) {
            _isRefreshingDownloadedLibrary.value = true
            try {
                libraryRepo.verifyOfflineCacheIntegrity()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("PulseVM", "Downloaded tab refresh failed: ${e.message}")
            } finally {
                _isRefreshingDownloadedLibrary.value = false
            }
        }
    }

    fun syncLocalTracksMetadataAndLyrics() {
        if (_isSyncingLocalLyrics.value) return
        if (settings.value.offlineMode) {
            _statusMessage.value = "Turn off Offline Mode to fetch metadata & lyrics"
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _isSyncingLocalLyrics.value = true
            try {
                val tracks = libraryRepo.getOfflinePlayableSnapshot()
                if (tracks.isEmpty()) {
                    _statusMessage.value = "No device or offline tracks to sync"
                    return@launch
                }
                var updatedLyricsCount = 0
                tracks.forEach { before ->
                    val beforeHasLyrics = before.syncedLrcText.isNotBlank() || before.plainLyrics.isNotBlank()
                    val beforeArt = before.artworkUrl.isNotBlank()
                    val enriched = enrichLocalTrackMetadataAndLyrics(before)
                    val afterHasLyrics = enriched.syncedLrcText.isNotBlank() || enriched.plainLyrics.isNotBlank()
                    val changed = enriched != before
                    if (changed) {
                        libraryRepo.upsertTrack(enriched)
                        if (!beforeHasLyrics && afterHasLyrics) updatedLyricsCount++
                        if (playbackState.value.currentTrack?.id == enriched.id) {
                            playbackController.updateTrackMetadata(enriched)
                            if (!beforeArt && enriched.artworkUrl.isNotBlank()) {
                                extractAccentForTrack(enriched)
                            }
                            if (_parsedLyrics.value.isEmpty() && afterHasLyrics) {
                                _parsedLyrics.value = LrclibClient.toDisplayLyrics(
                                    enriched.syncedLrcText,
                                    enriched.plainLyrics,
                                    enriched.durationMs
                                )
                            }
                        }
                    }
                }
                _statusMessage.value = if (updatedLyricsCount > 0) {
                    "Fetched synchronized lyrics for $updatedLyricsCount local track(s)"
                } else {
                    "Local device metadata & lyrics are up to date"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _statusMessage.value = "Could not complete local lyrics sync"
            } finally {
                _isSyncingLocalLyrics.value = false
            }
        }
    }

    private suspend fun enrichLocalTrackMetadataAndLyrics(track: Track): Track {
        var current = track
        if (current.artworkUrl.isBlank() && current.localUri.isNotBlank()) {
            val embedded = safImporter.resolveEmbeddedArtwork(current.id, current.localUri)
            if (embedded.isNotBlank()) {
                current = current.copy(artworkUrl = embedded)
            }
        }

        val isLocalSource = current.sourceType == TrackSourceType.LOCAL_SAF || current.sourceType == TrackSourceType.CLOUD_SAF
        val hasPlaceholderArtist = current.artist.equals("Local Device", true) ||
            current.artist.equals("Cloud Drive", true) ||
            current.artist.isBlank()

        var resolvedMeta = if (isLocalSource && (hasPlaceholderArtist || current.artworkUrl.isBlank())) {
            metadataResolver.resolveMetadata(current.title, current.artist, current.durationMs)
        } else null

        if (resolvedMeta != null) {
            current = current.copy(
                title = if (hasPlaceholderArtist && resolvedMeta.title.isNotBlank()) resolvedMeta.title else current.title,
                artist = if (hasPlaceholderArtist && resolvedMeta.artist.isNotBlank()) resolvedMeta.artist else current.artist,
                album = if ((current.album.equals("On Device", true) || current.album.equals("Cloud Synced", true)) && resolvedMeta.album.isNotBlank()) resolvedMeta.album else current.album,
                genre = if (current.genre.equals("Imported", true) && resolvedMeta.genre.isNotBlank()) resolvedMeta.genre else current.genre,
                artworkUrl = current.artworkUrl.ifBlank { resolvedMeta.artworkUrl }
            )
        }

        if (current.artworkUrl.isBlank()) {
            val onlineArt = metadataResolver.lookupArtworkUrl(current.title, current.artist)
            if (!onlineArt.isNullOrBlank()) current = current.copy(artworkUrl = onlineArt)
        }

        if (current.syncedLrcText.isBlank() && current.plainLyrics.isBlank()) {
            var lyrics = lrclibClient.fetchLyrics(current.title, current.artist, current.durationMs, current.album)
            if (lyrics.syncedLrc.isBlank() && lyrics.plainLyrics.isBlank() && resolvedMeta == null) {
                resolvedMeta = metadataResolver.resolveMetadata(current.title, current.artist, current.durationMs)
                if (resolvedMeta != null) {
                    lyrics = lrclibClient.fetchLyrics(
                        resolvedMeta.title,
                        resolvedMeta.artist,
                        resolvedMeta.durationMs.takeIf { it > 0L } ?: current.durationMs,
                        resolvedMeta.album
                    )
                    if (current.artworkUrl.isBlank() && resolvedMeta.artworkUrl.isNotBlank()) {
                        current = current.copy(artworkUrl = resolvedMeta.artworkUrl)
                    }
                }
            }
            if (lyrics.syncedLrc.isNotBlank() || lyrics.plainLyrics.isNotBlank()) {
                current = current.copy(
                    syncedLrcText = lyrics.syncedLrc,
                    plainLyrics = lyrics.plainLyrics
                )
            }
        }
        return current
    }

    fun refreshLyricsForTrack(
        track: Track,
        customTitle: String? = null,
        customArtist: String? = null
    ) {
        loadLyricsForTrack(
            track = track,
            overrideTitle = customTitle?.trim()?.takeIf { it.isNotBlank() },
            overrideArtist = customArtist?.trim(),
            forceNetwork = true
        )
    }

    private fun loadLyricsForTrack(
        track: Track,
        overrideTitle: String? = null,
        overrideArtist: String? = null,
        forceNetwork: Boolean = false
    ) {
        viewModelScope.launch {
            _aiTrackStory.value = null
            if (!forceNetwork) {
                val cachedTrack = libraryRepo.getTrackById(track.id)
                val synced = track.syncedLrcText.ifBlank { cachedTrack?.syncedLrcText.orEmpty() }
                val plain = track.plainLyrics.ifBlank { cachedTrack?.plainLyrics.orEmpty() }
                if (synced.isNotBlank() || plain.isNotBlank()) {
                    _parsedLyrics.value = LrclibClient.toDisplayLyrics(synced, plain, track.durationMs)
                    return@launch
                }
            }

            if (settings.value.offlineMode) {
                _parsedLyrics.value = emptyList()
                if (forceNetwork) {
                    _statusMessage.value = "Turn off Offline Mode to fetch lyrics online"
                }
                return@launch
            }

            _isLoadingLyrics.value = true
            try {
                val queryTitle = overrideTitle ?: track.title
                val queryArtist = overrideArtist ?: track.artist
                var fetched: LyricsPayload = lrclibClient.fetchLyrics(
                    title = queryTitle,
                    artist = queryArtist,
                    durationMs = track.durationMs,
                    albumName = track.album
                )

                var enrichedTrack = track
                if (fetched.syncedLrc.isBlank() && fetched.plainLyrics.isBlank()) {
                    val resolvedMeta = metadataResolver.resolveMetadata(queryTitle, queryArtist, track.durationMs)
                    if (resolvedMeta != null) {
                        fetched = lrclibClient.fetchLyrics(
                            title = resolvedMeta.title,
                            artist = resolvedMeta.artist,
                            durationMs = resolvedMeta.durationMs.takeIf { it > 0L } ?: track.durationMs,
                            albumName = resolvedMeta.album
                        )
                        val isPlaceholderArtist = enrichedTrack.artist.equals("Local Device", true) ||
                            enrichedTrack.artist.equals("Cloud Drive", true)
                        if (isPlaceholderArtist || enrichedTrack.artworkUrl.isBlank()) {
                            enrichedTrack = enrichedTrack.copy(
                                artist = if (isPlaceholderArtist && resolvedMeta.artist.isNotBlank()) resolvedMeta.artist else enrichedTrack.artist,
                                artworkUrl = enrichedTrack.artworkUrl.ifBlank { resolvedMeta.artworkUrl }
                            )
                            libraryRepo.upsertTrack(enrichedTrack)
                        }
                    }
                }

                if (fetched.syncedLrc.isNotBlank() || fetched.plainLyrics.isNotBlank()) {
                    _parsedLyrics.value = LrclibClient.toDisplayLyrics(
                        fetched.syncedLrc,
                        fetched.plainLyrics,
                        enrichedTrack.durationMs
                    )
                    libraryRepo.updateLyrics(enrichedTrack.id, fetched.syncedLrc, fetched.plainLyrics)
                    val updatedTrack = enrichedTrack.copy(
                        syncedLrcText = fetched.syncedLrc,
                        plainLyrics = fetched.plainLyrics
                    )
                    playbackController.updateTrackMetadata(updatedTrack)
                    _remoteCatalog.update { list -> list.map { if (it.id == enrichedTrack.id) updatedTrack else it } }
                } else {
                    _parsedLyrics.value = emptyList()
                    if (forceNetwork) {
                        _statusMessage.value = "No lyrics found for \"$queryTitle\""
                    }
                }
            } finally {
                _isLoadingLyrics.value = false
            }
        }
    }

    fun generateAiVibeStory(track: Track) {
        viewModelScope.launch {
            _aiTrackStory.value = UiState.Loading
            val res = recommendationEngine.generateTrackVibeStory(track)
            _aiTrackStory.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = {
                    UiState.Error(
                        YouTubeMusicClient.humanReadableError(
                            error = it,
                            fallback = "Track story is unavailable right now."
                        )
                    )
                }
            )
        }
    }

    private fun backfillMissingLocalArtwork() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val tracks = libraryRepo.getOfflinePlayableSnapshot()
                    .filter { it.artworkUrl.isBlank() || (it.syncedLrcText.isBlank() && it.plainLyrics.isBlank()) }
                    .take(20)
                tracks.forEach { before ->
                    val enriched = if (!settings.value.offlineMode) {
                        enrichLocalTrackMetadataAndLyrics(before)
                    } else {
                        val art = if (before.artworkUrl.isBlank()) {
                            safImporter.resolveEmbeddedArtwork(before.id, before.localUri)
                        } else before.artworkUrl
                        before.copy(artworkUrl = art)
                    }
                    if (enriched != before) {
                        libraryRepo.upsertTrack(enriched)
                        if (playbackState.value.currentTrack?.id == before.id) {
                            playbackController.updateTrackMetadata(enriched)
                            if (before.displayArtworkUri.isBlank() && enriched.displayArtworkUri.isNotBlank()) {
                                extractAccentForTrack(enriched)
                            }
                            if (_parsedLyrics.value.isEmpty() &&
                                (enriched.syncedLrcText.isNotBlank() || enriched.plainLyrics.isNotBlank())
                            ) {
                                _parsedLyrics.value = LrclibClient.toDisplayLyrics(
                                    enriched.syncedLrcText,
                                    enriched.plainLyrics,
                                    enriched.durationMs
                                )
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun extractAccentForTrack(track: Track) {
        viewModelScope.launch {
            if (!settings.value.dynamicAlbumGlow) {
                _albumAccent.value = null
                return@launch
            }

            var activeTrack = track
            if (activeTrack.displayArtworkUri.isBlank()) {
                // Immediately apply vivid sonic accent so device songs transition smoothly right away
                _albumAccent.value = AlbumColorExtractor.deriveTrackAccentFallback(activeTrack)

                var resolvedArt = if (activeTrack.localUri.isNotBlank()) {
                    safImporter.resolveEmbeddedArtwork(activeTrack.id, activeTrack.localUri)
                } else ""
                if (resolvedArt.isBlank() && !settings.value.offlineMode) {
                    resolvedArt = metadataResolver.lookupArtworkUrl(activeTrack.title, activeTrack.artist).orEmpty()
                }
                if (resolvedArt.isNotBlank()) {
                    libraryRepo.updateArtwork(activeTrack.id, resolvedArt)
                    activeTrack = activeTrack.copy(artworkUrl = resolvedArt)
                    playbackController.updateTrackMetadata(activeTrack)
                }
            }

            val extracted = if (activeTrack.displayArtworkUri.isNotBlank()) {
                AlbumColorExtractor.extractAccentColor(appContext, activeTrack.displayArtworkUri)
            } else null

            _albumAccent.value = extracted ?: AlbumColorExtractor.deriveTrackAccentFallback(activeTrack)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        PreferencesRepository.cacheThemeMode(appContext, mode)
        viewModelScope.launch(Dispatchers.IO) { prefsRepo.setThemeMode(mode) }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setOfflineMode(enabled)
            refreshCatalogAndRecommendations()
        }
    }

    fun setDynamicAlbumGlow(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDynamicAlbumGlow(enabled)
            if (!enabled) _albumAccent.value = null
            else playbackState.value.currentTrack?.let { extractAccentForTrack(it) }
        }
    }

    fun setHighResStreaming(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHighResStreaming(enabled) }
    }

    fun setCrossfadeSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(0, 12)
        playbackController.setCrossfadeSeconds(clamped)
        viewModelScope.launch { prefsRepo.setCrossfadeSeconds(clamped) }
    }

    fun setSmartFadeOut(enabled: Boolean) {
        playbackController.setSmartFadeOutEnabled(enabled)
        viewModelScope.launch { prefsRepo.setSmartFadeOut(enabled) }
    }

    fun setVisualizerStyleIndex(index: Int) {
        viewModelScope.launch { prefsRepo.setVisualizerStyleIndex(index.coerceIn(0, 2)) }
    }

    fun setVisualizerLayout(
        heightDp: Int,
        verticalPaddingDp: Int,
        horizontalPaddingDp: Int
    ) {
        viewModelScope.launch {
            prefsRepo.setVisualizerLayout(
                heightDp = heightDp,
                verticalPaddingDp = verticalPaddingDp,
                horizontalPaddingDp = horizontalPaddingDp
            )
        }
    }

    fun setVisualizerTuning(
        particleMotionScale: Float,
        intensityScale: Float
    ) {
        viewModelScope.launch {
            prefsRepo.setVisualizerTuning(
                particleMotionScale = particleMotionScale,
                intensityScale = intensityScale
            )
        }
    }

    fun resetVisualizerSettings() {
        viewModelScope.launch {
            prefsRepo.resetVisualizerSettings()
            _statusMessage.value = "Visualizer reset to Neon Skyline default"
        }
    }

    fun startSleepTimer(minutes: Int) {
        playbackController.startSleepTimer(minutes)
        _statusMessage.value = if (minutes > 0) {
            "Sleep timer set for $minutes min"
        } else {
            "Sleep timer turned off"
        }
    }

    fun extendSleepTimer(extraMinutes: Int = 5) {
        playbackController.extendSleepTimer(extraMinutes)
        _statusMessage.value = "Added $extraMinutes min to sleep timer"
    }

    fun cancelSleepTimer() {
        playbackController.cancelSleepTimer()
        _statusMessage.value = "Sleep timer cancelled"
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        playbackController.setEqualizerEnabled(enabled)
        persistCurrentEqualizerState()
    }

    fun applySoundscapePreset(preset: SoundscapePreset) {
        playbackController.applySoundscapePreset(preset)
        persistCurrentEqualizerState()
    }

    fun updateEqualizerBand(index: Int, millibel: Int) {
        playbackController.updateCustomBand(index, millibel)
        persistCurrentEqualizerState()
    }

    fun updateBassBoost(strength: Int) {
        playbackController.updateBassBoost(strength)
        persistCurrentEqualizerState()
    }

    fun updateReverbPreset(preset: Int) {
        playbackController.updateReverbPreset(preset)
        persistCurrentEqualizerState()
    }

    fun resetEqualizer() {
        playbackController.resetEqualizer()
        persistCurrentEqualizerState()
        _statusMessage.value = "Equalizer reset to Flat Studio"
    }

    private fun persistCurrentEqualizerState() {
        val s = playbackController.state.value
        viewModelScope.launch {
            prefsRepo.setEqualizerState(
                enabled = s.eqEnabled,
                soundscapeId = s.activeSoundscape.id,
                bandLevels = s.bandLevels,
                bassBoost = s.bassBoost,
                reverbPreset = s.reverbPreset
            )
        }
    }

    fun clearMetadataCache() {
        viewModelScope.launch {
            val removed = libraryRepo.clearRemoteMetadataCache()
            _statusMessage.value = if (removed > 0) {
                "Cleared $removed cached metadata entries (offline files kept)"
            } else {
                "Metadata cache is already clean"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        playbackController.release()
    }
}
