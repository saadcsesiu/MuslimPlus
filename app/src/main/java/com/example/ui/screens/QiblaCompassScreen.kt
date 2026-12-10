package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.prayer.GlobalCityPreset
import com.example.domain.qibla.QiblaCalculator
import com.example.notifications.NotificationHelper
import com.example.sensors.rememberCompassState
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassScreen(
    uiState: FeatureExtrasUiState,
    onRequestGps: () -> Unit,
    onGpsPermissionDenied: () -> Unit,
    onSelectDistrict: (String) -> Unit,
    onSelectGlobalCity: (GlobalCityPreset) -> Unit,
    onSaveCustomCoordinates: (Double, Double, String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val loc = uiState.effectiveLocation
    val compassState = rememberCompassState(loc.latitude, loc.longitude)

    var showLocationSheet by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRequestGps() else onGpsPermissionDenied()
    }

    val isAligned = compassState.hasCompassSensor &&
        QiblaCalculator.isAlignedWithQibla(
            compassState.azimuthTrueNorthDegrees.toDouble(),
            uiState.qiblaBearingDegrees
        )
    val deltaDegrees = QiblaCalculator.shortestAngularDifference(
        compassState.azimuthTrueNorthDegrees.toDouble(),
        uiState.qiblaBearingDegrees
    )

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("qibla_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "কিবলা কম্পাস",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(
                onClick = { showCalibrationDialog = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("qibla_calibration_help")
            ) {
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = "ক্যালিব্রেশন নির্দেশিকা",
                    tint = Burgundy
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Burgundy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = loc.labelBengali,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${"%.4f".format(Locale.US, loc.latitude)}°, ${"%.4f".format(Locale.US, loc.longitude)}° • " +
                                    "কাবা শরীফ থেকে ~${uiState.distanceToKaabaKm.roundToInt()} কি.মি.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!uiState.gpsStatusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.gpsStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Burgundy
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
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
                                .testTag("qibla_gps_button")
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("জিপিএস অবস্থান")
                        }
                        OutlinedButton(
                            onClick = { showLocationSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qibla_manual_location_button")
                        ) {
                            Text("অবস্থান বাছুন")
                        }
                    }
                }
            }

            if (compassState.needsCalibration) {
                item {
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qibla_calibration_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = Burgundy
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "কম্পাস সেন্সরের নির্ভুলতা কম — ফোনটি ৮ (∞) আকৃতিতে ঘুরিয়ে ক্যালিব্রেট করুন।",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = { showCalibrationDialog = true }) {
                                Text("গাইড")
                            }
                        }
                    }
                }
            }

            item {
                val compassDesc = stringResource(id = R.string.cd_qibla_compass)
                PremiumDarkGradientCard(
                    cornerRadius = 28.dp,
                    contentPadding = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qibla_compass_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "কিবলার দিক: ${"%.1f".format(Locale.US, uiState.qiblaBearingDegrees)}° ${uiState.qiblaCardinalBengali}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        if (compassState.hasCompassSensor) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isAligned) Burgundy else PureWhite.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = when {
                                        isAligned -> "🕋 সরাসরি কিবলামুখী!"
                                        deltaDegrees > 0 -> "ডানদিকে ${abs(deltaDegrees).roundToInt()}° ঘুরুন"
                                        else -> "বামদিকে ${abs(deltaDegrees).roundToInt()}° ঘুরুন"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Burgundy.copy(alpha = 0.30f)
                            ) {
                                Text(
                                    text = "এই ডিভাইসে কম্পাস সেন্সর নেই — প্রকৃত উত্তর (North) থেকে ${"%.1f".format(Locale.US, uiState.qiblaBearingDegrees)}° কোণে কিবলা",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .aspectRatio(1f)
                                .semantics { contentDescription = compassDesc },
                            contentAlignment = Alignment.Center
                        ) {
                            val dialRotation = if (compassState.hasCompassSensor) {
                                -compassState.azimuthTrueNorthDegrees
                            } else {
                                0f
                            }
                            val qiblaPointerAngle = uiState.qiblaBearingDegrees.toFloat() + dialRotation

                            QiblaCompassCanvas(
                                dialRotationDegrees = dialRotation,
                                qiblaPointerDegrees = qiblaPointerAngle,
                                isAligned = isAligned,
                                modifier = Modifier.fillMaxSize()
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "🕋",
                                    fontSize = 26.sp
                                )
                                Text(
                                    text = if (compassState.hasCompassSensor) {
                                        "${compassState.azimuthTrueNorthDegrees.roundToInt()}°"
                                    } else {
                                        "${uiState.qiblaBearingDegrees.roundToInt()}°"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Explore,
                                contentDescription = null,
                                tint = BurgundyRoseAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ফোনটি সমতল রেখে ধাতব বস্তু থেকে দূরে ব্যবহার করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkSecondaryText
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            currentMode = uiState.preferences.locationMode,
            currentDistrictId = uiState.preferences.selectedDistrictId,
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

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("কম্পাস ক্যালিব্রেশন গাইড", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "১. চুম্বক, কভারের ম্যাগনেট বা লোহার বস্তু থেকে দূরে সরুন।\n" +
                        "২. ফোনটি হাতে নিয়ে বাতাসে ইংরেজি '8' (∞) আকৃতিতে ৩-৪ বার ঘোরান।\n" +
                        "৩. এরপর ফোনটি সমতল করে ধরুন — কাঁটা সরাসরি কাবার দিকে নির্দেশ করবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) {
                    Text("বুঝেছি")
                }
            }
        )
    }
}

@Composable
private fun QiblaCompassCanvas(
    dialRotationDegrees: Float,
    qiblaPointerDegrees: Float,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer subtle ring
        drawCircle(
            color = if (isAligned) BurgundyRoseAccent else PureWhite.copy(alpha = 0.22f),
            radius = radius - 6.dp.toPx(),
            center = center,
            style = Stroke(width = if (isAligned) 3.dp.toPx() else 1.5.dp.toPx())
        )

        // Fixed device top reference tick
        drawLine(
            color = CreamWhite.copy(alpha = 0.55f),
            start = Offset(center.x, center.y - radius + 2.dp.toPx()),
            end = Offset(center.x, center.y - radius + 14.dp.toPx()),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Rotating compass dial ticks (0..350 every 15 deg)
        rotate(degrees = dialRotationDegrees, pivot = center) {
            for (deg in 0 until 360 step 15) {
                val rad = Math.toRadians((deg - 90).toDouble())
                val isCardinal = deg % 90 == 0
                val innerR = radius - (if (isCardinal) 24.dp.toPx() else 16.dp.toPx())
                val outerR = radius - 8.dp.toPx()
                val sx = center.x + (innerR * cos(rad)).toFloat()
                val sy = center.y + (innerR * sin(rad)).toFloat()
                val ex = center.x + (outerR * cos(rad)).toFloat()
                val ey = center.y + (outerR * sin(rad)).toFloat()

                drawLine(
                    color = when {
                        deg == 0 -> BurgundyRoseAccent
                        isCardinal -> CreamWhite
                        else -> PureWhite.copy(alpha = 0.28f)
                    },
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Qibla Kaaba pointer needle
        rotate(degrees = qiblaPointerDegrees, pivot = center) {
            val tipY = center.y - radius + 28.dp.toPx()
            val arrowPath = Path().apply {
                moveTo(center.x, tipY)
                lineTo(center.x - 11.dp.toPx(), tipY + 26.dp.toPx())
                lineTo(center.x, tipY + 18.dp.toPx())
                lineTo(center.x + 11.dp.toPx(), tipY + 26.dp.toPx())
                close()
            }
            drawPath(
                path = arrowPath,
                color = if (isAligned) Color(0xFFFFD580) else BurgundyRoseAccent
            )
            drawLine(
                color = if (isAligned) Color(0xFFFFD580) else BurgundyRoseAccent.copy(alpha = 0.85f),
                start = Offset(center.x, tipY + 18.dp.toPx()),
                end = Offset(center.x, center.y - 34.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
