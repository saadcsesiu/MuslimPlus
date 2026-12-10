package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.calendar.BengaliNumbers
import com.example.domain.fasting.FastingReminderTiming
import com.example.notifications.NotificationHelper
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.Burgundy
import com.example.ui.theme.BurgundyRoseAccent
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCream
import com.example.ui.viewmodel.FeatureExtrasUiState

@Composable
fun FastingReminderScreen(
    uiState: FeatureExtrasUiState,
    onToggleFastingReminders: (Boolean) -> Unit,
    onToggleAyyamAlBeed: (Boolean) -> Unit,
    onToggleMondayThursday: (Boolean) -> Unit,
    onSelectTiming: (FastingReminderTiming) -> Unit,
    onSetEveningTime: (Int, Int) -> Unit,
    onSetBeforeSuhoorMinutes: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val prefs = uiState.preferences

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleFastingReminders(true)
        }
    }

    val pageBackground = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(DarkBackground, Color(0xFF161214), DarkBackground)
        } else {
            listOf(CreamWhite, SoftCream, CreamWhite)
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("fasting_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "🌙 রোযার রিমাইন্ডার",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fasting_summary_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.NightsStay,
                            contentDescription = null,
                            tint = BurgundyRoseAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "পরবর্তী নফল রোযার রিমাইন্ডার",
                            style = MaterialTheme.typography.labelLarge,
                            color = BurgundyRoseAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    val next = uiState.nextFastingReminder
                    if (prefs.fastingRemindersEnabled && next != null) {
                        val nextFastDate = BengaliNumbers.formatGregorianDateBengali(next.fastDay.fastDate)
                        val triggerStr = BengaliNumbers.formatTime(next.triggerAt, prefs.use24HourFormat)
                        val triggerDateStr = BengaliNumbers.formatGregorianDateBengali(next.triggerAt.toLocalDate())
                        Text(
                            text = "$nextFastDate • ${next.fastDay.hijriDate.formatted()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = next.fastDay.types.joinToString(" + ") { it.titleBengali },
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkSecondaryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "রিমাইন্ডার সময়: $triggerDateStr, $triggerStr",
                            style = MaterialTheme.typography.labelLarge,
                            color = BurgundyRoseAccent
                        )
                    } else {
                        Text(
                            text = if (prefs.fastingRemindersEnabled) {
                                "অন্তত একটি রোযার ধরন নির্বাচন করুন"
                            } else {
                                "রোযার রিমাইন্ডার বন্ধ আছে"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "আইয়ামে বীজ (হিজরী ১৩, ১৪, ১৫) ও সোম-বৃহস্পতিবারের সুন্নাহ রোযার আগে স্বয়ংক্রিয় নোটিফিকেশন পাবেন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkSecondaryText
                        )
                    }
                }
            }

            item {
                LiquidGlassCard(
                    cornerRadius = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "রোযার রিমাইন্ডার সক্রিয় করুন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "অগ্রিম নোটিফিকেশন চালু বা বন্ধ করুন",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.fastingRemindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleFastingReminders(enable)
                                }
                            },
                            modifier = Modifier.testTag("switch_fasting_master")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আইয়ামে বীজ (Ayyam al-Beed)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "প্রতি হিজরী মাসের ১৩, ১৪ ও ১৫ তারিখ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.ayyamAlBeedEnabled,
                            onCheckedChange = onToggleAyyamAlBeed,
                            modifier = Modifier.testTag("switch_ayyam_al_beed")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সোম ও বৃহস্পতিবারের নফল রোযা",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "প্রতি সপ্তাহের সোম ও বৃহস্পতিবার স্বয়ংক্রিয় রিমাইন্ডার",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.mondayThursdayFastingEnabled,
                            onCheckedChange = onToggleMondayThursday,
                            modifier = Modifier.testTag("switch_monday_thursday")
                        )
                    }
                }
            }

            item {
                LiquidGlassCard(
                    cornerRadius = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = Burgundy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "রিমাইন্ডার সময় নির্ধারণ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    FastingReminderTiming.entries.forEach { timing ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.fastingReminderTiming == timing,
                                onClick = { onSelectTiming(timing) },
                                modifier = Modifier.testTag("fasting_timing_${timing.name}")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = timing.titleBengali,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = timing.descriptionBengali,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (prefs.fastingReminderTiming == FastingReminderTiming.EVENING_BEFORE) {
                        val hour12 = when {
                            prefs.fastingReminderEveningHour == 0 -> 12
                            prefs.fastingReminderEveningHour > 12 -> prefs.fastingReminderEveningHour - 12
                            else -> prefs.fastingReminderEveningHour
                        }
                        val period = if (prefs.fastingReminderEveningHour < 12) "সকাল" else "সন্ধ্যা/রাত"
                        val timeText = "${BengaliNumbers.toBengaliDigits(hour12)}:" +
                            "${BengaliNumbers.toBengaliDigits(prefs.fastingReminderEveningMinute).padStart(2, '০')} ($period)"

                        Text(
                            text = "নির্ধারিত সময়: $timeText",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Burgundy
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(19 to "৭ PM", 20 to "৮ PM", 21 to "৯ PM", 22 to "১০ PM").forEach { (h, label) ->
                                FilterChip(
                                    selected = prefs.fastingReminderEveningHour == h &&
                                        prefs.fastingReminderEveningMinute == 0,
                                    onClick = { onSetEveningTime(h, 0) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Burgundy,
                                        selectedLabelColor = PureWhite
                                    ),
                                    label = { Text(label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val totalMins = (prefs.fastingReminderEveningHour * 60 +
                                        prefs.fastingReminderEveningMinute - 15 + 1440) % 1440
                                    onSetEveningTime(totalMins / 60, totalMins % 60)
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = "১৫ মিনিট কমান", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("-১৫ মি.")
                            }
                            OutlinedButton(
                                onClick = {
                                    val totalMins = (prefs.fastingReminderEveningHour * 60 +
                                        prefs.fastingReminderEveningMinute + 15) % 1440
                                    onSetEveningTime(totalMins / 60, totalMins % 60)
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "১৫ মিনিট বাড়ান", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+১৫ মি.")
                            }
                        }
                    } else {
                        Text(
                            text = "সাহরীর শেষ সময়ের ${BengaliNumbers.toBengaliDigits(prefs.fastingReminderBeforeSuhoorMinutes)} মিনিট আগে",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Burgundy
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 45, 60, 90).forEach { mins ->
                                FilterChip(
                                    selected = prefs.fastingReminderBeforeSuhoorMinutes == mins,
                                    onClick = { onSetBeforeSuhoorMinutes(mins) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Burgundy,
                                        selectedLabelColor = PureWhite
                                    ),
                                    label = { Text("${BengaliNumbers.toBengaliDigits(mins)} মি.") }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_fasting_notification_button")
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("টেস্ট রিমাইন্ডার নোটিফিকেশন পাঠান")
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = Burgundy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "আসন্ন রোযার তারিখসমূহ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (uiState.upcomingFastingDays.isEmpty()) {
                item {
                    LiquidGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "আসন্ন তারিখ দেখতে উপরে আইয়ামে বীজ অথবা সোম-বৃহস্পতিবার চালু করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = uiState.upcomingFastingDays.take(10),
                    key = { it.fastDate.toString() }
                ) { dayInfo ->
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${BengaliNumbers.formatGregorianDateBengali(dayInfo.fastDate)} " +
                                        "(${BengaliNumbers.getBengaliWeekday(dayInfo.fastDate.dayOfWeek)})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dayInfo.hijriDate.formatted(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Burgundy.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = when {
                                        dayInfo.isAyyamAlBeed && dayInfo.isMondayOrThursday -> "আইয়ামে বীজ + সুন্নাহ"
                                        dayInfo.isAyyamAlBeed -> "আইয়ামে বীজ"
                                        else -> "সোম/বৃহঃ সুন্নাহ"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Burgundy,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
