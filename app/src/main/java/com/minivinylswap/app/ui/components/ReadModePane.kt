package com.minivinylswap.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.minivinylswap.app.data.VinylTrack
import com.minivinylswap.app.nfc.VinylReadResult
import com.minivinylswap.app.ui.theme.JetBrainsMonoFontFamily
import com.minivinylswap.app.ui.theme.LocalVinylExtendedColors

/**
 * Clean "What's on this record?" modal shown automatically when a Mini Brands
 * Vinyl tag is scanned from the Home screen. Highlights Rare and Exclusive
 * records with a gold/pink border and sparkle accents.
 */
@Composable
fun ReadResultModal(
    result: VinylReadResult.Success,
    artworkSource: ArtworkSource?,
    showTechnicalDetails: Boolean,
    onRequestArtwork: (VinylTrack) -> Unit,
    onArtworkLoadError: (VinylTrack) -> Unit,
    onPickNewSong: () -> Unit,
    onDone: () -> Unit,
) {
    val extended = LocalVinylExtendedColors.current
    val track = result.matchedTrack

    LaunchedEffect(track?.hexCode) {
        if (track != null) {
            onRequestArtwork(track)
        }
    }

    val isSpecialRarity = track?.rarity == Rarity.RARE || track?.rarity == Rarity.EXCLUSIVE
    val specialAccentColor = when (track?.rarity) {
        Rarity.RARE -> extended.rarityRareBg
        Rarity.EXCLUSIVE -> extended.rarityExclusiveBg
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Dialog(
        onDismissRequest = onDone,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("read_result_modal"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(
                width = if (isSpecialRarity) 2.5.dp else 1.dp,
                color = specialAccentColor,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isSpecialRarity) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = specialAccentColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.read_modal_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSpecialRarity) {
                            if (track?.rarity == Rarity.EXCLUSIVE) {
                                extended.rarityExclusiveBg
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        textAlign = TextAlign.Center,
                    )
                    if (isSpecialRarity) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = specialAccentColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = if (isSpecialRarity) {
                        BorderStroke(3.dp, specialAccentColor.copy(alpha = 0.85f))
                    } else {
                        null
                    },
                ) {
                    Box(modifier = Modifier.padding(if (isSpecialRarity) 3.dp else 0.dp)) {
                        AlbumArtThumbnail(
                            artworkSource = artworkSource,
                            contentDescription = if (track != null) {
                                stringResource(
                                    R.string.album_art_description,
                                    track.songName,
                                    track.artist,
                                )
                            } else {
                                stringResource(R.string.album_art_placeholder_description)
                            },
                            size = 188.dp,
                            cornerRadius = 22.dp,
                            showBorder = !isSpecialRarity,
                            onRemoteLoadError = track?.let { t -> { onArtworkLoadError(t) } },
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (track != null) {
                        Text(
                            text = track.songName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("read_modal_song_name"),
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("read_modal_artist"),
                        )
                        RarityPillBadge(
                            rarity = track.rarity,
                            showSparkle = isSpecialRarity,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    } else {
                        val unknownLabel = if (showTechnicalDetails) {
                            stringResource(R.string.read_unknown_record_with_hex, result.page07Hex)
                        } else {
                            stringResource(R.string.read_unknown_record)
                        }
                        Text(
                            text = unknownLabel,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("read_modal_unknown"),
                        )
                    }
                }

                if (showTechnicalDetails) {
                    ReadTechnicalDetailsBox(result = result)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onPickNewSong,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("read_pick_new_song_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_change_this_song),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    OutlinedButton(
                        onClick = onDone,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("read_done_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_scan_another),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadTechnicalDetailsBox(result: VinylReadResult.Success) {
    val extendedColors = LocalVinylExtendedColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("read_technical_details_box"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (result.isPreformattedHeader) {
                        Icons.Rounded.Verified
                    } else {
                        Icons.Rounded.WarningAmber
                    },
                    contentDescription = null,
                    tint = if (result.isPreformattedHeader) {
                        extendedColors.verifiedAccent
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (result.isPreformattedHeader) {
                        stringResource(R.string.tech_header_valid)
                    } else {
                        stringResource(R.string.tech_header_invalid)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${stringResource(R.string.tech_page_07_label)} ${result.page07Hex}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (result.matchedTrack != null) {
                    Text(
                        text = "${stringResource(R.string.tech_code_label)} ${result.matchedTrack.hexCode}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (result.headerPagesHex.size == 4) {
                Text(
                    text = "${stringResource(R.string.tech_header_pages_label)} ${result.headerPagesHex.joinToString(" ")}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (result.tagUid.isNotEmpty()) {
                Text(
                    text = "${stringResource(R.string.tech_tag_uid_label)} ${result.tagUid}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
