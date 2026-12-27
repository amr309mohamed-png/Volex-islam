package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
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
import com.example.data.DailyTab
import com.example.data.IslamicContent
import com.example.data.PrayerTimesCalculator
import com.example.data.VolexStrings
import com.example.data.formatLocalizedDigits
import com.example.ui.VolexUiState
import com.example.ui.components.OasisOrnamentalDivider
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.components.oasisBotanicalFrame
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Brand950
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalVolexColors

@Composable
fun HomeScreen(
    state: VolexUiState,
    onReadQuran: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenPrayer: () -> Unit,
    onSelectDailyTab: (DailyTab) -> Unit,
    onNextDaily: () -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = state.language
    val volexColors = LocalVolexColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Lush Islamic Green Oasis Hero Sanctuary (Pure Gradient + Geometric Lattice)
        item {
            Surface(
                shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp),
                color = volexColors.heroDeep,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(volexColors.heroDeep, volexColors.heroMid, volexColors.heroDeep),
                            ),
                        )
                        .islamicGeometricPattern(volexColors.patternOnDark, tileSizeDp = 76.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        volexColors.heroGlowEmerald.copy(alpha = 0.45f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(size.width * 0.55f, 0f),
                                    radius = size.width * 0.72f,
                                ),
                                radius = size.width * 0.72f,
                                center = Offset(size.width * 0.55f, 0f),
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        volexColors.heroGlowGold.copy(alpha = 0.20f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(size.width * 0.14f, size.height * 0.88f),
                                    radius = size.width * 0.55f,
                                ),
                                radius = size.width * 0.55f,
                                center = Offset(size.width * 0.14f, size.height * 0.88f),
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Hero Copy, Actions, Next Prayer & Daily Reminder
                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Gold400.copy(alpha = 0.28f)),
                        ) {
                            Text(
                                text = state.hijriGregDate,
                                style = MaterialTheme.typography.labelMedium,
                                color = Gold300,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White)) { append("Volex ") }
                                    withStyle(SpanStyle(color = Gold400)) { append("Islam") }
                                },
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 36.sp,
                                lineHeight = 40.sp,
                                letterSpacing = (-1.1).sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = if (lang.isArabic) TextAlign.End else TextAlign.Start,
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = VolexStrings.heroTagline(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = VolexStrings.heroDesc(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f),
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Primary Oasis Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = onReadQuran,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold600,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hero_cta_quran"),
                            ) {
                                Text(
                                    text = VolexStrings.ctaQuran(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            Button(
                                onClick = onOpenAdhkar,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    contentColor = Color.White,
                                ),
                                border = BorderStroke(1.dp, Gold400.copy(alpha = 0.28f)),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hero_cta_adhkar"),
                            ) {
                                Text(
                                    text = VolexStrings.ctaAdhkar(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Live Next Prayer Oasis Glass Strip
                        val next = state.nextPrayer
                        Surface(
                            onClick = onOpenPrayer,
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, Gold400.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hero_next_prayer_strip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Gold500.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = stringResource(R.string.cd_next_prayer_icon),
                                        tint = Gold300,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = VolexStrings.nextPrayer(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.65f),
                                    )
                                    val prayerLabel = if (next != null) {
                                        val base = VolexStrings.prayerName(next.key, lang)
                                        val tomorrowSuffix = if (next.isTomorrow) " (${VolexStrings.prayerTomorrow(lang)})" else ""
                                        "$base$tomorrowSuffix · ${PrayerTimesCalculator.formatPrayerTime(next.targetHour, lang)}"
                                    } else {
                                        "—"
                                    }
                                    Text(
                                        text = prayerLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Brand950.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, Gold400.copy(alpha = 0.25f)),
                                ) {
                                    Text(
                                        text = next?.let {
                                            PrayerTimesCalculator.formatCountdown(it.remainingSeconds, lang)
                                        } ?: "--:--:--",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = Gold300,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Today's Reminder Card (Framed with Islamic Arch & Botanical Filigree)
                        DailyReminderCard(
                            state = state,
                            onSelectTab = onSelectDailyTab,
                            onNext = onNextDaily,
                            onCopy = {
                                val item = state.currentDailyItem
                                val src = if (lang.isArabic) item.srcAr else item.srcEn
                                val textToCopy = "${item.ar}\n— $src\n\nVolex Islam"
                                clipboard.setText(AnnotatedString(textToCopy))
                                onCopied()
                            },
                        )
                    }
                }
            }
        }

        // Botanical Oasis Overview Section
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Continue Reading Oasis Card
                    val surah = state.currentSurahSummary
                    Surface(
                        onClick = onReadQuran,
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, volexColors.cardBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_continue_reading_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .oasisBotanicalFrame(
                                    archColor = volexColors.mihrabGoldStroke.copy(alpha = 0.5f),
                                    palmColor = volexColors.palmSilhouette,
                                )
                                .padding(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(volexColors.oasisWaterSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = volexColors.oasisWater,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = VolexStrings.continueReading(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = surah?.let {
                                    if (lang.isArabic) it.shortArabicName else it.englishName
                                } ?: formatLocalizedDigits(state.currentSurahNumber, lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Daily Adhkar Oasis Progress Card
                    val items = IslamicContent.adhkarFor(state.adhkarPeriod)
                    val completed = items.count { (state.currentAdhkarCounts[it.id] ?: 0) >= it.count }
                    val fraction = if (items.isNotEmpty()) completed.toFloat() / items.size else 0f

                    Surface(
                        onClick = onOpenAdhkar,
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, volexColors.cardBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_adhkar_progress_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .oasisBotanicalFrame(
                                    archColor = volexColors.mihrabGoldStroke.copy(alpha = 0.5f),
                                    palmColor = volexColors.palmSilhouette,
                                )
                                .padding(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(volexColors.goldSoftContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = volexColors.goldOnSoftContainer,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = VolexStrings.dailyAdhkarSummary(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatLocalizedDigits(completed, lang)} / ${formatLocalizedDigits(items.size, lang)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = volexColors.goldAccent,
                                trackColor = volexColors.trackCounterRing,
                                strokeCap = StrokeCap.Round,
                            )
                        }
                    }
                }

                OasisOrnamentalDivider(modifier = Modifier.padding(horizontal = 24.dp))

                // Trusted Islamic Resources Sanctuary Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, volexColors.cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .oasisBotanicalFrame(
                                archColor = volexColors.mihrabGoldStroke.copy(alpha = 0.4f),
                                palmColor = volexColors.palmSilhouette,
                            )
                            .padding(20.dp),
                    ) {
                        SectionEyebrow(text = VolexStrings.trustedResources(lang))
                        Spacer(modifier = Modifier.height(14.dp))

                        val resources = listOf(
                            "Quran.com" to "https://quran.com",
                            "Sunnah.com" to "https://sunnah.com",
                            VolexStrings.dorarName(lang) to "https://dorar.net",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            resources.forEach { (label, url) ->
                                Surface(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = volexColors.emeraldSoftContainer,
                                    border = BorderStroke(1.dp, volexColors.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("resource_${label.lowercase().replace(".", "_")}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = volexColors.emeraldOnSoftContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = stringResource(R.string.cd_open_external_link),
                                            tint = volexColors.emeraldOnSoftContainer,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = VolexStrings.footerDua(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReminderCard(
    state: VolexUiState,
    onSelectTab: (DailyTab) -> Unit,
    onNext: () -> Unit,
    onCopy: () -> Unit,
) {
    val lang = state.language
    val item = state.currentDailyItem

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Gold400.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_reminder_card"),
    ) {
        Column(
            modifier = Modifier
                .oasisBotanicalFrame(
                    archColor = Gold300.copy(alpha = 0.22f),
                    palmColor = Gold300.copy(alpha = 0.09f),
                )
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SectionEyebrow(text = VolexStrings.dailyTitle(lang), onDark = true)

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.28f),
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        DailyTabChip(
                            label = VolexStrings.dailyVerse(lang),
                            selected = state.dailyTab == DailyTab.VERSE,
                            onClick = { onSelectTab(DailyTab.VERSE) },
                            tag = "daily_tab_verse",
                        )
                        DailyTabChip(
                            label = VolexStrings.dailyHadith(lang),
                            selected = state.dailyTab == DailyTab.HADITH,
                            onClick = { onSelectTab(DailyTab.HADITH) },
                            tag = "daily_tab_hadith",
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedContent(
                targetState = Pair(state.dailyTab, item),
                transitionSpec = {
                    (fadeIn() + slideInVertically { it / 8 }) togetherWith fadeOut()
                },
                label = "dailyReminderSwap",
            ) { (tab, reminder) ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    val formattedArabic = if (tab == DailyTab.VERSE) "﴿${reminder.ar}﴾" else "«${reminder.ar}»"
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = formattedArabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 46.sp,
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (!lang.isArabic) {
                        Spacer(modifier = Modifier.height(10.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = reminder.en,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.80f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (lang.isArabic) reminder.srcAr else reminder.srcEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = Gold300.copy(alpha = 0.94f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Gold400.copy(alpha = 0.18f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onCopy,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("daily_copy_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_reminder),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = VolexStrings.dailyCopy(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }

                Surface(
                    onClick = onNext,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("daily_next_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_next_reminder),
                            tint = Gold300,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = VolexStrings.dailyNext(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.90f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Gold500 else Color.Transparent)
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Brand950 else Color.White.copy(alpha = 0.80f),
        )
    }
}
