package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.AzanAudioMapper
import com.example.domain.prayer.AzanPrayer
import com.example.domain.prayer.GlobalCityPreset
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.notifications.NotificationHelper
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.Burgundy
import com.example.ui.theme.BurgundyRoseAccent
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCream
import com.example.ui.viewmodel.FeatureExtrasUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AzanSettingsScreen(
    uiState: FeatureExtrasUiState,
    onRequestGps: () -> Unit,
    onGpsPermissionDenied: () -> Unit,
    onSelectDistrict: (String) -> Unit,
    onSelectGlobalCity: (GlobalCityPreset) -> Unit,
    onSaveCustomCoordinates: (Double, Double, String, String) -> Unit,
    onSelectCalculationMethod: (PrayerCalculationMethod) -> Unit,
    onSelectAsrMethod: (AsrJuristicMethod) -> Unit,
    onToggleMasterAzan: (Boolean) -> Unit,
    onTogglePrayerAzan: (AzanPrayer, Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onPlayTestAzan: (AzanPrayer) -> Unit,
    onStopTestAzan: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val prefs = uiState.preferences
    val loc = uiState.effectiveLocation

    var showLocationSheet by remember { mutableStateOf(false) }
    var showCalcDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleMasterAzan(true)
        }
    }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRequestGps() else onGpsPermissionDenied()
    }

    val hasNotifPerm = NotificationHelper.hasNotificationPermission(context)
    val canExactAlarm = NotificationHelper.canScheduleExactAlarms(context)
    val ignoringBattery = NotificationHelper.isIgnoringBatteryOptimizations(context)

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
                    .testTag("azan_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "আযান ও নামাজের নোটিফিকেশন",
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
            // Location & Calculation Method Card
            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = BurgundyRoseAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অবস্থান ভিত্তিক নামাজের সময়",
                            style = MaterialTheme.typography.labelLarge,
                            color = BurgundyRoseAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = loc.labelBengali,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = "${"%.4f".format(Locale.US, loc.latitude)}°, ${"%.4f".format(Locale.US, loc.longitude)}° • ${loc.zoneId.id}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkSecondaryText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${prefs.calculationMethod.displayNameEnglish} • ${prefs.asrJuristicMethod.displayNameEnglish}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkSecondaryText
                    )

                    if (!uiState.gpsStatusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.gpsStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = BurgundyRoseAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (NotificationHelper.hasLocationPermission(context)) {
                                    onRequestGps()
                                } else {
                                    gpsLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("azan_gps_button")
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("জিপিএস")
                        }
                        OutlinedButton(
                            onClick = { showLocationSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("azan_manual_location_button")
                        ) {
                            Text("অবস্থান বাছুন", color = PureWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showCalcDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Calculate, contentDescription = null, tint = BurgundyRoseAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("হিসাব পদ্ধতি ও মাজহাব পরিবর্তন", color = PureWhite)
                    }
                }
            }

            // Permissions & Battery Guidance (shown only when helpful)
            if (!hasNotifPerm || !canExactAlarm || !ignoringBattery) {
                item {
                    LiquidGlassCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "নির্ভরযোগ্য ব্যাকগ্রাউন্ড আযান অনুমতি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "নোটিফিকেশন অনুমতি প্রয়োজন",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                ) {
                                    Text("অনুমতি দিন")
                                }
                            }
                        }

                        if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ঠিক সময়ে আযানের জন্য Exact Alarm অনুমতি",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        runCatching { context.startActivity(intent) }
                                    }
                                ) {
                                    Text("সেটিংস")
                                }
                            }
                        }

                        if (!ignoringBattery) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BatteryAlert,
                                        contentDescription = null,
                                        tint = Burgundy,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "লক-স্ক্রিনে নিরবচ্ছিন্ন আযানের জন্য ব্যাটারি অপটিমাইজেশন Unrestricted করুন",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                            )
                                        }
                                    }
                                ) {
                                    Text("সেটিংস")
                                }
                            }
                        }
                    }
                }
            }

            // Master Switch & Volume Control Card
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = Burgundy
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "মাস্টার আযান সিস্টেম (Master ON/OFF)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (prefs.masterAzanEnabled) "সক্রিয় — নির্বাচিত ওয়াক্তে আযান বাজবে" else "বন্ধ আছে",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.masterAzanEnabled,
                            onCheckedChange = { enable ->
                                if (enable &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleMasterAzan(enable)
                                }
                            },
                            modifier = Modifier.testTag("switch_azan_master")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.VolumeUp,
                                contentDescription = null,
                                tint = Burgundy
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "আযান ভলিউম",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${(prefs.azanVolume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Burgundy
                        )
                    }
                    Slider(
                        value = prefs.azanVolume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Burgundy,
                            activeTrackColor = Burgundy
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slider_azan_volume")
                    )
                    Text(
                        text = "এই ভলিউম শুধুমাত্র আযানের অডিওর জন্য প্রযোজ্য (ফোনের সিস্টেম ভলিউম পরিবর্তন হবে না)।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isPlayingFajr = uiState.playingPreviewPrayer == AzanPrayer.FAJR
                        val isPlayingRegular = uiState.playingPreviewPrayer != null &&
                            uiState.playingPreviewPrayer != AzanPrayer.FAJR

                        OutlinedButton(
                            onClick = {
                                if (isPlayingFajr) onStopTestAzan() else onPlayTestAzan(AzanPrayer.FAJR)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_fajr_audio_button")
                        ) {
                            Icon(
                                imageVector = if (isPlayingFajr) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = Burgundy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPlayingFajr) "বন্ধ (ফজর)" else "টেস্ট ফজর",
                                color = Burgundy
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                if (isPlayingRegular) onStopTestAzan() else onPlayTestAzan(AzanPrayer.DHUHR)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_regular_audio_button")
                        ) {
                            Icon(
                                imageVector = if (isPlayingRegular) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = Burgundy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPlayingRegular) "বন্ধ (আযান)" else "টেস্ট আযান",
                                color = Burgundy
                            )
                        }
                    }
                }
            }

            // 5 Individual Prayer Controls
            item {
                LiquidGlassCard(
                    cornerRadius = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "৫ ওয়াক্ত নামাজের আলাদা নিয়ন্ত্রণ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    AzanPrayer.entries.forEachIndexed { idx, prayer ->
                        val prayerTime = uiState.todayPrayerTimes.timeFor(prayer)
                        val formattedTime = BengaliNumbers.formatTime(prayerTime, prefs.use24HourFormat)
                        val audioFileName = AzanAudioMapper.audioFileNameForPrayer(prayer)
                        val isPrayerEnabled = prefs.isIndividualPrayerEnabled(prayer)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${prayer.nameBengali} (${prayer.nameEnglish})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Burgundy
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Burgundy.copy(alpha = 0.10f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.MusicNote,
                                            contentDescription = null,
                                            tint = Burgundy,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = audioFileName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Burgundy
                                        )
                                    }
                                }
                            }

                            Switch(
                                checked = isPrayerEnabled,
                                onCheckedChange = { onTogglePrayerAzan(prayer, it) },
                                modifier = Modifier.testTag("azan_switch_${prayer.id}")
                            )
                        }

                        if (idx < AzanPrayer.entries.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            currentMode = prefs.locationMode,
            currentDistrictId = prefs.selectedDistrictId,
            currentLatitude = loc.latitude,
            currentLongitude = loc.longitude,
            isFetchingGps = uiState.isFetchingGps,
            gpsStatusMessage = uiState.gpsStatusMessage,
            onRequestGps = onRequestGps,
            onGpsPermissionDenied = onGpsPermissionDenied,
            onSelectDistrict = onSelectDistrict,
            onSelectGlobalCity = onSelectGlobalCity,
            onSaveCustomCoordinates = onSaveCustomCoordinates,
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showCalcDialog) {
        AlertDialog(
            onDismissRequest = { showCalcDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("হিসাব পদ্ধতি ও মাজহাব", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "নামাজের হিসাব পদ্ধতি",
                        style = MaterialTheme.typography.labelLarge,
                        color = Burgundy
                    )
                    PrayerCalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCalculationMethod(method) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.calculationMethod == method,
                                onClick = { onSelectCalculationMethod(method) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(method.displayNameEnglish, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "আসর নামাজের মাজহাব",
                        style = MaterialTheme.typography.labelLarge,
                        color = Burgundy
                    )
                    AsrJuristicMethod.entries.forEach { asr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectAsrMethod(asr) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.asrJuristicMethod == asr,
                                onClick = { onSelectAsrMethod(asr) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(asr.displayNameEnglish, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCalcDialog = false }) {
                    Text("সম্পন্ন")
                }
            }
        )
    }
}
