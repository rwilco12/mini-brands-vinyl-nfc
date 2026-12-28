package com.minivinylswap.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.minivinylswap.app.BuildConfig
import com.minivinylswap.app.R
import kotlinx.coroutines.launch

private const val PARENT_HOLD_DURATION_MS = 3000

/**
 * Small top-bar gear icon that opens Parent / Advanced Settings only after a
 * continuous 3-second press-and-hold. Normal taps do not open the menu.
 */
@Composable
fun ParentHoldGearButton(
    onHoldCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holdProgress = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val ringColor = MaterialTheme.colorScheme.primary
    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
    val description = stringResource(R.string.parent_settings_icon_description)

    Box(
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = description }
            .pointerInput(onHoldCompleted) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    val holdJob = coroutineScope.launch {
                        holdProgress.snapTo(0f)
                        holdProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = PARENT_HOLD_DURATION_MS,
                                easing = LinearEasing,
                            ),
                        )
                        if (holdProgress.value >= 0.99f) {
                            onHoldCompleted()
                            holdProgress.snapTo(0f)
                        }
                    }
                    waitForUpOrCancellation()
                    if (holdJob.isActive) {
                        holdJob.cancel()
                        coroutineScope.launch {
                            holdProgress.animateTo(0f, animationSpec = tween(150))
                        }
                    }
                }
            }
            .testTag("parent_settings_hold_button"),
        contentAlignment = Alignment.Center,
    ) {
        if (holdProgress.value > 0.01f) {
            Canvas(modifier = Modifier.size(38.dp)) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * holdProgress.value,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = null,
            tint = if (holdProgress.value > 0.01f) ringColor else iconColor,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun ParentSettingsDialog(
    onlyPreformatted: Boolean,
    showTechnicalDetails: Boolean,
    onOnlyPreformattedChange: (Boolean) -> Unit,
    onShowTechnicalDetailsChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("parent_settings_dialog"),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.parent_settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.parent_settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // Preformatted safety checkbox (checked by default)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(
                            role = Role.Checkbox,
                            onClick = { onOnlyPreformattedChange(!onlyPreformatted) },
                        )
                        .padding(vertical = 4.dp)
                        .testTag("only_preformatted_checkbox_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Checkbox(
                        checked = onlyPreformatted,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("only_preformatted_checkbox"),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.parent_only_preformatted_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.parent_only_preformatted_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                AnimatedVisibility(visible = !onlyPreformatted) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_blank_tag_warning"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.parent_blank_tag_warning),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                // Show hex codes & tag details toggle (unchecked by default)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(
                            role = Role.Switch,
                            onClick = { onShowTechnicalDetailsChange(!showTechnicalDetails) },
                        )
                        .padding(vertical = 4.dp)
                        .testTag("show_tech_details_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.parent_show_tech_details_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.parent_show_tech_details_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = showTechnicalDetails,
                        onCheckedChange = null,
                        modifier = Modifier.testTag("show_tech_details_switch"),
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Text(
                    text = stringResource(R.string.app_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("parent_settings_disclaimer"),
                )

                Text(
                    text = stringResource(
                        R.string.parent_settings_version_format,
                        BuildConfig.VERSION_NAME,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_settings_version_text"),
                )

                Button(
                    onClick = onDismiss,
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("parent_settings_done_button"),
                ) {
                    Text(text = stringResource(R.string.action_done))
                }
            }
        }
    }
}
