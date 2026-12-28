package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AdhkarPeriod
import com.example.data.AppLanguage
import com.example.data.DhikrItem
import com.example.data.IslamicContent
import com.example.data.VolexStrings
import com.example.data.formatLocalizedDigits
import com.example.ui.VolexUiState
import com.example.ui.components.OasisOrnamentalDivider
import com.example.ui.components.OasisSectionBanner
import com.example.ui.components.oasisBotanicalFrame
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Brand950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.LocalVolexColors
import kotlinx.coroutines.delay

@Composable
fun AdhkarScreen(
    state: VolexUiState,
    onSelectPeriod: (AdhkarPeriod) -> Unit,
    onIncrementDhikr: (String) -> Boolean,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = state.language
    val volexColors = LocalVolexColors.current
    val items = remember(state.adhkarPeriod) { IslamicContent.adhkarFor(state.adhkarPeriod) }
    val counts = state.currentAdhkarCounts
    val completedCount = items.count { (counts[it.id] ?: 0) >= it.count }
    val progressFraction by animateFloatAsState(
        targetValue = if (items.isNotEmpty()) completedCount.toFloat() / items.size else 0f,
        animationSpec = tween(400),
        label = "adhkarProgress",
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Morning Sunlit Oasis / Evening Twilight Oasis Header Banner
                OasisSectionBanner(
                    eyebrow = VolexStrings.adhkarEyebrow(lang),
                    title = VolexStrings.adhkarTitle(lang),
                    isSunlitMood = state.adhkarPeriod == AdhkarPeriod.MORNING,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Gold400.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AdhkarPeriodButton(
                                label = VolexStrings.adhkarMorning(lang),
                                icon = Icons.Rounded.WbSunny,
                                selected = state.adhkarPeriod == AdhkarPeriod.MORNING,
                                onClick = { onSelectPeriod(AdhkarPeriod.MORNING) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("adhkar_tab_morning"),
                            )
                            AdhkarPeriodButton(
                                label = VolexStrings.adhkarEvening(lang),
                                icon = Icons.Rounded.NightsStay,
                                selected = state.adhkarPeriod == AdhkarPeriod.EVENING,
                                onClick = { onSelectPeriod(AdhkarPeriod.EVENING) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("adhkar_tab_evening"),
                            )
                        }
                    }
                }

                // Oasis Progress Capsule + Reset
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, volexColors.cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = VolexStrings.adhkarProgress(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape),
                            color = volexColors.goldAccent,
                            trackColor = volexColors.trackCounterRing,
                            strokeCap = StrokeCap.Round,
                        )
                        Text(
                            text = "${formatLocalizedDigits(completedCount, lang)} / ${formatLocalizedDigits(items.size, lang)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            onClick = onReset,
                            shape = CircleShape,
                            color = volexColors.emeraldSoftContainer,
                            border = BorderStroke(1.dp, volexColors.cardBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("adhkar_reset_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.cd_reset_adhkar),
                                    tint = volexColors.emeraldOnSoftContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = VolexStrings.adhkarReset(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = volexColors.emeraldOnSoftContainer,
                                )
                            }
                        }
                    }
                }
            }
        }

        items(
            items = items,
            key = { "${state.adhkarPeriod.name}_${it.id}" },
        ) { item ->
            val done = (counts[item.id] ?: 0).coerceAtMost(item.count)
            DhikrCard(
                item = item,
                done = done,
                lang = lang,
                hapticsEnabled = state.hapticsEnabled,
                onTap = { onIncrementDhikr(item.id) },
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AdhkarPeriodButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Gold500 else Color.Transparent,
        label = "adhkarTabBg",
    )
    val content by animateColorAsState(
        targetValue = if (selected) Brand950 else Color.White.copy(alpha = 0.85f),
        label = "adhkarTabContent",
    )
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = content,
        )
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    done: Int,
    lang: AppLanguage,
    hapticsEnabled: Boolean,
    onTap: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val volexColors = LocalVolexColors.current
    val haptic = LocalHapticFeedback.current
    val isComplete = done >= item.count
    val remaining = (item.count - done).coerceAtLeast(0)

    var bumped by remember { mutableStateOf(false) }
    LaunchedEffect(bumped) {
        if (bumped) {
            delay(140L)
            bumped = false
        }
    }

    val ringScale by animateFloatAsState(
        targetValue = if (bumped) 1.09f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 450f),
        label = "dhikrBump",
    )
    val sweepFraction by animateFloatAsState(
        targetValue = done.toFloat() / item.count.toFloat(),
        animationSpec = tween(320),
        label = "dhikrRingSweep",
    )
    val cardBg by animateColorAsState(
        targetValue = if (isComplete) volexColors.dhikrDoneBackground else volexColors.parchmentSurface,
        label = "dhikrCardBg",
    )

    val triggerTap = {
        if (!isComplete) {
            bumped = true
            val completedNow = onTap()
            if (hapticsEnabled) {
                haptic.performHapticFeedback(
                    if (completedNow) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
                )
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isComplete) volexColors.doneCounterRing.copy(alpha = 0.48f) else volexColors.cardBorder,
        ),
        modifier = modifier.testTag("dhikr_card_${item.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .oasisBotanicalFrame(
                    archColor = if (isComplete) {
                        volexColors.doneCounterRing.copy(alpha = 0.30f)
                    } else {
                        volexColors.mihrabGoldStroke.copy(alpha = 0.45f)
                    },
                    palmColor = volexColors.palmSilhouette,
                )
                .clickable(
                    enabled = !isComplete,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = triggerTap,
                )
                .padding(20.dp),
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.ar,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 44.sp,
                    color = if (isComplete) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!lang.isArabic) {
                Spacer(modifier = Modifier.height(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = item.en,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OasisOrnamentalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                ) {
                    Text(
                        text = IslamicContent.timesLabel(item.count, lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = volexColors.emeraldOnSoftContainer,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (lang.isArabic) item.srcAr else item.srcEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                val cdText = "${VolexStrings.adhkarTapRemaining(lang)}: $remaining"
                Box(
                    modifier = Modifier
                        .scale(ringScale)
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(
                            if (isComplete) volexColors.emeraldSoftContainer else volexColors.goldSoftContainer,
                        )
                        .semantics { contentDescription = cdText }
                        .clickable(
                            enabled = !isComplete,
                            onClick = triggerTap,
                        )
                        .testTag("dhikr_counter_${item.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    val trackColor = volexColors.trackCounterRing
                    val activeColor = if (isComplete) volexColors.doneCounterRing else volexColors.activeCounterRing
                    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                        val stroke = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(color = trackColor, style = stroke)
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = 360f * sweepFraction,
                            useCenter = false,
                            style = stroke,
                        )
                    }
                    if (isComplete) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.cd_dhikr_done),
                            tint = volexColors.doneCounterRing,
                            modifier = Modifier.size(28.dp),
                        )
                    } else {
                        Text(
                            text = formatLocalizedDigits(remaining, lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}
