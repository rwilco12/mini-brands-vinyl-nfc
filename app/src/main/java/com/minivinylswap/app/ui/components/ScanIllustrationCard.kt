package com.minivinylswap.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.minivinylswap.app.R
import com.minivinylswap.app.ui.theme.LocalVinylExtendedColors

/**
 * Friendly, bright custom Compose illustration card showing a cartoon smartphone
 * with a colorful mini vinyl record held against the back of it, paired with a
 * gentle animated pulse and a clear "Ready to Scan!" status pill.
 */
@Composable
fun ScanIllustrationCard(
    isNfcAvailable: Boolean,
    isBusy: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = LocalVinylExtendedColors.current
    val illustrationDesc = stringResource(R.string.home_illustration_description)

    val infiniteTransition = rememberInfiniteTransition(label = "scan_card_motion")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "nfc_wave_progress",
    )
    val recordBob by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "record_bob",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scan_home_illustration_card"),
        shape = RoundedCornerShape(26.dp),
        color = colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            colorScheme.surface,
                            colorScheme.primaryContainer.copy(alpha = 0.50f),
                        ),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.45f)
                    .semantics { contentDescription = illustrationDesc },
            ) {
                val w = size.width
                val h = size.height
                val minDim = minOf(w, h)

                // Soft decorative pastel halo behind phone & record
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            extended.tealAccent.copy(alpha = 0.22f),
                            colorScheme.primary.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.52f, h * 0.50f),
                        radius = minDim * 0.56f,
                    ),
                    radius = minDim * 0.56f,
                    center = Offset(w * 0.52f, h * 0.50f),
                )

                // Contactless NFC pulse rings radiating from the back of the phone
                val pulseOrigin = Offset(w * 0.46f, h * 0.46f)
                if (isNfcAvailable) {
                    val ring1Radius = minDim * (0.14f + 0.34f * pulseProgress)
                    val ring1Alpha = (1f - pulseProgress) * 0.50f
                    drawCircle(
                        color = extended.tealAccent.copy(alpha = ring1Alpha),
                        radius = ring1Radius,
                        center = pulseOrigin,
                        style = Stroke(width = minDim * 0.018f),
                    )

                    val phase2 = (pulseProgress + 0.5f) % 1f
                    val ring2Radius = minDim * (0.14f + 0.34f * phase2)
                    val ring2Alpha = (1f - phase2) * 0.45f
                    drawCircle(
                        color = colorScheme.primary.copy(alpha = ring2Alpha),
                        radius = ring2Radius,
                        center = pulseOrigin,
                        style = Stroke(width = minDim * 0.016f),
                    )
                }

                // Cartoon Smartphone (back side facing viewer, tilted slightly)
                val phoneW = minDim * 0.44f
                val phoneH = minDim * 0.76f
                val phoneLeft = w * 0.20f
                val phoneTop = (h - phoneH) * 0.52f
                val phonePivot = Offset(phoneLeft + phoneW / 2f, phoneTop + phoneH / 2f)

                rotate(degrees = -7f, pivot = phonePivot) {
                    // Soft drop shadow beneath phone
                    drawRoundRect(
                        color = colorScheme.primary.copy(alpha = 0.14f),
                        topLeft = Offset(phoneLeft + minDim * 0.02f, phoneTop + minDim * 0.03f),
                        size = Size(phoneW, phoneH),
                        cornerRadius = CornerRadius(minDim * 0.08f, minDim * 0.08f),
                    )

                    // Outer phone chassis
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(extended.phoneHighlight, extended.phoneBody),
                            start = Offset(phoneLeft, phoneTop),
                            end = Offset(phoneLeft + phoneW, phoneTop + phoneH),
                        ),
                        topLeft = Offset(phoneLeft, phoneTop),
                        size = Size(phoneW, phoneH),
                        cornerRadius = CornerRadius(minDim * 0.08f, minDim * 0.08f),
                    )

                    // Subtle glossy rim stroke
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(phoneLeft, phoneTop),
                        size = Size(phoneW, phoneH),
                        cornerRadius = CornerRadius(minDim * 0.08f, minDim * 0.08f),
                        style = Stroke(width = minDim * 0.01f),
                    )

                    // Camera bump in upper-left of phone back
                    val camW = phoneW * 0.34f
                    val camH = phoneH * 0.25f
                    val camLeft = phoneLeft + phoneW * 0.10f
                    val camTop = phoneTop + phoneH * 0.07f
                    drawRoundRect(
                        color = extended.phoneCamera,
                        topLeft = Offset(camLeft, camTop),
                        size = Size(camW, camH),
                        cornerRadius = CornerRadius(minDim * 0.04f, minDim * 0.04f),
                    )

                    // Two cute camera lenses + warm yellow flash dot
                    val lensR = camW * 0.24f
                    drawCircle(
                        color = extended.tealAccent.copy(alpha = 0.85f),
                        radius = lensR,
                        center = Offset(camLeft + camW * 0.50f, camTop + camH * 0.32f),
                    )
                    drawCircle(
                        color = extended.phoneCamera,
                        radius = lensR * 0.55f,
                        center = Offset(camLeft + camW * 0.50f, camTop + camH * 0.32f),
                    )
                    drawCircle(
                        color = colorScheme.primary.copy(alpha = 0.85f),
                        radius = lensR,
                        center = Offset(camLeft + camW * 0.50f, camTop + camH * 0.72f),
                    )
                    drawCircle(
                        color = extended.phoneCamera,
                        radius = lensR * 0.55f,
                        center = Offset(camLeft + camW * 0.50f, camTop + camH * 0.72f),
                    )
                    drawCircle(
                        color = extended.yellowAccent,
                        radius = lensR * 0.42f,
                        center = Offset(camLeft + camW * 1.24f, camTop + camH * 0.30f),
                    )

                    // Subtle NFC emblem in center-back of phone
                    val nfcCenter = Offset(phoneLeft + phoneW * 0.54f, phoneTop + phoneH * 0.54f)
                    for (i in 1..2) {
                        val arcR = minDim * (0.04f * i)
                        drawArc(
                            color = Color.White.copy(alpha = 0.35f),
                            startAngle = -45f,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = Offset(nfcCenter.x - arcR, nfcCenter.y - arcR),
                            size = Size(arcR * 2f, arcR * 2f),
                            style = Stroke(width = minDim * 0.012f, cap = StrokeCap.Round),
                        )
                    }
                }

                // Colorful Mini Vinyl Record gently hovering against the back of the phone
                val bobOffset = if (isNfcAvailable) recordBob * (minDim * 0.02f) else 0f
                val recordRadius = minDim * 0.29f
                val recordCenter = Offset(w * 0.65f, h * 0.48f + bobOffset)

                // Soft shadow under vinyl record
                drawCircle(
                    color = extended.vinylDisc.copy(alpha = 0.16f),
                    radius = recordRadius,
                    center = Offset(recordCenter.x + minDim * 0.015f, recordCenter.y + minDim * 0.03f),
                )

                // Main glossy vinyl disc
                drawCircle(
                    color = extended.vinylDisc,
                    radius = recordRadius,
                    center = recordCenter,
                )

                // Bright turquoise & purple vinyl light reflections
                drawArc(
                    color = extended.tealAccent.copy(alpha = 0.30f),
                    startAngle = 200f,
                    sweepAngle = 52f,
                    useCenter = true,
                    topLeft = Offset(recordCenter.x - recordRadius, recordCenter.y - recordRadius),
                    size = Size(recordRadius * 2f, recordRadius * 2f),
                )
                drawArc(
                    color = colorScheme.primary.copy(alpha = 0.32f),
                    startAngle = 20f,
                    sweepAngle = 52f,
                    useCenter = true,
                    topLeft = Offset(recordCenter.x - recordRadius, recordCenter.y - recordRadius),
                    size = Size(recordRadius * 2f, recordRadius * 2f),
                )

                // Concentric vinyl grooves
                for (factor in listOf(0.84f, 0.70f, 0.56f)) {
                    drawCircle(
                        color = extended.vinylGroove,
                        radius = recordRadius * factor,
                        center = recordCenter,
                        style = Stroke(width = minDim * 0.008f),
                    )
                }

                // Bright Sunny Yellow -> Warm Coral Center Label
                val labelRadius = recordRadius * 0.42f
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(extended.yellowAccent, extended.coralAccent),
                        start = Offset(recordCenter.x - labelRadius, recordCenter.y - labelRadius),
                        end = Offset(recordCenter.x + labelRadius, recordCenter.y + labelRadius),
                    ),
                    radius = labelRadius,
                    center = recordCenter,
                )

                // Inner crisp ring on label
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = labelRadius * 0.78f,
                    center = recordCenter,
                    style = Stroke(width = minDim * 0.007f),
                )

                // Center spindle hole
                drawCircle(
                    color = colorScheme.surface,
                    radius = recordRadius * 0.11f,
                    center = recordCenter,
                )

                // Playful floating sparkles & music note accents
                drawSparkle(
                    center = Offset(w * 0.85f, h * 0.22f),
                    radius = minDim * 0.045f,
                    color = extended.yellowAccent,
                )
                drawSparkle(
                    center = Offset(w * 0.15f, h * 0.22f),
                    radius = minDim * 0.036f,
                    color = extended.coralAccent,
                )
                drawSparkle(
                    center = Offset(w * 0.86f, h * 0.78f),
                    radius = minDim * 0.034f,
                    color = extended.tealAccent,
                )
                drawCircle(
                    color = colorScheme.primary.copy(alpha = 0.75f),
                    radius = minDim * 0.016f,
                    center = Offset(w * 0.54f, h * 0.14f),
                )
                drawCircle(
                    color = extended.coralAccent.copy(alpha = 0.85f),
                    radius = minDim * 0.018f,
                    center = Offset(w * 0.12f, h * 0.76f),
                )
                drawCircle(
                    color = extended.yellowAccent,
                    radius = minDim * 0.014f,
                    center = Offset(w * 0.76f, h * 0.85f),
                )
            }

            // Clear status pill label ("Ready to Scan!" or "Checking your record...")
            Surface(
                shape = CircleShape,
                color = if (isBusy) {
                    colorScheme.primaryContainer
                } else if (isNfcAvailable) {
                    extended.verifiedContainer
                } else {
                    colorScheme.surfaceContainerHigh
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isBusy) {
                        colorScheme.primary.copy(alpha = 0.35f)
                    } else if (isNfcAvailable) {
                        extended.verifiedAccent.copy(alpha = 0.35f)
                    } else {
                        colorScheme.outlineVariant
                    },
                ),
                modifier = Modifier.testTag("ready_to_scan_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.2.dp,
                            color = colorScheme.primary,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isNfcAvailable) {
                                        extended.verifiedAccent
                                    } else {
                                        colorScheme.onSurfaceVariant
                                    },
                                ),
                        )
                    }
                    Text(
                        text = if (isBusy) {
                            stringResource(R.string.home_reading_record)
                        } else {
                            stringResource(R.string.home_ready_to_scan)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isBusy) {
                            colorScheme.onPrimaryContainer
                        } else if (isNfcAvailable) {
                            extended.verifiedAccent
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}
