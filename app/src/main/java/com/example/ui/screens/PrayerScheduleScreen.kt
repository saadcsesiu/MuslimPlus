package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.calendar.BengaliNumbers
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmGoldSoft
import com.example.ui.viewmodel.PrayerUiState

@Composable
fun PrayerScheduleScreen(
    uiState: PrayerUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit,
    onGoToSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val use24Hour = uiState.preferences.use24HourFormat
    val schedule = uiState.selectedSchedule
    val todayInDhaka = uiState.nowInDhaka.toLocalDate()
    val isViewingToday = uiState.selectedScheduleDate == todayInDhaka

    AtmosphericScreenBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("schedule_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Today's Prayer Schedule",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = WarmGoldSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${schedule.district.nameBengali} (${schedule.district.nameEnglish})",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGoldSoft
                            )
                        }
                    }
                }

                if (!isViewingToday) {
                    TextButton(onClick = onResetToday) {
                        Text(
                            text = "আজ",
                            fontWeight = FontWeight.Bold,
                            color = WarmGoldSoft
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PremiumDarkGradientCard(
                        cornerRadius = 26.dp,
                        contentPadding = 18.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "আজকের তারিখ",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = BengaliNumbers.formatGregorianDateBengali(uiState.selectedScheduleDate),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            modifier = Modifier.testTag("schedule_gregorian_date")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${uiState.selectedScheduleBengaliDate.formatted()}  •  ${uiState.selectedScheduleHijriDate.formatted()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkSecondaryText,
                            modifier = Modifier.testTag("schedule_alt_dates")
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Spacer(modifier = Modifier.height(8.dp))

                        val orderedRows = listOf(
                            "সাহরীর শেষ সময়:" to BengaliNumbers.formatTimeCompact(schedule.suhoorEnd, use24Hour),
                            "ফজর শুরু:" to BengaliNumbers.formatTimeCompact(schedule.fajrStart, use24Hour),
                            "সূর্যোদয়:" to BengaliNumbers.formatTimeCompact(schedule.sunrise, use24Hour),
                            "যোহর শুরু:" to BengaliNumbers.formatTimeCompact(schedule.dhuhrStart, use24Hour),
                            "আসর শুরু:" to BengaliNumbers.formatTimeCompact(schedule.asrStart, use24Hour),
                            "মাগরিব ও ইফতার:" to BengaliNumbers.formatTimeCompact(schedule.maghribAndIftar, use24Hour),
                            "ইশা শুরু:" to BengaliNumbers.formatTimeCompact(schedule.ishaStart, use24Hour),
                            "তাহাজ্জুদ শুরু:" to BengaliNumbers.formatTimeCompact(schedule.tahajjudStart, use24Hour),
                            "তাহাজ্জুদ শেষ:" to BengaliNumbers.formatTimeCompact(schedule.tahajjudEnd, use24Hour)
                        )

                        orderedRows.forEachIndexed { index, (label, timeText) ->
                            ScheduleTimeRow(label = label, timeText = timeText)
                            if (index < orderedRows.lastIndex) {
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.09f)
                                )
                            }
                        }
                    }
                }

                item {
                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "নামাজের নিষিদ্ধ সময়",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        schedule.prohibitedPeriods.forEachIndexed { idx, period ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = period.titleBengali,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${BengaliNumbers.formatTimeCompact(period.start, use24Hour)} – ${
                                        BengaliNumbers.formatTimeCompact(period.end, use24Hour)
                                    }",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold
                                )
                            }
                            if (idx < schedule.prohibitedPeriods.lastIndex) {
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.12f)
                                )
                            }
                        }
                    }
                }

                item {
                    val districtNotice = if (schedule.district.id == "dhaka") {
                        "These prayer timings are applicable only for Dhaka district. To change your district, go to Settings."
                    } else {
                        "These prayer timings are applicable only for ${schedule.district.nameEnglish} district. To change your district, go to Settings."
                    }

                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        onClick = onGoToSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = districtNotice,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = PureWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "হিজরী তারিখ গাণিতিক (Tabular) হিসাব অনুযায়ী প্রদর্শিত; স্থানীয় চাঁদ দেখার ওপর ভিত্তি করে ১–২ দিন পার্থক্য হতে পারে।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DarkSecondaryText
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPreviousDay,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("prev_day_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "পূর্বদিন",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onNextDay,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianEspresso
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("next_day_button")
                ) {
                    Text(
                        text = "পরদিন",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleTimeRow(
    label: String,
    timeText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = PureWhite
        )
        Text(
            text = timeText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ChampagneGold
        )
    }
}
