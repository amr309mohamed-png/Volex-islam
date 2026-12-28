package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CalculationMethod
import com.example.data.PrayerKey
import com.example.data.PrayerTimesCalculator
import com.example.data.VolexStrings
import com.example.data.formatLocalizedDigits
import com.example.ui.PrayerClockState
import com.example.ui.VolexUiState
import com.example.ui.components.OasisOrnamentalDivider
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.components.oasisBotanicalFrame
import com.example.ui.theme.Brand800
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalVolexColors
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

@Composable
fun PrayerScreen(
    state: VolexUiState,
    prayerClockFlow: StateFlow<PrayerClockState>,
    onUseLocation: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onOpenAdhanSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = state.language
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onUseLocation() else onLocationPermissionDenied()
    }

    val requestLocationClick = {
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse) {
            onUseLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            ) {
                SectionEyebrow(text = VolexStrings.prayerEyebrow(lang))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = VolexStrings.prayerTitle(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        item {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxWidth(),
            ) {
                if (maxWidth >= 760.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        NextPrayerHeroCard(
                            state = state,
                            prayerClockFlow = prayerClockFlow,
                            onLocateClick = requestLocationClick,
                            onSelectMethod = onSelectMethod,
                            onOpenAdhanSettings = onOpenAdhanSettings,
                            modifier = Modifier.weight(0.46f),
                        )
                        PrayerScheduleGrid(
                            lang = state.language,
                            prayerClockFlow = prayerClockFlow,
                            columns = 3,
                            modifier = Modifier.weight(0.54f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        NextPrayerHeroCard(
                            state = state,
                            prayerClockFlow = prayerClockFlow,
                            onLocateClick = requestLocationClick,
                            onSelectMethod = onSelectMethod,
                            onOpenAdhanSettings = onOpenAdhanSettings,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OasisOrnamentalDivider(modifier = Modifier.padding(horizontal = 24.dp))
                        PrayerScheduleGrid(
                            lang = state.language,
                            prayerClockFlow = prayerClockFlow,
                            columns = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun NextPrayerHeroCard(
    state: VolexUiState,
    prayerClockFlow: StateFlow<PrayerClockState>,
    onLocateClick: () -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onOpenAdhanSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = state.language
    val volexColors = LocalVolexColors.current
    var methodMenuExpanded by remember { mutableStateOf(false) }

    val loc = state.location
    val locationLabel = when {
        state.isLocating -> VolexStrings.locLocating(lang)
        loc.isDefault -> VolexStrings.locDefault(lang)
        else -> {
            val city = if (lang.isArabic) loc.cityAr else loc.cityEn
            city.ifBlank {
                val latStr = formatLocalizedDigits(String.format(Locale.US, "%.2f", loc.latitude), lang)
                val lngStr = formatLocalizedDigits(String.format(Locale.US, "%.2f", loc.longitude), lang)
                "${VolexStrings.locCurrent(lang)} ($latStr, $lngStr)"
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = volexColors.heroMid,
        border = BorderStroke(1.2.dp, Gold400.copy(alpha = 0.34f)),
        modifier = modifier.testTag("prayer_hero_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val bgBrush = Brush.verticalGradient(
                        colors = listOf(volexColors.heroDeep, volexColors.heroMid, Brand800),
                    )
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(Gold500.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.width.coerceAtLeast(1f) * 0.6f,
                    )
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        drawRect(brush = glowBrush)
                    }
                }
                .islamicGeometricPattern(volexColors.patternOnDark, tileSizeDp = 72.dp)
                .oasisBotanicalFrame(archColor = Gold300.copy(alpha = 0.28f))
                .padding(22.dp),
        ) {
            NextPrayerCountdownBlock(
                lang = lang,
                prayerClockFlow = prayerClockFlow,
            )

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Gold400.copy(alpha = 0.20f))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = stringResource(R.string.cd_location_pin),
                        tint = Gold300,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = locationLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onLocateClick,
                        enabled = !state.isLocating,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold600,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("prayer_locate_button"),
                    ) {
                        if (state.isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = stringResource(R.string.cd_use_location),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = VolexStrings.prayerLocate(lang),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { methodMenuExpanded = true },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Gold400.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("prayer_method_selector"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = VolexStrings.prayerMethod(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.68f),
                                    )
                                    Text(
                                        text = state.activeCalculationMethod.localizedName(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Gold300,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = methodMenuExpanded,
                            onDismissRequest = { methodMenuExpanded = false },
                        ) {
                            CalculationMethod.entries.forEach { method ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = method.localizedName(lang),
                                            fontWeight = if (method == state.activeCalculationMethod) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    onClick = {
                                        methodMenuExpanded = false
                                        onSelectMethod(method)
                                    },
                                    modifier = Modifier.testTag("prayer_method_${method.id}"),
                                )
                            }
                        }
                    }

                    // Quick Adhan Alarm Settings Row
                    val alarmActive = state.adhanAlarmSettings.enabled
                    Surface(
                        onClick = onOpenAdhanSettings,
                        shape = RoundedCornerShape(16.dp),
                        color = if (alarmActive) Gold500.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            if (alarmActive) Gold400.copy(alpha = 0.55f) else Gold400.copy(alpha = 0.22f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("prayer_adhan_settings_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (alarmActive) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                contentDescription = stringResource(R.string.cd_adhan_alarm_icon),
                                tint = if (alarmActive) Gold300 else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = VolexStrings.adhanSectionTitle(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                                Text(
                                    text = VolexStrings.adhanActiveSummary(state.adhanAlarmSettings, lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (alarmActive) Gold300 else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = Gold300,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }

@Composable
private fun NextPrayerCountdownBlock(
    lang: AppLanguage,
    prayerClockFlow: StateFlow<PrayerClockState>,
) {
    val clock by prayerClockFlow.collectAsStateWithLifecycle()
    val next = clock.nextPrayer
    val progress by animateFloatAsState(
        targetValue = next?.progressFraction ?: 0f,
        animationSpec = tween(500),
        label = "nextPrayerProgress",
    )

    SectionEyebrow(text = VolexStrings.nextPrayer(lang), onDark = true)
    Spacer(modifier = Modifier.height(6.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        val nextTitle = if (next != null) {
            val base = VolexStrings.prayerName(next.key, lang)
            if (next.isTomorrow) "$base (${VolexStrings.prayerTomorrow(lang)})" else base
        } else {
            "—"
        }
        Text(
            text = nextTitle,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = PrayerTimesCalculator.formatPrayerTime(next?.targetHour, lang),
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = Gold300,
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
        text = VolexStrings.prayerRemaining(lang),
        style = MaterialTheme.typography.labelMedium,
        color = Color.White.copy(alpha = 0.68f),
    )
    Spacer(modifier = Modifier.height(4.dp))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = next?.let {
                PrayerTimesCalculator.formatCountdown(it.remainingSeconds, lang)
            } ?: "--:--:--",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 44.sp,
            lineHeight = 50.sp,
            letterSpacing = (-1.2).sp,
            color = Color.White,
            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            modifier = Modifier.testTag("prayer_countdown_text"),
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape),
        color = Gold400,
        trackColor = Color.White.copy(alpha = 0.16f),
        strokeCap = StrokeCap.Round,
    )
}

@Composable
private fun PrayerScheduleGrid(
    lang: AppLanguage,
    prayerClockFlow: StateFlow<PrayerClockState>,
    columns: Int,
    modifier: Modifier = Modifier,
) {
    val clock by prayerClockFlow.collectAsStateWithLifecycle()
    val rows = remember(columns) { PrayerKey.entries.chunked(columns) }
    val next = clock.nextPrayer

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowKeys.forEach { key ->
                    val timeHour = clock.todayPrayers[key]
                    val isNext = next != null && !next.isTomorrow && next.key == key
                    val isPassed = when {
                        next == null -> false
                        next.isTomorrow -> true
                        isNext -> false
                        else -> (timeHour ?: 0.0) < clock.currentZonedHour
                    }
                    PrayerTimeTile(
                        key = key,
                        timeHour = timeHour,
                        isNext = isNext,
                        isPassed = isPassed,
                        lang = lang,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - rowKeys.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PrayerTimeTile(
    key: PrayerKey,
    timeHour: Double?,
    isNext: Boolean,
    isPassed: Boolean,
    lang: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val volexColors = LocalVolexColors.current
    val icon = prayerIconFor(key)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isNext) volexColors.goldSoftContainer else volexColors.parchmentSurface,
        border = BorderStroke(
            width = if (isNext) 2.dp else 1.2.dp,
            color = if (isNext) Gold500.copy(alpha = 0.65f) else volexColors.cardBorder,
        ),
        modifier = modifier.testTag("prayer_tile_${key.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .oasisBotanicalFrame(
                    archColor = if (isNext) Gold500.copy(alpha = 0.42f) else volexColors.mihrabGoldStroke.copy(alpha = 0.4f),
                    palmColor = volexColors.palmSilhouette,
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isNext) Gold500 else volexColors.emeraldSoftContainer,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isNext) Color.White else volexColors.emeraldOnSoftContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }

                if (isNext) {
                    Surface(
                        shape = CircleShape,
                        color = Gold600,
                    ) {
                        Text(
                            text = VolexStrings.prayerUpcoming(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = VolexStrings.prayerName(key, lang),
                style = MaterialTheme.typography.titleSmall,
                color = if (isPassed) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = PrayerTimesCalculator.formatPrayerTime(timeHour, lang),
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.ExtraBold,
                color = when {
                    isNext -> volexColors.goldOnSoftContainer
                    isPassed -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

private fun prayerIconFor(key: PrayerKey): ImageVector = when (key) {
    PrayerKey.FAJR -> Icons.Rounded.WbTwilight
    PrayerKey.SUNRISE -> Icons.Rounded.LightMode
    PrayerKey.DHUHR -> Icons.Rounded.WbSunny
    PrayerKey.ASR -> Icons.Rounded.WbSunny
    PrayerKey.MAGHRIB -> Icons.Rounded.WbTwilight
    PrayerKey.ISHA -> Icons.Rounded.Bedtime
}
