package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.calendar.BengaliNumbers
import com.example.domain.prayer.CurrentPrayerStatus
import com.example.domain.prayer.ProhibitedPeriod
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MuslimPlusHeader
import com.example.ui.components.PrayerSceneryArtwork
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.components.subtleFloatingCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.DeepEspresso
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.ProhibitedDarkRedSoft
import com.example.ui.theme.ProhibitedRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmBrownBadge
import com.example.ui.theme.WarmGoldSoft
import com.example.ui.viewmodel.PrayerUiState

@Composable
fun HomeScreen(
    uiState: PrayerUiState,
    onPrayerCardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    quranCount: Int = 156,
    readQuranCount: Int = 0,
    hadisCount: Int = 300,
    readHadisCount: Int = 0,
    onQuranCardClick: () -> Unit = {},
    onHadisCardClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val use24Hour = uiState.preferences.use24HourFormat
    val status = uiState.currentStatus
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    AtmosphericScreenBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            item {
                MuslimPlusHeader(onSettingsClick = onSettingsClick)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = WarmGoldSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${uiState.district.nameBengali}, বাংলাদেশ",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite.copy(alpha = 0.90f)
                        )
                    }

                    Text(
                        text = BengaliNumbers.formatGregorianDateBengali(uiState.nowInDhaka.toLocalDate()),
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite.copy(alpha = 0.86f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    pageSpacing = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_hero_pager")
                ) { page ->
                    when (page) {
                        0 -> MainPrayerPhotoCard(
                            status = status,
                            use24Hour = use24Hour,
                            onClick = onPrayerCardClick
                        )

                        1 -> HomeQuranHeroCard(
                            totalCount = quranCount,
                            readCount = readQuranCount,
                            onClick = onQuranCardClick
                        )

                        else -> HomeHadisHeroCard(
                            totalCount = hadisCount,
                            readCount = readHadisCount,
                            onClick = onHadisCardClick
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val labels = listOf("নামাজ", "কুরআন", "হাদিস")
                    labels.forEachIndexed { index, _ ->
                        val active = pagerState.currentPage == index
                        val width by animateDpAsState(
                            targetValue = if (active) 22.dp else 7.dp,
                            label = "dotWidth"
                        )
                        val color by animateColorAsState(
                            targetValue = if (active) ChampagneGold else PureWhite.copy(alpha = 0.35f),
                            label = "dotColor"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.5.dp)
                                .height(7.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
            }

            // Bengali & Hijri Date Frosted Glass Cards
            if (uiState.preferences.showBengaliDate || uiState.preferences.showHijriDate) {
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.preferences.showBengaliDate) {
                            PremiumDarkGradientCard(
                                cornerRadius = 24.dp,
                                contentPadding = 16.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bengali_date_card")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "বাংলা তারিখ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = uiState.homeBengaliDate.formatted(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = uiState.homeBengaliDate.weekdayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                        }

                        if (uiState.preferences.showHijriDate) {
                            PremiumDarkGradientCard(
                                cornerRadius = 24.dp,
                                contentPadding = 16.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hijri_date_card")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.NightsStay,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "হিজরী তারিখ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = uiState.homeHijriDate.formatted(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "ইসলামিক বর্ষপঞ্জি",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                        }
                    }
                }
            }

            // Prohibited Prayer Periods Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                ProhibitedPeriodsCard(
                    periods = status.todaySchedule.prohibitedPeriods,
                    isProhibitedNow = status.isProhibitedNow,
                    use24Hour = use24Hour,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun MainPrayerPhotoCard(
    status: CurrentPrayerStatus,
    use24Hour: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .subtleFloatingCard(staggerIndex = 0)
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.40f)
            )
            .clip(shape)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.24f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("main_prayer_card")
    ) {
        PrayerSceneryArtwork(
            status = status,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (status.isProhibitedNow) {
                        ProhibitedRed.copy(alpha = 0.90f)
                    } else {
                        WarmBrownBadge
                    }
                ) {
                    Text(
                        text = if (status.isProhibitedNow) "নিষিদ্ধ সময় চলছে" else "এখন সময়",
                        color = PureWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 11.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "পূর্ণ সময়সূচী",
                            color = CreamWhite,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "পূর্ণ সময়সূচী দেখুন",
                            tint = CreamWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = status.currentTitleBengali,
                color = PureWhite,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = status.currentSubtitleBengali,
                color = CreamWhite.copy(alpha = 0.86f),
                fontSize = 13.5.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xBA140E0B),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "শুরু",
                                color = DarkSecondaryText,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = BengaliNumbers.formatTimeCompact(status.currentStart, use24Hour),
                                color = PureWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "বাকি সময়",
                                color = ChampagneGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = BengaliNumbers.formatDurationBengali(status.remainingTime),
                                color = PureWhite,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("countdown_timer_text")
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "শেষ",
                                color = DarkSecondaryText,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = BengaliNumbers.formatTimeCompact(status.currentEnd, use24Hour),
                                color = PureWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "পরবর্তী: ${status.nextPrayerTitleBengali}",
                                color = PureWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = BengaliNumbers.formatTimeCompact(status.nextPrayerTime, use24Hour),
                            color = WarmGoldSoft,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeQuranHeroCard(
    totalCount: Int,
    readCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .subtleFloatingCard(staggerIndex = 1)
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.40f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xD938271E),
                        Color(0xE81C130E),
                        Color(0xF2120C09)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.24f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("home_quran_card")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x45E7C59C), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.18f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.18f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ChampagneGold
                ) {
                    Text(
                        text = "অফলাইন পাঠ",
                        color = ObsidianEspresso,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 11.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "পাঠ শুরু করুন",
                            color = CreamWhite,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "কুরআন খুলুন",
                            tint = CreamWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ChampagneGold.copy(alpha = 0.18f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "কুরআন",
                        color = PureWhite,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    )
                    Text(
                        text = "নির্বাচিত ${BengaliNumbers.toBengaliDigits(totalCount)}টি অর্থসহ আয়াত",
                        color = CreamWhite.copy(alpha = 0.84f),
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xBA140E0B),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পঠিত অগ্রগতি",
                            color = DarkSecondaryText,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "পঠিত ${BengaliNumbers.toBengaliDigits(readCount)} / ${BengaliNumbers.toBengaliDigits(totalCount)}",
                            color = ChampagneGold,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = "পড়ুন →",
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHadisHeroCard(
    totalCount: Int,
    readCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .subtleFloatingCard(staggerIndex = 2)
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.40f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xD92D2420),
                        Color(0xE81A1411),
                        Color(0xF2100B09)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.24f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("home_hadis_card")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3DF3DEC3), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.18f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.18f, size.height * 0.18f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ChampagneGold
                ) {
                    Text(
                        text = "হাদিস সংগ্রহ",
                        color = ObsidianEspresso,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 11.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "পাঠ শুরু করুন",
                            color = CreamWhite,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "হাদিস খুলুন",
                            tint = CreamWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ChampagneGold.copy(alpha = 0.18f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "হাদিস",
                        color = PureWhite,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    )
                    Text(
                        text = "ব্যাখ্যাসহ ${BengaliNumbers.toBengaliDigits(totalCount)}টি প্রামাণিক হাদিস",
                        color = CreamWhite.copy(alpha = 0.84f),
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xBA140E0B),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পঠিত অগ্রগতি",
                            color = DarkSecondaryText,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "পঠিত ${BengaliNumbers.toBengaliDigits(readCount)} / ${BengaliNumbers.toBengaliDigits(totalCount)}",
                            color = ChampagneGold,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = "পড়ুন →",
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProhibitedPeriodsCard(
    periods: List<ProhibitedPeriod>,
    isProhibitedNow: Boolean,
    use24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        cornerRadius = 24.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = ProhibitedDarkRedSoft,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = if (isProhibitedNow) ProhibitedRed else ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "নামাজের নিষিদ্ধ সময়",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Text(
                        text = "সূর্যোদয়, দ্বিপ্রহর (যাওয়াল) ও সূর্যাস্ত",
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkSecondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            periods.forEach { period ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepEspresso.copy(alpha = 0.72f))
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = period.titleBengali,
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite
                        )
                        Text(
                            text = period.descriptionBengali,
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkSecondaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${BengaliNumbers.formatTimeCompact(period.start, use24Hour)} – ${
                            BengaliNumbers.formatTimeCompact(period.end, use24Hour)
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                }
            }
        }
    }
}
