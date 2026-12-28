package com.minivinylswap.app.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minivinylswap.app.R
import com.minivinylswap.app.data.ArtworkSource
import com.minivinylswap.app.data.Rarity
import com.minivinylswap.app.data.TrackSortOrder
import com.minivinylswap.app.data.VinylTrack
import com.minivinylswap.app.ui.components.AdvancedModeWarningBanner
import com.minivinylswap.app.ui.components.AlbumGridCard
import com.minivinylswap.app.ui.components.KidFriendlyErrorCard
import com.minivinylswap.app.ui.components.KidSearchBar
import com.minivinylswap.app.ui.components.NfcAvailabilityBanner
import com.minivinylswap.app.ui.components.ParentHoldGearButton
import com.minivinylswap.app.ui.components.ParentSettingsDialog
import com.minivinylswap.app.ui.components.QuickTrackShelf
import com.minivinylswap.app.ui.components.RarityFilterChips
import com.minivinylswap.app.ui.components.ReadResultModal
import com.minivinylswap.app.ui.components.ScanIllustrationCard
import com.minivinylswap.app.ui.components.SortOrderChips
import com.minivinylswap.app.ui.components.WriteSongModal
import com.minivinylswap.app.ui.theme.LocalVinylExtendedColors
import java.util.Locale

@Composable
fun VinylNfcScreen(
    viewModel: VinylNfcViewModel,
    onOpenNfcSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val artworkByHex by viewModel.artworkByHex.collectAsStateWithLifecycle()
    val view = LocalView.current

    LaunchedEffect(viewModel) {
        viewModel.hapticSignals.collect { signal ->
            val feedbackConstant = when (signal) {
                HapticSignal.SUCCESS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.LONG_PRESS
                }

                HapticSignal.ERROR -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.REJECT
                } else {
                    HapticFeedbackConstants.LONG_PRESS
                }
            }
            view.performHapticFeedback(feedbackConstant)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.destination,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(180)) },
            label = "home_destination_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { destination ->
            when (destination) {
                HomeDestination.SCAN_HOME -> {
                    ScanRecordHomeScreen(
                        uiState = uiState,
                        onOpenNfcSettings = onOpenNfcSettings,
                        onOpenParentSettings = viewModel::openParentSettings,
                        onDismissError = viewModel::dismissHomeError,
                        onBrowseSongs = viewModel::openSongPicker,
                    )
                }

                HomeDestination.SONG_PICKER -> {
                    BackHandler(enabled = uiState.activeOverlay is ActiveOverlay.None) {
                        viewModel.navigateBackToScanHome()
                    }
                    SongPickerScreen(
                        uiState = uiState,
                        artworkByHex = artworkByHex,
                        onBack = viewModel::navigateBackToScanHome,
                        onOpenNfcSettings = onOpenNfcSettings,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSortOrderChange = viewModel::updateSortOrder,
                        onRaritySelected = viewModel::updateRarityFilter,
                        onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSongTapped = viewModel::onSongTapped,
                        onRequestArtwork = viewModel::requestArtwork,
                        onArtworkLoadError = viewModel::onArtworkLoadError,
                    )
                }
            }
        }
    }

    // Automatic Read modal ("What's on this record?")
    when (val overlay = uiState.activeOverlay) {
        is ActiveOverlay.ReadResult -> {
            val matchedTrack = overlay.result.matchedTrack
            ReadResultModal(
                result = overlay.result,
                artworkSource = matchedTrack?.let { artworkByHex[it.hexCode] },
                showTechnicalDetails = uiState.showTechnicalDetails,
                onRequestArtwork = viewModel::requestArtwork,
                onArtworkLoadError = viewModel::onArtworkLoadError,
                onPickNewSong = viewModel::openSongPicker,
                onDone = viewModel::dismissOverlay,
            )
        }

        is ActiveOverlay.WriteReady,
        is ActiveOverlay.WriteSuccess -> {
            WriteSongModal(
                overlay = overlay,
                artworkByHex = artworkByHex,
                nfcAvailability = uiState.nfcAvailability,
                isBusy = uiState.isBusy,
                onlyPreformatted = uiState.onlyPreformatted,
                showTechnicalDetails = uiState.showTechnicalDetails,
                onOpenNfcSettings = onOpenNfcSettings,
                onRequestArtwork = viewModel::requestArtwork,
                onArtworkLoadError = viewModel::onArtworkLoadError,
                onCancelWrite = viewModel::dismissOverlay,
                onDoneToHome = viewModel::finishWriteAndReturnHome,
            )
        }

        ActiveOverlay.None -> Unit
    }

    if (uiState.showParentSettings) {
        ParentSettingsDialog(
            onlyPreformatted = uiState.onlyPreformatted,
            showTechnicalDetails = uiState.showTechnicalDetails,
            onOnlyPreformattedChange = viewModel::setOnlyPreformatted,
            onShowTechnicalDetailsChange = viewModel::setShowTechnicalDetails,
            onDismiss = viewModel::closeParentSettings,
        )
    }
}

@Composable
private fun ScanRecordHomeScreen(
    uiState: VinylUiState,
    onOpenNfcSettings: () -> Unit,
    onOpenParentSettings: () -> Unit,
    onDismissError: () -> Unit,
    onBrowseSongs: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeTopBar(
            onOpenParentSettings = onOpenParentSettings,
            modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
        )

        AnimatedVisibility(visible = !uiState.onlyPreformatted) {
            AdvancedModeWarningBanner(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .padding(bottom = 10.dp),
            )
        }

        if (uiState.nfcAvailability != NfcAvailability.AVAILABLE) {
            NfcAvailabilityBanner(
                nfcAvailability = uiState.nfcAvailability,
                onOpenNfcSettings = onOpenNfcSettings,
                compact = false,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .padding(bottom = 10.dp),
            )
        }

        AnimatedVisibility(visible = uiState.homeError != null) {
            val error = uiState.homeError
            if (error != null) {
                KidFriendlyErrorCard(
                    error = error,
                    showTechnicalDetails = uiState.showTechnicalDetails,
                    onDismiss = onDismissError,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .padding(bottom = 10.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ScanIllustrationCard(
                isNfcAvailable = uiState.nfcAvailability == NfcAvailability.AVAILABLE,
                isBusy = uiState.isBusy,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.home_scan_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .testTag("scan_home_title"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.home_scan_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        VibrantPrimaryPillButton(
            text = stringResource(R.string.action_pick_new_song),
            onClick = onBrowseSongs,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(bottom = 10.dp)
                .testTag("browse_songs_button"),
        )

        Text(
            text = stringResource(R.string.app_disclaimer),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(bottom = 12.dp)
                .testTag("home_disclaimer_text"),
        )
    }
}

@Composable
private fun VibrantPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalVinylExtendedColors.current

    Surface(
        modifier = modifier.heightIn(min = 58.dp),
        shape = CircleShape,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.primary,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            extended.tealAccent,
                            MaterialTheme.colorScheme.primary,
                            extended.gradientEnd,
                        ),
                    ),
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun SongPickerScreen(
    uiState: VinylUiState,
    artworkByHex: Map<String, ArtworkSource>,
    onBack: () -> Unit,
    onOpenNfcSettings: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortOrderChange: (TrackSortOrder) -> Unit,
    onRaritySelected: (Rarity?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleFavorite: (VinylTrack) -> Unit,
    onSongTapped: (VinylTrack) -> Unit,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
) {
    val extended = LocalVinylExtendedColors.current
    val showQuickShelves = uiState.searchQuery.isBlank() &&
        !uiState.favoritesOnly &&
        uiState.rarityFilter == null
    val favoriteTracks = uiState.favoriteTracks

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val gridColumns = if (maxWidth >= 700.dp) {
            GridCells.Adaptive(minSize = 175.dp)
        } else {
            GridCells.Fixed(2)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            // Cleaner top bar: back arrow + "Pick a New Song" only (no gear icon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("song_picker_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = stringResource(R.string.picker_screen_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            AnimatedVisibility(visible = !uiState.onlyPreformatted) {
                AdvancedModeWarningBanner(
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }

            if (uiState.nfcAvailability != NfcAvailability.AVAILABLE) {
                NfcAvailabilityBanner(
                    nfcAvailability = uiState.nfcAvailability,
                    onOpenNfcSettings = onOpenNfcSettings,
                    compact = true,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }

            KidSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(bottom = 10.dp),
            )

            SortOrderChips(
                sortOrder = uiState.sortOrder,
                onSortOrderChange = onSortOrderChange,
                modifier = Modifier.padding(bottom = 6.dp),
            )

            RarityFilterChips(
                selectedRarity = uiState.rarityFilter,
                favoritesOnly = uiState.favoritesOnly,
                onRaritySelected = onRaritySelected,
                onToggleFavoritesOnly = onToggleFavoritesOnly,
                modifier = Modifier.padding(bottom = 12.dp),
            )

            LazyVerticalGrid(
                columns = gridColumns,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("album_grid"),
                contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (showQuickShelves && favoriteTracks.isNotEmpty()) {
                    item(
                        key = "favorites_shelf",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        QuickTrackShelf(
                            title = stringResource(R.string.section_favorites_title),
                            icon = Icons.Rounded.Star,
                            iconTint = extended.yellowAccent,
                            tracks = favoriteTracks,
                            artworkByHex = artworkByHex,
                            favoriteHexCodes = uiState.favoriteHexCodes,
                            onSelect = onSongTapped,
                            onToggleFavorite = onToggleFavorite,
                            onRequestArtwork = onRequestArtwork,
                            onArtworkLoadError = onArtworkLoadError,
                            sectionTestTag = "favorites_quick_shelf",
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }

                if (showQuickShelves && uiState.recentTracks.isNotEmpty()) {
                    item(
                        key = "recents_shelf",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        QuickTrackShelf(
                            title = stringResource(R.string.section_recent_title),
                            icon = Icons.Rounded.History,
                            iconTint = MaterialTheme.colorScheme.primary,
                            tracks = uiState.recentTracks,
                            artworkByHex = artworkByHex,
                            favoriteHexCodes = uiState.favoriteHexCodes,
                            onSelect = onSongTapped,
                            onToggleFavorite = onToggleFavorite,
                            onRequestArtwork = onRequestArtwork,
                            onArtworkLoadError = onArtworkLoadError,
                            sectionTestTag = "recents_quick_shelf",
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }

                if (uiState.filteredTracks.isEmpty()) {
                    item(
                        key = "empty_search",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        EmptySongsCard(
                            isEmptyFavorites = uiState.favoritesOnly && uiState.searchQuery.isBlank() && uiState.rarityFilter == null,
                        )
                    }
                } else {
                    items(
                        items = uiState.filteredTracks,
                        key = { it.hexCode },
                    ) { track ->
                        AlbumGridCard(
                            track = track,
                            artworkSource = artworkByHex[track.hexCode],
                            isFavorite = track.hexCode.uppercase(Locale.US) in uiState.favoriteHexCodes,
                            showTechnicalDetails = uiState.showTechnicalDetails,
                            onSelect = { onSongTapped(track) },
                            onToggleFavorite = { onToggleFavorite(track) },
                            onRequestArtwork = onRequestArtwork,
                            onArtworkLoadError = onArtworkLoadError,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    onOpenParentSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalVinylExtendedColors.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                extended.gradientStart,
                                MaterialTheme.colorScheme.primary,
                                extended.gradientEnd,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        ParentHoldGearButton(onHoldCompleted = onOpenParentSettings)
    }
}

@Composable
private fun EmptySongsCard(
    isEmptyFavorites: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extended = LocalVinylExtendedColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("empty_search_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (isEmptyFavorites) Icons.Rounded.StarBorder else Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = if (isEmptyFavorites) extended.yellowAccent else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = stringResource(
                    if (isEmptyFavorites) R.string.favorites_empty_title else R.string.search_empty_title,
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    if (isEmptyFavorites) R.string.favorites_empty_detail else R.string.search_empty_detail,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
