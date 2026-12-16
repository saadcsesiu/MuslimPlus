package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BangladeshDistricts
import com.example.domain.calendar.BengaliNumbers
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.notifications.NotificationHelper
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.PrayerUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: PrayerUiState,
    onSelectDistrict: (String) -> Unit,
    onSelectCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onSelectAsrMethod: (AsrJuristicMethod) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleBengaliDate: (Boolean) -> Unit,
    onToggleHijriDate: (Boolean) -> Unit,
    onSetHijriAdjustment: (Int) -> Unit,
    onToggleQuranNotifications: (Boolean) -> Unit = {},
    onToggleHadisNotifications: (Boolean) -> Unit = {},
    onOpenAboutUs: () -> Unit,
    onOpenAzanSettings: () -> Unit = {},
    onOpenFastingReminder: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val prefs = uiState.preferences

    var showDistrictSheet by remember { mutableStateOf(false) }
    var showCalcMethodDialog by remember { mutableStateOf(false) }
    var showAsrDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = PureWhite
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "সেটিংস",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "General Settings",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LiquidGlassCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDistrictSheet = true }
                                .padding(vertical = 8.dp)
                                .testTag("setting_select_district"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "জেলা নির্বাচন করুন (Select District)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "${uiState.district.nameBengali} (${uiState.district.nameEnglish}, Bangladesh)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = DarkSecondaryText
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCalcMethodDialog = true }
                                .padding(vertical = 8.dp)
                                .testTag("setting_calculation_method"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "নামাজের হিসাব পদ্ধতি",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = prefs.calculationMethod.displayNameBengali,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = DarkSecondaryText
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAsrDialog = true }
                                .padding(vertical = 8.dp)
                                .testTag("setting_asr_method"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "আসর নামাজের মাজহাব (Juristic Method)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = prefs.asrJuristicMethod.displayNameBengali,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = DarkSecondaryText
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccessTime,
                                    contentDescription = null,
                                    tint = ChampagneGold
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "২৪-ঘণ্টা সময় ফরম্যাট",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = if (prefs.use24HourFormat) "24-hour" else "12-hour",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DarkSecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.use24HourFormat,
                                onCheckedChange = onToggle24Hour,
                                modifier = Modifier.testTag("switch_24_hour")
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = ChampagneGold
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "বাংলা তারিখ প্রদর্শন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "হোম স্ক্রিনে বাংলা তারিখ কার্ড দেখান",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DarkSecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.showBengaliDate,
                                onCheckedChange = onToggleBengaliDate,
                                modifier = Modifier.testTag("switch_bengali_date")
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NightsStay,
                                    contentDescription = null,
                                    tint = ChampagneGold
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "হিজরী তারিখ প্রদর্শন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "হোম স্ক্রিনে হিজরী তারিখ কার্ড দেখান",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DarkSecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.showHijriDate,
                                onCheckedChange = onToggleHijriDate,
                                modifier = Modifier.testTag("switch_hijri_date")
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "হিজরী তারিখ সমন্বয় (চাঁদ দেখার সাথে মিল রাখতে)",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(-2, -1, 0, 1, 2).forEach { offset ->
                                    val label = when {
                                        offset > 0 -> "+${BengaliNumbers.toBengaliDigits(offset)}"
                                        offset < 0 -> "-${BengaliNumbers.toBengaliDigits(-offset)}"
                                        else -> "০"
                                    }
                                    FilterChip(
                                        selected = prefs.hijriAdjustmentDays == offset,
                                        onClick = { onSetHijriAdjustment(offset) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ChampagneGold,
                                            selectedLabelColor = ObsidianEspresso
                                        ),
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Independent Daily Quran & Hadis Notification Toggles + Azan & Fasting links
                item {
                    Text(
                        text = "নোটিফিকেশন ও রিমাইন্ডার",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LiquidGlassCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = ChampagneGold
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "কুরআনের নোটিফিকেশন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "প্রতিদিন সন্ধ্যা ৭:০০ ও রাত ১০:৩০ টায় কুরআনের বাণী",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DarkSecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.quranNotificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !NotificationHelper.hasNotificationPermission(context)
                                    ) {
                                        runCatching {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                    onToggleQuranNotifications(enable)
                                },
                                modifier = Modifier.testTag("switch_quran_notifications")
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = ChampagneGold
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "হাদিসের নোটিফিকেশন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "প্রতিদিন সকাল ১০:৩০ ও দুপুর ২:০০ টায় হাদিসের বাণী",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DarkSecondaryText
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.hadisNotificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !NotificationHelper.hasNotificationPermission(context)
                                    ) {
                                        runCatching {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                    onToggleHadisNotifications(enable)
                                },
                                modifier = Modifier.testTag("switch_hadis_notifications")
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAzanSettings)
                                .padding(vertical = 8.dp)
                                .testTag("setting_azan_notifications"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "আযান ও নামাজের নোটিফিকেশন",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "লোকেশন, ৫ ওয়াক্ত অন/অফ ও ভলিউম নিয়ন্ত্রণ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = DarkSecondaryText
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenFastingReminder)
                                .padding(vertical = 8.dp)
                                .testTag("setting_fasting_reminder"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NightsStay,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🌙 রোযার রিমাইন্ডার",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "আইয়ামে বীজ ও সোম-বৃহস্পতিবারের রিমাইন্ডার",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = DarkSecondaryText
                            )
                        }
                    }
                }

                item {
                    PremiumDarkGradientCard(
                        cornerRadius = 24.dp,
                        contentPadding = 18.dp,
                        onClick = onOpenAboutUs,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setting_about_us")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "About Us",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Saad Ibna Sarwar • Founder | Sonnet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDistrictSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        val filteredDistricts = remember(query) {
            if (query.isBlank()) {
                BangladeshDistricts.allDistricts
            } else {
                val q = query.trim().lowercase()
                BangladeshDistricts.allDistricts.filter {
                    it.nameEnglish.lowercase().contains(q) || it.nameBengali.contains(q)
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showDistrictSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "জেলা নির্বাচন করুন (৬৪ জেলা)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    placeholder = { Text("Search district (e.g. Dhaka, Sylhet)") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                ) {
                    items(filteredDistricts, key = { it.id }) { district ->
                        val isSelected = district.id == uiState.district.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectDistrict(district.id)
                                    showDistrictSheet = false
                                }
                                .padding(horizontal = 8.dp, vertical = 14.dp)
                                .testTag("district_option_${district.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = district.nameBengali,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) ChampagneGold else PureWhite
                                )
                                Text(
                                    text = district.nameEnglish,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkSecondaryText
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "নির্বাচিত",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    if (showCalcMethodDialog) {
        AlertDialog(
            onDismissRequest = { showCalcMethodDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("নামাজের হিসাব পদ্ধতি", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    PrayerCalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCalculationMethod(method)
                                    showCalcMethodDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.calculationMethod == method,
                                onClick = {
                                    onSelectCalculationMethod(method)
                                    showCalcMethodDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = method.displayNameBengali,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCalcMethodDialog = false }) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }

    if (showAsrDialog) {
        AlertDialog(
            onDismissRequest = { showAsrDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("আসর নামাজের মাজহাব", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    AsrJuristicMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectAsrMethod(method)
                                    showAsrDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.asrJuristicMethod == method,
                                onClick = {
                                    onSelectAsrMethod(method)
                                    showAsrDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = method.displayNameBengali,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAsrDialog = false }) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }
}
