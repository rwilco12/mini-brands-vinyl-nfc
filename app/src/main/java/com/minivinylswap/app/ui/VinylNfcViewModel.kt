package com.minivinylswap.app.ui

import android.app.Application
import android.nfc.Tag
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.minivinylswap.app.data.AlbumArtRepository
import com.minivinylswap.app.data.ArtworkSource
import com.minivinylswap.app.data.Rarity
import com.minivinylswap.app.data.TrackCatalog
import com.minivinylswap.app.data.TrackPreferencesRepository
import com.minivinylswap.app.data.TrackSortOrder
import com.minivinylswap.app.data.VinylTrack
import com.minivinylswap.app.nfc.NfcErrorReason
import com.minivinylswap.app.nfc.VinylNfcManager
import com.minivinylswap.app.nfc.VinylReadResult
import com.minivinylswap.app.nfc.VinylWriteResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

enum class NfcAvailability {
    AVAILABLE,
    DISABLED,
    UNSUPPORTED,
}

enum class HapticSignal {
    SUCCESS,
    ERROR,
}

data class ScanErrorState(
    val reason: NfcErrorReason,
    val technicalDetail: String? = null,
)

sealed interface ActiveOverlay {
    /** Home screen: automatic Read mode. */
    data object None : ActiveOverlay

    /** "What's on this record?" modal shown automatically after scanning on Home. */
    data class ReadResult(val result: VinylReadResult.Success) : ActiveOverlay

    /** Focused Write modal shown after tapping any song card. */
    data class WriteReady(
        val track: VinylTrack,
        val error: ScanErrorState? = null,
    ) : ActiveOverlay

    /** "All Done!" celebration state — ignores incoming NFC scans until dismissed. */
    data class WriteSuccess(
        val track: VinylTrack,
        val verifiedPage07Hex: String,
        val initializedFullTag: Boolean,
    ) : ActiveOverlay
}

enum class HomeDestination {
    SCAN_HOME,
    SONG_PICKER,
}

data class VinylUiState(
    val destination: HomeDestination = HomeDestination.SCAN_HOME,
    val nfcAvailability: NfcAvailability = NfcAvailability.AVAILABLE,
    val isBusy: Boolean = false,
    val searchQuery: String = "",
    val sortOrder: TrackSortOrder = TrackSortOrder.BY_SONG,
    val rarityFilter: Rarity? = null,
    val favoritesOnly: Boolean = false,
    val favoriteHexCodes: Set<String> = emptySet(),
    val recentTracks: List<VinylTrack> = emptyList(),
    val filteredTracks: List<VinylTrack> = TrackCatalog.sortedBySong,
    val onlyPreformatted: Boolean = true,
    val showTechnicalDetails: Boolean = false,
    val showParentSettings: Boolean = false,
    val activeOverlay: ActiveOverlay = ActiveOverlay.None,
    val homeError: ScanErrorState? = null,
) {
    val favoriteTracks: List<VinylTrack>
        get() = TrackCatalog.sortedBySong.filter {
            it.hexCode.uppercase(Locale.US) in favoriteHexCodes
        }
}

class VinylNfcViewModel(application: Application) : AndroidViewModel(application) {

    private val nfcManager = VinylNfcManager()
    private val albumArtRepository = AlbumArtRepository(application)
    private val trackPreferencesRepository = TrackPreferencesRepository(application)
    private val isProcessingTag = AtomicBoolean(false)

    private val _uiState = MutableStateFlow(
        VinylUiState(
            favoriteHexCodes = trackPreferencesRepository.loadFavoriteHexCodes(),
            recentTracks = trackPreferencesRepository.loadRecentHexCodes()
                .mapNotNull { TrackCatalog.findByHexCode(it) },
        ),
    )
    val uiState: StateFlow<VinylUiState> = _uiState.asStateFlow()

    val artworkByHex: StateFlow<Map<String, ArtworkSource>> = albumArtRepository.artworkByHex

    private val _hapticSignals = MutableSharedFlow<HapticSignal>(extraBufferCapacity = 4)
    val hapticSignals: SharedFlow<HapticSignal> = _hapticSignals.asSharedFlow()

    fun updateNfcAvailability(availability: NfcAvailability) {
        _uiState.update { it.copy(nfcAvailability = availability) }
    }

    fun openSongPicker() {
        _uiState.update {
            it.copy(
                destination = HomeDestination.SONG_PICKER,
                activeOverlay = ActiveOverlay.None,
                homeError = null,
            )
        }
    }

    fun navigateBackToScanHome() {
        _uiState.update {
            it.copy(
                destination = HomeDestination.SCAN_HOME,
                activeOverlay = ActiveOverlay.None,
                homeError = null,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredTracks = TrackCatalog.filter(
                    query = query,
                    sortOrder = current.sortOrder,
                    rarityFilter = current.rarityFilter,
                    favoritesOnly = current.favoritesOnly,
                    favoriteHexCodes = current.favoriteHexCodes,
                ),
            )
        }
    }

    fun updateSortOrder(sortOrder: TrackSortOrder) {
        _uiState.update { current ->
            if (current.sortOrder == sortOrder) {
                current
            } else {
                current.copy(
                    sortOrder = sortOrder,
                    filteredTracks = TrackCatalog.filter(
                        query = current.searchQuery,
                        sortOrder = sortOrder,
                        rarityFilter = current.rarityFilter,
                        favoritesOnly = current.favoritesOnly,
                        favoriteHexCodes = current.favoriteHexCodes,
                    ),
                )
            }
        }
    }

    fun updateRarityFilter(rarity: Rarity?) {
        _uiState.update { current ->
            if (current.rarityFilter == rarity) {
                current
            } else {
                current.copy(
                    rarityFilter = rarity,
                    filteredTracks = TrackCatalog.filter(
                        query = current.searchQuery,
                        sortOrder = current.sortOrder,
                        rarityFilter = rarity,
                        favoritesOnly = current.favoritesOnly,
                        favoriteHexCodes = current.favoriteHexCodes,
                    ),
                )
            }
        }
    }

    fun toggleFavoritesOnly() {
        _uiState.update { current ->
            val nextFavoritesOnly = !current.favoritesOnly
            current.copy(
                favoritesOnly = nextFavoritesOnly,
                filteredTracks = TrackCatalog.filter(
                    query = current.searchQuery,
                    sortOrder = current.sortOrder,
                    rarityFilter = current.rarityFilter,
                    favoritesOnly = nextFavoritesOnly,
                    favoriteHexCodes = current.favoriteHexCodes,
                ),
            )
        }
    }

    fun toggleFavorite(track: VinylTrack) {
        val updatedFavorites = trackPreferencesRepository.toggleFavorite(track.hexCode)
        _uiState.update { current ->
            current.copy(
                favoriteHexCodes = updatedFavorites,
                filteredTracks = TrackCatalog.filter(
                    query = current.searchQuery,
                    sortOrder = current.sortOrder,
                    rarityFilter = current.rarityFilter,
                    favoritesOnly = current.favoritesOnly,
                    favoriteHexCodes = updatedFavorites,
                ),
            )
        }
    }

    fun onSongTapped(track: VinylTrack) {
        requestArtwork(track)
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.WriteReady(track = track, error = null),
                homeError = null,
            )
        }
    }

    fun dismissOverlay() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.None,
                isBusy = false,
            )
        }
    }

    fun finishWriteAndReturnHome() {
        _uiState.update {
            it.copy(
                destination = HomeDestination.SCAN_HOME,
                activeOverlay = ActiveOverlay.None,
                isBusy = false,
                homeError = null,
            )
        }
    }

    fun dismissHomeError() {
        _uiState.update { it.copy(homeError = null) }
    }

    fun openParentSettings() {
        _hapticSignals.tryEmit(HapticSignal.SUCCESS)
        _uiState.update { it.copy(showParentSettings = true) }
    }

    fun closeParentSettings() {
        _uiState.update { it.copy(showParentSettings = false) }
    }

    fun setOnlyPreformatted(enabled: Boolean) {
        _uiState.update { it.copy(onlyPreformatted = enabled) }
    }

    fun setShowTechnicalDetails(enabled: Boolean) {
        _uiState.update { it.copy(showTechnicalDetails = enabled) }
    }

    fun requestArtwork(track: VinylTrack) {
        albumArtRepository.requestArtwork(track)
    }

    fun onArtworkLoadError(track: VinylTrack) {
        albumArtRepository.onArtworkLoadError(track)
    }

    fun onTagDiscovered(tag: Tag) {
        val snapshot = _uiState.value

        // Ignore scans while on "All Done!" screen or while Parent Settings are open
        // so holding a record near the phone does not cause repeated writes.
        if (snapshot.showParentSettings || snapshot.activeOverlay is ActiveOverlay.WriteSuccess) {
            return
        }

        if (!isProcessingTag.compareAndSet(false, true)) return

        viewModelScope.launch {
            try {
                when (val overlay = snapshot.activeOverlay) {
                    is ActiveOverlay.None,
                    is ActiveOverlay.ReadResult -> handleReadTag(tag)

                    is ActiveOverlay.WriteReady -> handleWriteTag(
                        tag = tag,
                        track = overlay.track,
                        onlyPreformatted = snapshot.onlyPreformatted,
                    )

                    is ActiveOverlay.WriteSuccess -> Unit
                }
            } finally {
                isProcessingTag.set(false)
            }
        }
    }

    private suspend fun handleReadTag(tag: Tag) {
        _uiState.update { it.copy(isBusy = true, homeError = null) }

        when (val result = nfcManager.readTag(tag)) {
            is VinylReadResult.Success -> {
                val updatedRecents = result.matchedTrack?.let { matched ->
                    requestArtwork(matched)
                    trackPreferencesRepository.recordRecent(matched.hexCode)
                        .mapNotNull { TrackCatalog.findByHexCode(it) }
                }
                _uiState.update { current ->
                    current.copy(
                        isBusy = false,
                        homeError = null,
                        recentTracks = updatedRecents ?: current.recentTracks,
                        activeOverlay = ActiveOverlay.ReadResult(result),
                    )
                }
                _hapticSignals.tryEmit(HapticSignal.SUCCESS)
            }

            is VinylReadResult.Failure -> {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        activeOverlay = ActiveOverlay.None,
                        homeError = ScanErrorState(
                            reason = result.reason,
                            technicalDetail = result.detail,
                        ),
                    )
                }
                _hapticSignals.tryEmit(HapticSignal.ERROR)
            }
        }
    }

    private suspend fun handleWriteTag(
        tag: Tag,
        track: VinylTrack,
        onlyPreformatted: Boolean,
    ) {
        _uiState.update {
            it.copy(
                isBusy = true,
                activeOverlay = ActiveOverlay.WriteReady(track = track, error = null),
            )
        }

        when (val result = nfcManager.writeTag(tag, track, onlyPreformatted)) {
            is VinylWriteResult.Success -> {
                val updatedRecents = trackPreferencesRepository.recordRecent(result.track.hexCode)
                    .mapNotNull { TrackCatalog.findByHexCode(it) }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        recentTracks = updatedRecents,
                        activeOverlay = ActiveOverlay.WriteSuccess(
                            track = result.track,
                            verifiedPage07Hex = result.verifiedPage07Hex,
                            initializedFullTag = result.initializedFullTag,
                        ),
                    )
                }
                _hapticSignals.tryEmit(HapticSignal.SUCCESS)
            }

            is VinylWriteResult.Failure -> {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        activeOverlay = ActiveOverlay.WriteReady(
                            track = track,
                            error = ScanErrorState(
                                reason = result.reason,
                                technicalDetail = result.detail,
                            ),
                        ),
                    )
                }
                _hapticSignals.tryEmit(HapticSignal.ERROR)
            }
        }
    }
}
