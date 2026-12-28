package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AdhanPlaybackStatus
import com.example.data.AdhanSoundMode
import com.example.data.AdhanTimingMode
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.CalculationMethod
import com.example.data.IslamicContent
import com.example.data.PrayerKey
import com.example.data.VolexStrings
import com.example.data.formatLocalizedDigits
import com.example.ui.VolexUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Brand800
import com.example.ui.theme.Brand900
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.LocalVolexColors
import kotlinx.coroutines.flow.StateFlow

/**
 * Isolated banner that appears only while the Adhan is actively playing.
 * Zero recomposition cost while idle.
 */
@Composable
fun ActiveAdhanBanner(
    adhanStatusFlow: StateFlow<AdhanPlaybackStatus>,
    lang: AppLanguage,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status by adhanStatusFlow.collectAsStateWithLifecycle()

    AnimatedVisibility(visible = status.isPlaying, modifier = modifier) {
        Surface(
            color = Brand900,
            border = BorderStroke(1.2.dp, Gold400.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("active_adhan_banner"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Gold500.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = stringResource(R.string.cd_adhan_alarm_icon),
                        tint = Gold400,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = VolexStrings.adhanNowPlaying(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold400,
                    )
                    if (status.currentLineAr.isNotBlank()) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = status.currentLineAr,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Button(
                    onClick = onStop,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("active_adhan_stop_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = stringResource(R.string.cd_stop_adhan),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = VolexStrings.adhanStopButton(lang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * Complete, lightweight App Settings sheet covering Appearance (Light/Dark/System),
 * Language, Quran Reading & Reciter, Adhkar Haptics & Wake Lock, Prayer Method, and Adhan Alarm.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppSettingsSheet(
    state: VolexUiState,
    adhanStatusFlow: StateFlow<AdhanPlaybackStatus>,
    scrollToAdhan: Boolean,
    onDismiss: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAdjustQuranFontSize: (Int) -> Unit,
    onSelectReciter: (String) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onSetAdhanEnabled: (Boolean) -> Unit,
    onNotificationDenied: () -> Unit,
    onSelectTiming: (AdhanTimingMode) -> Unit,
    onSelectSound: (AdhanSoundMode) -> Unit,
    onTogglePrayer: (PrayerKey) -> Unit,
    onTestAdhan: () -> Unit,
    onStopAdhan: () -> Unit,
) {
    val lang = state.language
    val adhanSettings = state.adhanAlarmSettings
    val volexColors = LocalVolexColors.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    var reciterMenuExpanded by remember { mutableStateOf(false) }
    var methodMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(scrollToAdhan) {
        if (scrollToAdhan) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onSetAdhanEnabled(true) else onNotificationDenied()
    }

    val handleEnableToggle: (Boolean) -> Unit = { target ->
        if (!target) {
            onSetAdhanEnabled(false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onSetAdhanEnabled(true)
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onSetAdhanEnabled(true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = volexColors.parchmentSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(volexColors.emeraldSoftContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = volexColors.emeraldOnSoftContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = VolexStrings.settingsTitle(lang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_settings),
                    )
                }
            }

            // 1. Appearance & Language Section
            SettingsSectionCard(title = VolexStrings.settingsAppearanceSection(lang)) {
                Text(
                    text = VolexStrings.settingsThemeLabel(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeModeChip(
                        label = VolexStrings.settingsThemeLight(lang),
                        icon = Icons.Rounded.LightMode,
                        selected = state.themeMode == AppThemeMode.LIGHT,
                        onClick = { onSelectTheme(AppThemeMode.LIGHT) },
                        testTag = "settings_theme_light",
                        modifier = Modifier.weight(1f),
                    )
                    ThemeModeChip(
                        label = VolexStrings.settingsThemeDark(lang),
                        icon = Icons.Rounded.DarkMode,
                        selected = state.themeMode == AppThemeMode.DARK,
                        onClick = { onSelectTheme(AppThemeMode.DARK) },
                        testTag = "settings_theme_dark",
                        modifier = Modifier.weight(1f),
                    )
                    ThemeModeChip(
                        label = VolexStrings.settingsThemeSystem(lang),
                        icon = Icons.Rounded.BrightnessAuto,
                        selected = state.themeMode == AppThemeMode.SYSTEM,
                        onClick = { onSelectTheme(AppThemeMode.SYSTEM) },
                        testTag = "settings_theme_system",
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = VolexStrings.settingsLanguageLabel(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LanguageChoiceChip(
                        label = "العربية",
                        selected = lang == AppLanguage.AR,
                        onClick = { onSelectLanguage(AppLanguage.AR) },
                        testTag = "settings_lang_ar",
                        modifier = Modifier.weight(1f),
                    )
                    LanguageChoiceChip(
                        label = "English",
                        selected = lang == AppLanguage.EN,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        testTag = "settings_lang_en",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 2. Quran, Reading & Adhkar Section
            SettingsSectionCard(title = VolexStrings.settingsQuranSection(lang)) {
                // Mushaf Font Size Stepper + Live Preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = VolexStrings.settingsFontSizeLabel(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${formatLocalizedDigits(state.quranFontSizeSp, lang)} pt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { onAdjustQuranFontSize(-2) },
                            enabled = state.quranFontSizeSp > 20,
                            modifier = Modifier.testTag("settings_font_decrease"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_font),
                            )
                        }
                        IconButton(
                            onClick = { onAdjustQuranFontSize(2) },
                            enabled = state.quranFontSizeSp < 38,
                            modifier = Modifier.testTag("settings_font_increase"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_increase_font),
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = volexColors.emeraldSoftContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = state.quranFontSizeSp.sp,
                            lineHeight = (state.quranFontSizeSp * 1.75f).sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }

                HorizontalDivider(color = volexColors.cardBorder)

                // Default Reciter Dropdown
                val activeReciter = IslamicContent.reciterById(state.reciterId)
                Box(modifier = Modifier.fillMaxWidth()) {
                    SettingsDropdownRow(
                        label = VolexStrings.settingsDefaultReciter(lang),
                        value = activeReciter.localizedName(lang),
                        onClick = { reciterMenuExpanded = true },
                        testTag = "settings_reciter_selector",
                    )
                    DropdownMenu(
                        expanded = reciterMenuExpanded,
                        onDismissRequest = { reciterMenuExpanded = false },
                    ) {
                        IslamicContent.reciters.forEach { reciter ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = reciter.localizedName(lang),
                                        fontWeight = if (reciter.id == state.reciterId) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    reciterMenuExpanded = false
                                    onSelectReciter(reciter.id)
                                },
                            )
                        }
                    }
                }

                HorizontalDivider(color = volexColors.cardBorder)

                // Keep Screen Awake Toggle
                SettingsToggleRow(
                    title = VolexStrings.settingsKeepScreenOnTitle(lang),
                    subtitle = VolexStrings.settingsKeepScreenOnDesc(lang),
                    checked = state.keepScreenOn,
                    onCheckedChange = onSetKeepScreenOn,
                    testTag = "settings_keep_screen_on_switch",
                )

                HorizontalDivider(color = volexColors.cardBorder)

                // Tasbih Haptics Toggle
                SettingsToggleRow(
                    title = VolexStrings.settingsHapticsTitle(lang),
                    subtitle = VolexStrings.settingsHapticsDesc(lang),
                    checked = state.hapticsEnabled,
                    onCheckedChange = onSetHapticsEnabled,
                    testTag = "settings_haptics_switch",
                )
            }

            // 3. Prayer Times & Adhan Alarm Section
            SettingsSectionCard(title = VolexStrings.settingsPrayerSection(lang)) {
                // Calculation Method Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    SettingsDropdownRow(
                        label = VolexStrings.prayerMethod(lang),
                        value = state.activeCalculationMethod.localizedName(lang),
                        onClick = { methodMenuExpanded = true },
                        testTag = "settings_prayer_method_selector",
                    )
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
                            )
                        }
                    }
                }

                HorizontalDivider(color = volexColors.cardBorder)

                // Master Adhan Enable Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = if (adhanSettings.enabled) Gold600 else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = VolexStrings.adhanEnableTitle(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = VolexStrings.adhanEnableDesc(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = adhanSettings.enabled,
                        onCheckedChange = handleEnableToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Brand800,
                        ),
                        modifier = Modifier.testTag("adhan_enable_switch"),
                    )
                }

                // Timing Mode Selection (5 min before / At prayer time / Both)
                Text(
                    text = VolexStrings.adhanTimingLabel(lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                val timingOptions = listOf(
                    AdhanTimingMode.BEFORE_5_MIN to VolexStrings.adhanTimingBefore5(lang),
                    AdhanTimingMode.AT_PRAYER_TIME to VolexStrings.adhanTimingAtTime(lang),
                    AdhanTimingMode.BOTH to VolexStrings.adhanTimingBoth(lang),
                )
                timingOptions.forEach { (mode, label) ->
                    OptionSelectRow(
                        label = label,
                        selected = adhanSettings.timingMode == mode,
                        onClick = { onSelectTiming(mode) },
                        testTag = "adhan_timing_${mode.id}",
                    )
                }

                // Adhan Voice Selection
                Text(
                    text = VolexStrings.adhanSoundLabel(lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                OptionSelectRow(
                    label = VolexStrings.adhanSoundMuezzin(lang),
                    selected = adhanSettings.soundMode == AdhanSoundMode.MUEZZIN_STREAM,
                    icon = Icons.Rounded.VolumeUp,
                    onClick = { onSelectSound(AdhanSoundMode.MUEZZIN_STREAM) },
                    testTag = "adhan_sound_muezzin",
                )
                OptionSelectRow(
                    label = VolexStrings.adhanSoundOfflineTts(lang),
                    selected = adhanSettings.soundMode == AdhanSoundMode.OFFLINE_TTS,
                    icon = Icons.Rounded.RecordVoiceOver,
                    onClick = { onSelectSound(AdhanSoundMode.OFFLINE_TTS) },
                    testTag = "adhan_sound_tts",
                )

                // Enabled Fard Prayers Chips
                Text(
                    text = VolexStrings.adhanPrayersLabel(lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PrayerKey.FARD_PRAYERS.forEach { prayer ->
                        val active = prayer in adhanSettings.enabledPrayers
                        FilterChip(
                            selected = active,
                            onClick = { onTogglePrayer(prayer) },
                            label = {
                                Text(
                                    text = VolexStrings.prayerName(prayer, lang),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            leadingIcon = if (active) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = volexColors.emeraldSoftContainer,
                                selectedLabelColor = volexColors.emeraldOnSoftContainer,
                                selectedLeadingIconColor = volexColors.emeraldOnSoftContainer,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("adhan_prayer_chip_${prayer.name.lowercase()}"),
                        )
                    }
                }

                // Isolated Test / Stop Full Adhan Button
                AdhanTestControlBlock(
                    lang = lang,
                    adhanStatusFlow = adhanStatusFlow,
                    onTestAdhan = onTestAdhan,
                    onStopAdhan = onStopAdhan,
                )
            }

            // App Version & Dua Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Volex Islam · v1.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = VolexStrings.footerDua(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val volexColors = LocalVolexColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, volexColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

@Composable
private fun ThemeModeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val volexColors = LocalVolexColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) volexColors.emeraldSoftContainer else Color.Transparent,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else volexColors.cardBorder,
        ),
        modifier = modifier
            .heightIn(min = 54.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) volexColors.emeraldOnSoftContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) volexColors.emeraldOnSoftContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LanguageChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val volexColors = LocalVolexColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) volexColors.goldSoftContainer else Color.Transparent,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) Gold500.copy(alpha = 0.7f) else volexColors.cardBorder,
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) volexColors.goldOnSoftContainer else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Brand800,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsDropdownRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val volexColors = LocalVolexColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = volexColors.emeraldSoftContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, volexColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun OptionSelectRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    icon: ImageVector? = null,
) {
    val volexColors = LocalVolexColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) volexColors.goldSoftContainer else Color.Transparent,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) Gold500.copy(alpha = 0.65f) else volexColors.cardBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = Gold600),
            )
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Gold600 else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AdhanTestControlBlock(
    lang: AppLanguage,
    adhanStatusFlow: StateFlow<AdhanPlaybackStatus>,
    onTestAdhan: () -> Unit,
    onStopAdhan: () -> Unit,
) {
    val status by adhanStatusFlow.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (status.isPlaying && status.currentLineAr.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Brand900,
                border = BorderStroke(1.dp, Gold400.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = status.currentLineAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 34.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
            }
        }

        if (status.isPlaying) {
            Button(
                onClick = onStopAdhan,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("adhan_stop_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = stringResource(R.string.cd_stop_adhan),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = VolexStrings.adhanStopButton(lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Button(
                onClick = onTestAdhan,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brand800,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("adhan_test_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Gold400,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = VolexStrings.adhanTestButton(lang),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
