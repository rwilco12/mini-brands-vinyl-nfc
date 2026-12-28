package com.minivinylswap.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.minivinylswap.app.R
import com.minivinylswap.app.data.ArtworkSource
import com.minivinylswap.app.data.Rarity
import com.minivinylswap.app.data.TrackSortOrder
import com.minivinylswap.app.data.VinylTrack
import com.minivinylswap.app.ui.ActiveOverlay
import com.minivinylswap.app.ui.NfcAvailability
import com.minivinylswap.app.ui.ScanErrorState
import com.minivinylswap.app.ui.theme.HexPayloadTextStyle
import com.minivinylswap.app.ui.theme.JetBrainsMonoFontFamily
import com.minivinylswap.app.ui.theme.LocalVinylExtendedColors

@Composable
fun KidSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.home_search_placeholder),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("search_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.search_clear_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("track_search_input"),
        )
    }
}

@Composable
fun SortOrderChips(
    sortOrder: TrackSortOrder,
    onSortOrderChange: (TrackSortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = sortOrder == TrackSortOrder.BY_SONG,
            onClick = { onSortOrderChange(TrackSortOrder.BY_SONG) },
            shape = CircleShape,
            label = {
                Text(
                    text = stringResource(R.string.sort_by_song),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            leadingIcon = if (sortOrder == TrackSortOrder.BY_SONG) {
                {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = sortOrder == TrackSortOrder.BY_SONG,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("sort_by_song_chip"),
        )

        FilterChip(
            selected = sortOrder == TrackSortOrder.BY_ARTIST,
            onClick = { onSortOrderChange(TrackSortOrder.BY_ARTIST) },
            shape = CircleShape,
            label = {
                Text(
                    text = stringResource(R.string.sort_by_artist),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            leadingIcon = if (sortOrder == TrackSortOrder.BY_ARTIST) {
                {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = sortOrder == TrackSortOrder.BY_ARTIST,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("sort_by_artist_chip"),
        )
    }
}

/**
 * Horizontally scrollable row of compact filter chips:
 * All, Favorites, Rare, Uncommon, Common, Exclusive.
 */
@Composable
fun RarityFilterChips(
    selectedRarity: Rarity?,
    favoritesOnly: Boolean,
    onRaritySelected: (Rarity?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalVinylExtendedColors.current
    val rarityOptions: List<Rarity> = listOf(
        Rarity.RARE,
        Rarity.UNCOMMON,
        Rarity.COMMON,
        Rarity.EXCLUSIVE,
    )
    val isAllSelected = selectedRarity == null && !favoritesOnly

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("rarity_filter_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // "All" chip clears both rarity filter and favorites-only filter
        FilterChip(
            selected = isAllSelected,
            onClick = {
                if (selectedRarity != null) onRaritySelected(null)
                if (favoritesOnly) onToggleFavoritesOnly()
            },
            shape = CircleShape,
            label = {
                Text(
                    text = stringResource(R.string.rarity_filter_all),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            leadingIcon = if (isAllSelected) {
                {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = isAllSelected,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("rarity_chip_all"),
        )

        // "Favorites" toggle chip
        FilterChip(
            selected = favoritesOnly,
            onClick = onToggleFavoritesOnly,
            shape = CircleShape,
            label = {
                Text(
                    text = stringResource(R.string.favorites_chip_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (favoritesOnly) extended.rarityRareText else extended.yellowAccent,
                    modifier = Modifier.size(17.dp),
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = extended.yellowAccent,
                selectedLabelColor = extended.rarityRareText,
                selectedLeadingIconColor = extended.rarityRareText,
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = favoritesOnly,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                selectedBorderColor = extended.yellowAccent,
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("favorites_filter_chip"),
        )

        rarityOptions.forEach { rarity ->
            val isSelected = selectedRarity == rarity
            val labelText = when (rarity) {
                Rarity.COMMON -> stringResource(R.string.rarity_common)
                Rarity.UNCOMMON -> stringResource(R.string.rarity_uncommon)
                Rarity.RARE -> stringResource(R.string.rarity_rare)
                Rarity.EXCLUSIVE -> stringResource(R.string.rarity_exclusive)
            }
            val (selectedBg, selectedFg) = when (rarity) {
                Rarity.COMMON -> extended.rarityCommonBg to extended.rarityCommonText
                Rarity.UNCOMMON -> extended.rarityUncommonBg to extended.rarityUncommonText
                Rarity.RARE -> extended.rarityRareBg to extended.rarityRareText
                Rarity.EXCLUSIVE -> extended.rarityExclusiveBg to extended.rarityExclusiveText
            }
            val dotColor = when (rarity) {
                Rarity.COMMON -> extended.rarityCommonBg
                Rarity.UNCOMMON -> extended.rarityUncommonBg
                Rarity.RARE -> extended.rarityRareBg
                Rarity.EXCLUSIVE -> extended.rarityExclusiveBg
            }

            FilterChip(
                selected = isSelected,
                onClick = { onRaritySelected(if (isSelected) null else rarity) },
                shape = CircleShape,
                label = {
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                leadingIcon = if (!isSelected) {
                    {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                } else {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = selectedBg,
                    selectedLabelColor = selectedFg,
                    selectedLeadingIconColor = selectedFg,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    selectedBorderColor = selectedBg,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("rarity_chip_${rarity.name.lowercase()}"),
            )
        }
    }
}

/**
 * Compact horizontal shelf for quick one-tap access to Favorites or Recent Songs
 * at the top of the Song Picker grid.
 */
@Composable
fun QuickTrackShelf(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    tracks: List<VinylTrack>,
    artworkByHex: Map<String, ArtworkSource>,
    favoriteHexCodes: Set<String>,
    onSelect: (VinylTrack) -> Unit,
    onToggleFavorite: (VinylTrack) -> Unit,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
    sectionTestTag: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(sectionTestTag),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 2.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            items(
                items = tracks,
                key = { "${sectionTestTag}_${it.hexCode}" },
            ) { track ->
                val isFavorite = track.hexCode.uppercase() in favoriteHexCodes
                QuickShelfTrackCard(
                    track = track,
                    artworkSource = artworkByHex[track.hexCode],
                    isFavorite = isFavorite,
                    onSelect = { onSelect(track) },
                    onToggleFavorite = { onToggleFavorite(track) },
                    onRequestArtwork = onRequestArtwork,
                    onArtworkLoadError = onArtworkLoadError,
                )
            }
        }
    }
}

@Composable
private fun QuickShelfTrackCard(
    track: VinylTrack,
    artworkSource: ArtworkSource?,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
) {
    LaunchedEffect(track.artworkCacheKey) {
        onRequestArtwork(track)
    }

    val cardShape = RoundedCornerShape(18.dp)
    val artShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)

    Surface(
        modifier = Modifier
            .width(126.dp)
            .testTag("quick_track_card_${track.hexCode}"),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .clickable(onClick = onSelect),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AlbumArtThumbnail(
                    artworkSource = artworkSource,
                    contentDescription = stringResource(
                        R.string.album_art_description,
                        track.songName,
                        track.artist,
                    ),
                    size = 126.dp,
                    shape = artShape,
                    showBorder = false,
                    onRemoteLoadError = { onArtworkLoadError(track) },
                )

                FavoriteStarOverlayButton(
                    trackName = track.songName,
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .testTag("quick_favorite_star_${track.hexCode}"),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = track.songName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FavoriteStarOverlayButton(
    trackName: String,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalVinylExtendedColors.current
    val starScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "favorite_star_scale",
    )
    val contentDesc = if (isFavorite) {
        stringResource(R.string.action_remove_favorite, trackName)
    } else {
        stringResource(R.string.action_add_favorite, trackName)
    }

    // Standard IconButton preserves full 48.dp x 48.dp touch target while sizing only the visual badge.
    IconButton(
        onClick = onToggle,
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .size(32.dp)
                .scale(starScale),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.onBackground.copy(
                alpha = if (isFavorite) 0.72f else 0.46f,
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isFavorite) {
                    extended.yellowAccent.copy(alpha = 0.85f)
                } else {
                    Color.White.copy(alpha = 0.35f)
                },
            ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = contentDesc,
                    tint = if (isFavorite) extended.yellowAccent else Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

/**
 * Crisp white rounded album card with subtle drop shadow, edge-to-edge rounded
 * album art on top, rarity pill badge in the top-left corner, interactive favorite
 * star in the bottom-right corner of the art, bold dark Song Name (uniform 2-line
 * height), clear medium-gray Artist underneath, and gentle press scale.
 */
@Composable
fun AlbumGridCard(
    track: VinylTrack,
    artworkSource: ArtworkSource?,
    isFavorite: Boolean,
    showTechnicalDetails: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(track.artworkCacheKey) {
        onRequestArtwork(track)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "album_card_press_scale",
    )

    val cardShape = RoundedCornerShape(22.dp)
    val artShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale)
            .testTag("track_card_${track.hexCode}"),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isPressed) 1.dp else 4.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onSelect,
                ),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AlbumArtThumbnail(
                    artworkSource = artworkSource,
                    contentDescription = stringResource(
                        R.string.album_art_description,
                        track.songName,
                        track.artist,
                    ),
                    size = null,
                    shape = artShape,
                    showBorder = false,
                    onRemoteLoadError = { onArtworkLoadError(track) },
                )

                RarityPillBadge(
                    rarity = track.rarity,
                    compact = true,
                    showSparkle = track.rarity == Rarity.RARE || track.rarity == Rarity.EXCLUSIVE,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )

                if (showTechnicalDetails) {
                    HexCodeBadge(
                        hexCode = track.hexCode,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .testTag("track_hex_badge_${track.hexCode}"),
                    )
                }

                FavoriteStarOverlayButton(
                    trackName = track.songName,
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .testTag("favorite_star_${track.hexCode}"),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = track.songName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    minLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Focused Write modal opened when a user taps any song card.
 * Always shows the track's rarity pill badge and pauses NFC scans on "All Done!".
 */
@Composable
fun WriteSongModal(
    overlay: ActiveOverlay,
    artworkByHex: Map<String, ArtworkSource>,
    nfcAvailability: NfcAvailability,
    isBusy: Boolean,
    onlyPreformatted: Boolean,
    showTechnicalDetails: Boolean,
    onOpenNfcSettings: () -> Unit,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
    onCancelWrite: () -> Unit,
    onDoneToHome: () -> Unit,
) {
    Dialog(
        onDismissRequest = {
            if (!isBusy) {
                if (overlay is ActiveOverlay.WriteSuccess) onDoneToHome() else onCancelWrite()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = !isBusy,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("write_song_modal"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!onlyPreformatted) {
                    AdvancedModeWarningBanner()
                }

                when (overlay) {
                    is ActiveOverlay.WriteReady -> {
                        WriteReadyContent(
                            track = overlay.track,
                            artworkSource = artworkByHex[overlay.track.hexCode],
                            nfcAvailability = nfcAvailability,
                            isBusy = isBusy,
                            error = overlay.error,
                            showTechnicalDetails = showTechnicalDetails,
                            onOpenNfcSettings = onOpenNfcSettings,
                            onRequestArtwork = onRequestArtwork,
                            onArtworkLoadError = onArtworkLoadError,
                            onCancel = onCancelWrite,
                        )
                    }

                    is ActiveOverlay.WriteSuccess -> {
                        WriteAllDoneContent(
                            track = overlay.track,
                            artworkSource = artworkByHex[overlay.track.hexCode],
                            verifiedPage07Hex = overlay.verifiedPage07Hex,
                            initializedFullTag = overlay.initializedFullTag,
                            showTechnicalDetails = showTechnicalDetails,
                            onArtworkLoadError = onArtworkLoadError,
                            onDoneToHome = onDoneToHome,
                            onPickAnotherSong = onCancelWrite,
                        )
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun WriteReadyContent(
    track: VinylTrack,
    artworkSource: ArtworkSource?,
    nfcAvailability: NfcAvailability,
    isBusy: Boolean,
    error: ScanErrorState?,
    showTechnicalDetails: Boolean,
    onOpenNfcSettings: () -> Unit,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
    onCancel: () -> Unit,
) {
    LaunchedEffect(track.artworkCacheKey) {
        onRequestArtwork(track)
    }

    AlbumArtThumbnail(
        artworkSource = artworkSource,
        contentDescription = stringResource(
            R.string.album_art_description,
            track.songName,
            track.artist,
        ),
        size = 180.dp,
        cornerRadius = 24.dp,
        onRemoteLoadError = { onArtworkLoadError(track) },
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = track.songName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("write_modal_song_name"),
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("write_modal_artist"),
        )
        RarityPillBadge(
            rarity = track.rarity,
            showSparkle = track.rarity == Rarity.RARE || track.rarity == Rarity.EXCLUSIVE,
        )
        if (showTechnicalDetails) {
            Surface(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .testTag("write_modal_tech_payload"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "${stringResource(R.string.tech_page_07_label)} ${track.page07Hex} (${track.hexCode})",
                    style = HexPayloadTextStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }

    if (nfcAvailability != NfcAvailability.AVAILABLE) {
        NfcAvailabilityBanner(
            nfcAvailability = nfcAvailability,
            onOpenNfcSettings = onOpenNfcSettings,
        )
    } else {
        PulsingVinylNfcBadge(isBusy = isBusy)

        Text(
            text = if (isBusy) {
                stringResource(R.string.write_prompt_saving)
            } else {
                stringResource(R.string.write_prompt_hold_record)
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .testTag("write_prompt_text"),
        )
    }

    if (error != null) {
        KidFriendlyErrorCard(
            error = error,
            showTechnicalDetails = showTechnicalDetails,
        )
    }

    OutlinedButton(
        onClick = onCancel,
        enabled = !isBusy,
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("write_cancel_button"),
    ) {
        Text(
            text = stringResource(R.string.action_cancel),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PulsingVinylNfcBadge(isBusy: Boolean) {
    val extended = LocalVinylExtendedColors.current
    val pulse = rememberInfiniteTransition(label = "vinyl_nfc_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_scale",
    )
    val ringAlpha by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_alpha",
    )

    Box(
        modifier = Modifier.size(92.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!isBusy) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(ringScale)
                    .alpha(ringAlpha)
                    .clip(CircleShape)
                    .background(extended.tealAccent.copy(alpha = 0.50f)),
            )
        }

        Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WriteAllDoneContent(
    track: VinylTrack,
    artworkSource: ArtworkSource?,
    verifiedPage07Hex: String,
    initializedFullTag: Boolean,
    showTechnicalDetails: Boolean,
    onArtworkLoadError: (VinylTrack) -> Unit,
    onDoneToHome: () -> Unit,
    onPickAnotherSong: () -> Unit,
) {
    val extendedColors = LocalVinylExtendedColors.current
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { popped = true }
    val checkScale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "all_done_scale",
    )

    Box(
        modifier = Modifier
            .size(84.dp)
            .scale(checkScale)
            .clip(CircleShape)
            .background(extendedColors.verifiedContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = extendedColors.verifiedAccent,
            modifier = Modifier.size(54.dp),
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.write_all_done_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = extendedColors.verifiedAccent,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("write_all_done_title"),
        )
        Text(
            text = stringResource(R.string.write_all_done_subtitle, track.songName),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("write_all_done_subtitle"),
        )
    }

    AlbumArtThumbnail(
        artworkSource = artworkSource,
        contentDescription = stringResource(
            R.string.album_art_description,
            track.songName,
            track.artist,
        ),
        size = 136.dp,
        cornerRadius = 20.dp,
        onRemoteLoadError = { onArtworkLoadError(track) },
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        RarityPillBadge(
            rarity = track.rarity,
            showSparkle = track.rarity == Rarity.RARE || track.rarity == Rarity.EXCLUSIVE,
        )
    }

    if (showTechnicalDetails) {
        Surface(
            modifier = Modifier.testTag("write_done_tech_details"),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.tech_verified_page_07, verifiedPage07Hex),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (initializedFullTag) {
                    Text(
                        text = stringResource(R.string.tech_initialized_pages),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Button(
            onClick = onDoneToHome,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = extendedColors.verifiedAccent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .testTag("write_done_home_button"),
        ) {
            Text(
                text = stringResource(R.string.action_done),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        OutlinedButton(
            onClick = onPickAnotherSong,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("write_pick_another_song_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Album,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_pick_another_song),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
