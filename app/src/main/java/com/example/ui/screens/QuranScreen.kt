package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.IslamicContent
import com.example.data.SurahDetail
import com.example.data.SurahSummary
import com.example.data.VolexStrings
import com.example.data.formatDurationMs
import com.example.data.formatLocalizedDigits
import com.example.data.normalizeArabic
import com.example.data.toArabicDigits
import com.example.ui.SurahDetailUiState
import com.example.ui.VolexUiState
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.ShimmerBox
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold700
import com.example.ui.theme.LocalVolexColors

@Composable
fun QuranScreen(
    state: VolexUiState,
    onSearchChange: (String) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onCloseReader: () -> Unit,
    onRetry: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onToggleAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isSplitLayout = maxWidth >= 820.dp

        if (isSplitLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                SurahBrowserPane(
                    state = state,
                    onSearchChange = onSearchChange,
                    onSelectSurah = onSelectSurah,
                    onRetry = onRetry,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight(),
                )
                SurahReaderPane(
                    state = state,
                    showBackToList = false,
                    onBackToList = {},
                    onSelectSurah = onSelectSurah,
                    onRetry = onRetry,
                    onSelectReciter = onSelectReciter,
                    onToggleAudio = onToggleAudio,
                    onSeekAudio = onSeekAudio,
                    onAdjustFontSize = onAdjustFontSize,
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                )
            }
        } else {
            if (state.isReaderOpenOnCompact) {
                BackHandler { onCloseReader() }
                SurahReaderPane(
                    state = state,
                    showBackToList = true,
                    onBackToList = onCloseReader,
                    onSelectSurah = onSelectSurah,
                    onRetry = onRetry,
                    onSelectReciter = onSelectReciter,
                    onToggleAudio = onToggleAudio,
                    onSeekAudio = onSeekAudio,
                    onAdjustFontSize = onAdjustFontSize,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            } else {
                SurahBrowserPane(
                    state = state,
                    onSearchChange = onSearchChange,
                    onSelectSurah = onSelectSurah,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun SurahBrowserPane(
    state: VolexUiState,
    onSearchChange: (String) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = state.language
    val volexColors = LocalVolexColors.current
    val filteredSurahs = remember(state.surahs, state.surahSearchQuery) {
        val q = normalizeArabic(state.surahSearchQuery.trim())
        if (q.isEmpty()) {
            state.surahs
        } else {
            state.surahs.filter { s ->
                s.number.toString() == q ||
                    toArabicDigits(s.number) == state.surahSearchQuery.trim() ||
                    normalizeArabic(s.name).contains(q) ||
                    s.englishName.lowercase().contains(q) ||
                    s.englishNameTranslation.lowercase().contains(q)
            }
        }
    }

    Column(modifier = modifier) {
        SectionEyebrow(text = VolexStrings.quranEyebrow(lang))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = VolexStrings.quranTitle(lang),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = state.surahSearchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = VolexStrings.quranSearch(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_search_surah),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            trailingIcon = {
                if (state.surahSearchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.testTag("surah_search_clear"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(R.string.cd_clear_search),
                        )
                    }
                }
            },
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = volexColors.cardBorder,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("surah_search_input"),
        )

        Spacer(modifier = Modifier.height(14.dp))

        when {
            state.isSurahListLoading -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(8) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp),
                            cornerRadius = 18.dp,
                        )
                    }
                }
            }

            state.surahListError && state.surahs.isEmpty() -> {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, volexColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = VolexStrings.quranError(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            shape = CircleShape,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_list_retry"),
                        ) {
                            Text(text = VolexStrings.quranRetry(lang))
                        }
                    }
                }
            }

            filteredSurahs.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = VolexStrings.quranNone(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = filteredSurahs,
                        key = { it.number },
                    ) { surah ->
                        val active = surah.number == state.currentSurahNumber
                        SurahListRow(
                            surah = surah,
                            active = active,
                            lang = lang,
                            onClick = { onSelectSurah(surah.number) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahListRow(
    surah: SurahSummary,
    active: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
) {
    val volexColors = LocalVolexColors.current
    val typeLabel = if (surah.isMeccan) VolexStrings.quranMeccan(lang) else VolexStrings.quranMedinan(lang)
    val metaText = buildString {
        if (!lang.isArabic) {
            append(surah.englishNameTranslation)
            append(" · ")
        }
        append(typeLabel)
        append(" · ")
        append(formatLocalizedDigits(surah.numberOfAyahs, lang))
        append(" ")
        append(VolexStrings.quranAyahs(lang))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (active) null else BorderStroke(1.dp, volexColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag("surah_item_${surah.number}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (active) Color.White.copy(alpha = 0.16f) else volexColors.emeraldSoftContainer,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = formatLocalizedDigits(surah.number, lang),
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = if (active) Gold300 else volexColors.emeraldOnSoftContainer,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang.isArabic) surah.shortArabicName else surah.englishName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (active) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!lang.isArabic) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = surah.shortArabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Gold300 else MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahReaderPane(
    state: VolexUiState,
    showBackToList: Boolean,
    onBackToList: () -> Unit,
    onSelectSurah: (Int) -> Unit,
    onRetry: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onToggleAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = state.language
    val volexColors = LocalVolexColors.current
    val listState = rememberLazyListState()

    LaunchedEffect(state.currentSurahNumber) {
        listState.scrollToItem(0)
    }

    val summary = state.currentSurahSummary
        ?: (state.surahDetailState as? SurahDetailUiState.Success)?.detail?.summary

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Surah Reader Header Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, volexColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showBackToList) {
                        IconButton(
                            onClick = onBackToList,
                            modifier = Modifier.testTag("reader_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_to_surahs),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                    ) {
                        Text(
                            text = summary?.name ?: "—",
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (summary != null) {
                            val typeText = if (summary.isMeccan) VolexStrings.quranMeccan(lang) else VolexStrings.quranMedinan(lang)
                            val subtitle = buildString {
                                if (!lang.isArabic) {
                                    append(summary.englishName)
                                    append(" · ")
                                }
                                append(typeText)
                                append(" · ")
                                append(formatLocalizedDigits(summary.numberOfAyahs, lang))
                                append(" ")
                                append(VolexStrings.quranAyahs(lang))
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Font Size & Prev/Next Controls (48dp touch targets via unsized IconButtons)
                    IconButton(
                        onClick = { onAdjustFontSize(-2) },
                        enabled = state.quranFontSizeSp > 20,
                        modifier = Modifier.testTag("reader_font_decrease"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextDecrease,
                            contentDescription = stringResource(R.string.cd_decrease_font),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = { onAdjustFontSize(2) },
                        enabled = state.quranFontSizeSp < 38,
                        modifier = Modifier.testTag("reader_font_increase"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextIncrease,
                            contentDescription = stringResource(R.string.cd_increase_font),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = { onSelectSurah(state.currentSurahNumber - 1) },
                        enabled = state.currentSurahNumber > 1,
                        modifier = Modifier.testTag("reader_prev_surah"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_prev_surah),
                        )
                    }
                    IconButton(
                        onClick = { onSelectSurah(state.currentSurahNumber + 1) },
                        enabled = state.currentSurahNumber < 114,
                        modifier = Modifier.testTag("reader_next_surah"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.cd_next_surah),
                        )
                    }
                }
            }
        }

        // Emerald Audio Recitation Player Card
        RecitationPlayerCard(
            state = state,
            surahLabel = summary?.let {
                if (lang.isArabic) it.name else "${it.englishName} — ${it.shortArabicName}"
            } ?: "—",
            onSelectReciter = onSelectReciter,
            onToggleAudio = onToggleAudio,
            onSeekAudio = onSeekAudio,
        )

        // Quran Reading Surface
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, volexColors.cardBorder),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when (val detailState = state.surahDetailState) {
                is SurahDetailUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        repeat(7) { idx ->
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth(if (idx % 3 == 0) 0.94f else if (idx % 3 == 1) 0.78f else 0.86f)
                                    .height(26.dp),
                                cornerRadius = 10.dp,
                            )
                        }
                    }
                }

                is SurahDetailUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = VolexStrings.quranError(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            shape = CircleShape,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reader_retry_button"),
                        ) {
                            Text(text = VolexStrings.quranRetry(lang))
                        }
                    }
                }

                is SurahDetailUiState.Success -> {
                    SurahTextContent(
                        detail = detailState.detail,
                        lang = lang,
                        fontSizeSp = state.quranFontSizeSp,
                        listState = listState,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecitationPlayerCard(
    state: VolexUiState,
    surahLabel: String,
    onSelectReciter: (String) -> Unit,
    onToggleAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
) {
    val lang = state.language
    val volexColors = LocalVolexColors.current
    val audio = state.audioState
    val currentReciter = IslamicContent.reciterById(state.reciterId)
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = volexColors.heroMid,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quran_audio_player_card"),
    ) {
        Column(
            modifier = Modifier
                .islamicGeometricPattern(volexColors.patternOnDark, tileSizeDp = 64.dp)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Play / Pause Button (48.dp)
                Surface(
                    onClick = onToggleAudio,
                    shape = CircleShape,
                    color = Gold500,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quran_audio_play_toggle"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            audio.isLoading -> CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = volexColors.heroDeep,
                            )

                            audio.isPlaying -> Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.cd_pause_recitation),
                                tint = volexColors.heroDeep,
                                modifier = Modifier.size(26.dp),
                            )

                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_recitation),
                                tint = volexColors.heroDeep,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = Gold300,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = VolexStrings.quranListen(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.68f),
                        )
                    }
                    Text(
                        text = surahLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Reciter Picker Dropdown
                Box {
                    Surface(
                        onClick = { menuExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quran_reciter_dropdown"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = currentReciter.localizedName(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = VolexStrings.quranReciter(lang),
                                tint = Gold300,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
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
                                    menuExpanded = false
                                    onSelectReciter(reciter.id)
                                },
                                modifier = Modifier.testTag("reciter_opt_${reciter.id}"),
                            )
                        }
                    }
                }
            }

            if (audio.durationMs > 0 || audio.isPlaying) {
                Spacer(modifier = Modifier.height(6.dp))
                val maxDur = audio.durationMs.coerceAtLeast(1)
                val sliderVal = (audio.currentPositionMs.toFloat() / maxDur.toFloat()).coerceIn(0f, 1f)
                Slider(
                    value = sliderVal,
                    onValueChange = { frac -> onSeekAudio((frac * maxDur).toInt()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Gold300,
                        activeTrackColor = Gold500,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatDurationMs(audio.currentPositionMs, lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = Color.White.copy(alpha = 0.72f),
                    )
                    Text(
                        text = formatDurationMs(audio.durationMs, lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
            } else if (audio.hasError) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = VolexStrings.quranAudioError(lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold300,
                )
            }
        }
    }
}

@Composable
private fun SurahTextContent(
    detail: SurahDetail,
    lang: AppLanguage,
    fontSizeSp: Int,
    listState: androidx.compose.foundation.lazy.LazyListState,
) {
    val volexColors = LocalVolexColors.current
    val lineHeightSp = (fontSizeSp * 2.15f).sp

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (detail.showBasmala) {
            item(key = "basmala") {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        fontFamily = AmiriFontFamily,
                        fontSize = (fontSizeSp + 2).sp,
                        lineHeight = ((fontSizeSp + 2) * 1.9f).sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                    )
                }
            }
        }

        if (lang.isArabic) {
            // Chunked Mushaf flow (groups of 18 ayahs for smooth LazyColumn rendering on long surahs like Al-Baqarah)
            val chunks = detail.ayahs.chunked(18)
            items(
                items = chunks,
                key = { chunk -> "chunk_${chunk.first().numberInSurah}" },
            ) { chunk ->
                val textColor = MaterialTheme.colorScheme.onSurface
                val ornamentColor = Gold700
                val annotated = remember(chunk, textColor) {
                    buildAnnotatedString {
                        chunk.forEach { ayah ->
                            append(ayah.arabicText)
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = ornamentColor,
                                    fontWeight = FontWeight.Bold,
                                ),
                            ) {
                                append("﴿${toArabicDigits(ayah.numberInSurah)}﴾")
                            }
                            append("  ")
                        }
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = annotated,
                        fontFamily = AmiriFontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = lineHeightSp,
                        color = textColor,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                    )
                }
            }
        } else {
            items(
                items = detail.ayahs,
                key = { it.numberInSurah },
            ) { ayah ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(volexColors.emeraldSoftContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ayah.numberInSurah.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = volexColors.emeraldOnSoftContainer,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = ayah.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = lineHeightSp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (ayah.englishText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = ayah.englishText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = volexColors.cardBorder.copy(alpha = 0.7f))
                }
            }
        }
    }
}
