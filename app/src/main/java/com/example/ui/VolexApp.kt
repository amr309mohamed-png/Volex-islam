package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.VolexStrings
import com.example.ui.components.ActiveAdhanBanner
import com.example.ui.components.AppSettingsSheet
import com.example.ui.components.OasisCanvasBackground
import com.example.ui.components.VolexLogoMark
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.theme.Brand950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalVolexColors
import com.example.ui.theme.VolexIslamTheme

private data class NavItemSpec(
    val destination: VolexDestination,
    val label: (AppLanguage) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

private val NAV_ITEMS = listOf(
    NavItemSpec(
        destination = VolexDestination.HOME,
        label = VolexStrings::navHome,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        tag = "nav_home",
    ),
    NavItemSpec(
        destination = VolexDestination.QURAN,
        label = VolexStrings::navQuran,
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        tag = "nav_quran",
    ),
    NavItemSpec(
        destination = VolexDestination.ADHKAR,
        label = VolexStrings::navAdhkar,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        tag = "nav_adhkar",
    ),
    NavItemSpec(
        destination = VolexDestination.PRAYER,
        label = VolexStrings::navPrayer,
        selectedIcon = Icons.Rounded.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
        tag = "nav_prayer",
    ),
)

@Composable
fun VolexApp(viewModel: VolexViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var scrollSettingsToAdhan by remember { mutableStateOf(false) }

    val view = LocalView.current
    DisposableEffect(view, state.keepScreenOn) {
        view.keepScreenOn = state.keepScreenOn
        onDispose {
            view.keepScreenOn = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val isDarkTheme = when (state.themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    VolexIslamTheme(
        isArabic = state.language.isArabic,
        darkTheme = isDarkTheme,
    ) {
        val volexColors = LocalVolexColors.current
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    VolexTopBar(
                        language = state.language,
                        isAlarmActive = state.adhanAlarmSettings.enabled,
                        onLogoClick = { viewModel.selectDestination(VolexDestination.HOME) },
                        onOpenSettings = {
                            scrollSettingsToAdhan = false
                            showSettingsSheet = true
                        },
                        onToggleLanguage = viewModel::toggleLanguage,
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = volexColors.cardBorder,
                            )
                            NavigationBar(
                                containerColor = volexColors.navBarSurface,
                                tonalElevation = 0.dp,
                            ) {
                                NAV_ITEMS.forEach { item ->
                                    val selected = state.selectedDestination == item.destination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectDestination(item.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label(state.language),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label(state.language),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.testTag(item.tag),
                                    )
                                }
                            }
                        }
                    }
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = CircleShape,
                            containerColor = Brand950,
                            contentColor = Color.White,
                        )
                    }
                },
            ) { innerPadding ->
                OasisCanvasBackground(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = volexColors.navBarSurface,
                                modifier = Modifier.fillMaxHeight(),
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                NAV_ITEMS.forEach { item ->
                                    val selected = state.selectedDestination == item.destination
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectDestination(item.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label(state.language),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label(state.language),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        ),
                                        modifier = Modifier.testTag("${item.tag}_rail"),
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            ActiveAdhanBanner(
                                adhanStatusFlow = viewModel.adhanPlaybackStatus,
                                lang = state.language,
                                onStop = viewModel::stopAdhan,
                            )

                            Crossfade(
                                targetState = state.selectedDestination,
                                label = "volexDestination",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) { destination ->
                                when (destination) {
                                    VolexDestination.HOME -> HomeScreen(
                                        state = state,
                                        prayerClockFlow = viewModel.prayerClock,
                                        onReadQuran = {
                                            viewModel.selectDestination(VolexDestination.QURAN, openQuranReader = true)
                                        },
                                        onOpenAdhkar = { viewModel.selectDestination(VolexDestination.ADHKAR) },
                                        onOpenPrayer = { viewModel.selectDestination(VolexDestination.PRAYER) },
                                        onSelectDailyTab = viewModel::selectDailyTab,
                                        onNextDaily = viewModel::nextDailyReminder,
                                        onCopied = viewModel::notifyCopied,
                                    )

                                    VolexDestination.QURAN -> QuranScreen(
                                        state = state,
                                        audioStateFlow = viewModel.audioState,
                                        onSearchChange = viewModel::updateSurahSearch,
                                        onSelectSurah = viewModel::openSurah,
                                        onCloseReader = viewModel::closeReaderOnCompact,
                                        onRetry = viewModel::loadQuranInitial,
                                        onSelectReciter = viewModel::selectReciter,
                                        onToggleAudio = viewModel::toggleAudioPlayPause,
                                        onSeekAudio = viewModel::seekAudio,
                                        onAdjustFontSize = viewModel::adjustQuranFontSize,
                                    )

                                    VolexDestination.ADHKAR -> AdhkarScreen(
                                        state = state,
                                        onSelectPeriod = viewModel::selectAdhkarPeriod,
                                        onIncrementDhikr = viewModel::incrementDhikr,
                                        onReset = viewModel::resetCurrentAdhkar,
                                    )

                                    VolexDestination.PRAYER -> PrayerScreen(
                                        state = state,
                                        prayerClockFlow = viewModel.prayerClock,
                                        onUseLocation = viewModel::fetchCurrentLocation,
                                        onLocationPermissionDenied = viewModel::onLocationPermissionDenied,
                                        onSelectMethod = viewModel::selectCalculationMethod,
                                        onOpenAdhanSettings = {
                                            scrollSettingsToAdhan = true
                                            showSettingsSheet = true
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showSettingsSheet) {
                AppSettingsSheet(
                    state = state,
                    adhanStatusFlow = viewModel.adhanPlaybackStatus,
                    scrollToAdhan = scrollSettingsToAdhan,
                    onDismiss = { showSettingsSheet = false },
                    onSelectTheme = viewModel::setThemeMode,
                    onSelectLanguage = viewModel::setLanguage,
                    onAdjustQuranFontSize = viewModel::adjustQuranFontSize,
                    onSelectReciter = viewModel::selectReciter,
                    onSetKeepScreenOn = viewModel::setKeepScreenOn,
                    onSetHapticsEnabled = viewModel::setHapticsEnabled,
                    onSelectMethod = viewModel::selectCalculationMethod,
                    onSetAdhanEnabled = viewModel::setAdhanEnabled,
                    onNotificationDenied = viewModel::onNotificationPermissionDenied,
                    onSelectTiming = viewModel::setAdhanTimingMode,
                    onSelectSound = viewModel::setAdhanSoundMode,
                    onTogglePrayer = viewModel::toggleAdhanPrayer,
                    onTestAdhan = viewModel::testFullAdhan,
                    onStopAdhan = viewModel::stopAdhan,
                )
            }
        }
    }
}

@Composable
private fun VolexTopBar(
    language: AppLanguage,
    isAlarmActive: Boolean,
    onLogoClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val volexColors = LocalVolexColors.current
    val switchDesc = stringResource(R.string.cd_language_switch)
    val logoDesc = stringResource(R.string.cd_volex_logo)
    val settingsDesc = stringResource(R.string.cd_open_settings)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(volexColors.heroDeep, volexColors.heroMid, volexColors.heroDeep),
                ),
            )
            .islamicGeometricPattern(volexColors.patternOnDark, tileSizeDp = 56.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onLogoClick)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("top_bar_logo"),
            ) {
                VolexLogoMark(size = 36.dp, contentDesc = logoDesc)
                Spacer(modifier = Modifier.width(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("Volex ") }
                            withStyle(SpanStyle(color = Gold400)) { append("Islam") }
                        },
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.4).sp,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button"),
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = settingsDesc,
                            tint = Color.White,
                        )
                        if (isAlarmActive) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Gold400),
                            )
                        }
                    }
                }

                Surface(
                    onClick = onToggleLanguage,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.13f),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = switchDesc }
                        .testTag("language_toggle_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        LangBadge(label = "ع", active = language == AppLanguage.AR, isEnglishFont = false)
                        LangBadge(label = "EN", active = language == AppLanguage.EN, isEnglishFont = true)
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = Gold400.copy(alpha = 0.24f),
        )
    }
}

@Composable
private fun LangBadge(
    label: String,
    active: Boolean,
    isEnglishFont: Boolean,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (active) Gold500 else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = if (isEnglishFont) InterFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (active) Brand950 else Color.White,
        )
    }
}
