package com.minivinylswap.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.minivinylswap.app.R
import com.minivinylswap.app.data.ArtworkSource
import com.minivinylswap.app.data.Rarity
import com.minivinylswap.app.nfc.NfcErrorReason
import com.minivinylswap.app.ui.NfcAvailability
import com.minivinylswap.app.ui.ScanErrorState
import com.minivinylswap.app.ui.theme.HexBadgeTextStyle
import com.minivinylswap.app.ui.theme.JetBrainsMonoFontFamily
import com.minivinylswap.app.ui.theme.LocalVinylExtendedColors

@Composable
fun AlbumArtThumbnail(
    artworkSource: ArtworkSource?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp? = null,
    cornerRadius: Dp = 16.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    showBorder: Boolean = true,
    onRemoteLoadError: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val placeholderPainter = painterResource(id = R.drawable.ic_vinyl_placeholder)
    val sizeModifier = if (size != null) {
        modifier.size(size)
    } else {
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    }

    Surface(
        modifier = sizeModifier,
        shape = shape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = if (showBorder) {
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            )
        } else {
            null
        },
    ) {
        when (artworkSource) {
            is ArtworkSource.LocalDrawable -> {
                val request = remember(artworkSource.resId) {
                    ImageRequest.Builder(context)
                        .data(artworkSource.resId)
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    placeholder = placeholderPainter,
                    error = placeholderPainter,
                    fallback = placeholderPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                )
            }

            is ArtworkSource.RemoteUrl -> {
                val request = remember(artworkSource.url, artworkSource.cacheKey) {
                    ImageRequest.Builder(context)
                        .data(artworkSource.url)
                        .diskCacheKey(artworkSource.cacheKey)
                        .memoryCacheKey(artworkSource.cacheKey)
                        .crossfade(true)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    placeholder = placeholderPainter,
                    error = placeholderPainter,
                    fallback = placeholderPainter,
                    contentScale = ContentScale.Crop,
                    onError = { onRemoteLoadError?.invoke() },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                )
            }

            null -> {
                Image(
                    painter = placeholderPainter,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                )
            }
        }
    }
}

@Composable
fun RarityPillBadge(
    rarity: Rarity,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showSparkle: Boolean = false,
) {
    val extended = LocalVinylExtendedColors.current
    val (bgColor, textColor, labelRes) = when (rarity) {
        Rarity.COMMON -> Triple(
            extended.rarityCommonBg,
            extended.rarityCommonText,
            R.string.rarity_common,
        )

        Rarity.UNCOMMON -> Triple(
            extended.rarityUncommonBg,
            extended.rarityUncommonText,
            R.string.rarity_uncommon,
        )

        Rarity.RARE -> Triple(
            extended.rarityRareBg,
            extended.rarityRareText,
            R.string.rarity_rare,
        )

        Rarity.EXCLUSIVE -> Triple(
            extended.rarityExclusiveBg,
            extended.rarityExclusiveText,
            R.string.rarity_exclusive,
        )
    }

    Surface(
        modifier = modifier.testTag("rarity_badge_${rarity.name.lowercase()}"),
        shape = CircleShape,
        color = bgColor,
        shadowElevation = if (compact) 2.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 12.dp,
                vertical = if (compact) 3.dp else 5.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (showSparkle && (rarity == Rarity.RARE || rarity == Rarity.EXCLUSIVE)) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                )
            }
            Text(
                text = stringResource(labelRes),
                style = if (compact) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.labelMedium
                },
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun HexCodeBadge(
    hexCode: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.90f),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = hexCode.uppercase(),
                style = HexBadgeTextStyle,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
fun AdvancedModeWarningBanner(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("advanced_mode_warning_banner"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.advanced_mode_banner),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Soft, friendly rounded amber/coral info pill for NFC unavailable or turned off states.
 * Supports a slim single-line [compact] variant for the Song Picker screen so it never
 * crowds the album grid.
 */
@Composable
fun NfcAvailabilityBanner(
    nfcAvailability: NfcAvailability,
    onOpenNfcSettings: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val extended = LocalVinylExtendedColors.current

    when (nfcAvailability) {
        NfcAvailability.AVAILABLE -> Unit

        NfcAvailability.DISABLED -> {
            if (compact) {
                Surface(
                    modifier = modifier
                        .fillMaxWidth()
                        .testTag("nfc_disabled_banner"),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f)),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Nfc,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.nfc_disabled_compact),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalButton(
                            onClick = onOpenNfcSettings,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                            ),
                            modifier = Modifier.testTag("turn_on_nfc_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_turn_on_short),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = modifier
                        .fillMaxWidth()
                        .testTag("nfc_disabled_banner"),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Nfc,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.nfc_disabled_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                text = stringResource(R.string.nfc_disabled_message),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
                            )
                        }
                        Button(
                            onClick = onOpenNfcSettings,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("turn_on_nfc_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_turn_on_nfc),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        NfcAvailability.UNSUPPORTED -> {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("nfc_unsupported_banner"),
                shape = CircleShape,
                color = extended.coralContainer,
                border = BorderStroke(1.dp, extended.coralAccent.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = if (compact) 8.dp else 10.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = extended.onCoralContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.nfc_unavailable_compact),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = extended.onCoralContainer,
                        maxLines = if (compact) 1 else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun KidFriendlyErrorCard(
    error: ScanErrorState,
    showTechnicalDetails: Boolean,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val extended = LocalVinylExtendedColors.current
    val message = when (error.reason) {
        NfcErrorReason.TAG_LOST -> stringResource(R.string.error_kid_tag_lost)
        NfcErrorReason.NOT_PREFORMATTED -> stringResource(R.string.error_kid_not_preformatted)
        NfcErrorReason.IO_ERROR -> stringResource(R.string.error_kid_locked)
        NfcErrorReason.NOT_MIFARE_ULTRALIGHT -> stringResource(R.string.error_kid_wrong_tag_type)
        NfcErrorReason.VERIFICATION_FAILED -> stringResource(R.string.error_kid_verify_failed)
        NfcErrorReason.UNEXPECTED -> stringResource(R.string.error_kid_unexpected)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kid_friendly_error_card"),
        shape = RoundedCornerShape(20.dp),
        color = extended.coralContainer,
        border = BorderStroke(1.dp, extended.coralAccent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = extended.onCoralContainer,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = extended.onCoralContainer,
                )
                if (showTechnicalDetails) {
                    val techLine = buildString {
                        append(error.reason.name)
                        if (!error.technicalDetail.isNullOrBlank()) {
                            append(" • ")
                            append(error.technicalDetail)
                        }
                    }
                    Text(
                        text = techLine,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.onCoralContainer.copy(alpha = 0.8f),
                        modifier = Modifier.testTag("error_technical_detail"),
                    )
                }
            }
            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_error_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_dismiss),
                        tint = extended.onCoralContainer,
                    )
                }
            }
        }
    }
}
