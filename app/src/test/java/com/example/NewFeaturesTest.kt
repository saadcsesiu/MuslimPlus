package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.domain.calendar.HijriCalendar
import com.example.domain.fasting.FastingReminderEngine
import com.example.domain.fasting.FastingReminderTiming
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.AzanAudioMapper
import com.example.domain.prayer.AzanPrayer
import com.example.domain.prayer.GeoLocation
import com.example.domain.prayer.LocationPrayerCalculator
import com.example.domain.prayer.PrayerCalculationEngine
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.qibla.QiblaCalculator
import com.example.notifications.BootAndTimeChangeReceiver
import com.example.notifications.PrayerAlarmScheduler
import com.example.ui.screens.AzanSettingsScreen
import com.example.ui.screens.FastingReminderScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.theme.MuslimPlusTheme
import com.example.ui.viewmodel.FeatureExtrasUiState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class NewFeaturesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `mandatory MP3 audio mapping strictly assigns fajr mp3 to Fajr and ajan mp3 to other 4 prayers`() {
        assertEquals(R.raw.fajr, AzanAudioMapper.rawResForPrayer(AzanPrayer.FAJR))
        assertEquals("fajr.mp3", AzanAudioMapper.audioFileNameForPrayer(AzanPrayer.FAJR))

        val regularPrayers = listOf(
            AzanPrayer.DHUHR,
            AzanPrayer.ASR,
            AzanPrayer.MAGHRIB,
            AzanPrayer.ISHA
        )
        regularPrayers.forEach { prayer ->
            assertEquals("Wrong raw res for $prayer", R.raw.ajan, AzanAudioMapper.rawResForPrayer(prayer))
            assertEquals("Wrong file name for $prayer", "ajan.mp3", AzanAudioMapper.audioFileNameForPrayer(prayer))
        }
    }

    @Test
    fun `individual prayer toggles are independent and master switch overrides without mutating individual flags`() {
        val prefs = UserPreferences(
            masterAzanEnabled = true,
            fajrAzanEnabled = true,
            dhuhrAzanEnabled = false,
            asrAzanEnabled = true,
            maghribAzanEnabled = false,
            ishaAzanEnabled = true
        )
        assertTrue(prefs.isAzanEnabledFor(AzanPrayer.FAJR))
        assertFalse(prefs.isAzanEnabledFor(AzanPrayer.DHUHR))
        assertTrue(prefs.isAzanEnabledFor(AzanPrayer.ASR))
        assertFalse(prefs.isAzanEnabledFor(AzanPrayer.MAGHRIB))
        assertTrue(prefs.isAzanEnabledFor(AzanPrayer.ISHA))

        val masterOff = prefs.copy(masterAzanEnabled = false)
        AzanPrayer.entries.forEach { prayer ->
            assertFalse(masterOff.isAzanEnabledFor(prayer))
        }
        // Individual settings preserved
        assertTrue(masterOff.isIndividualPrayerEnabled(AzanPrayer.FAJR))
        assertFalse(masterOff.isIndividualPrayerEnabled(AzanPrayer.DHUHR))
    }

    @Test
    fun `ayyam al beed identifies 13th 14th and 15th of every Hijri month accurately`() {
        val start = LocalDate.of(2026, 1, 1)
        val ayyamDays = FastingReminderEngine.upcomingFastingDays(
            fromDate = start,
            daysAhead = 60,
            hijriAdjustmentDays = 0,
            includeAyyamAlBeed = true,
            includeMondayThursday = false
        )
        assertTrue(ayyamDays.isNotEmpty())
        ayyamDays.forEach { info ->
            assertTrue(info.isAyyamAlBeed)
            assertFalse(info.isMondayOrThursday)
            assertTrue(info.hijriDate.day in 13..15)
        }
        // First three consecutive Ayyam al-Beed days should be 13, 14, 15 of the same Hijri month
        val firstMonthGroup = ayyamDays.take(3)
        assertEquals(listOf(13, 14, 15), firstMonthGroup.map { it.hijriDate.day })
    }

    @Test
    fun `monday and thursday fasting reminder identifies only mondays and thursdays when ayyam disabled`() {
        val start = LocalDate.of(2026, 12, 1)
        val monThuDays = FastingReminderEngine.upcomingFastingDays(
            fromDate = start,
            daysAhead = 21,
            hijriAdjustmentDays = 0,
            includeAyyamAlBeed = false,
            includeMondayThursday = true
        )
        assertEquals(6, monThuDays.size)
        monThuDays.forEach { info ->
            assertTrue(
                info.fastDate.dayOfWeek == DayOfWeek.MONDAY ||
                    info.fastDate.dayOfWeek == DayOfWeek.THURSDAY
            )
            assertFalse(info.isAyyamAlBeed)
        }
    }

    @Test
    fun `fasting reminder trigger respects advance evening timing and before suhoor timing`() {
        val dhakaLoc = LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences())
        val now = ZonedDateTime.of(2026, 12, 1, 10, 0, 0, 0, dhakaLoc.zoneId)

        val eveningReminder = FastingReminderEngine.nextReminderTrigger(
            now = now,
            location = dhakaLoc,
            method = PrayerCalculationMethod.KARACHI,
            asrMethod = AsrJuristicMethod.HANAFI,
            hijriAdjustmentDays = 0,
            includeAyyamAlBeed = true,
            includeMondayThursday = true,
            timing = FastingReminderTiming.EVENING_BEFORE,
            eveningHour = 20,
            eveningMinute = 30,
            beforeSuhoorMinutes = 45
        )
        assertNotNull(eveningReminder)
        assertEquals(eveningReminder!!.fastDay.fastDate.minusDays(1), eveningReminder.triggerAt.toLocalDate())
        assertEquals(20, eveningReminder.triggerAt.hour)
        assertEquals(30, eveningReminder.triggerAt.minute)

        val suhoorReminder = FastingReminderEngine.nextReminderTrigger(
            now = now,
            location = dhakaLoc,
            method = PrayerCalculationMethod.KARACHI,
            asrMethod = AsrJuristicMethod.HANAFI,
            hijriAdjustmentDays = 0,
            includeAyyamAlBeed = true,
            includeMondayThursday = true,
            timing = FastingReminderTiming.BEFORE_SUHOOR,
            eveningHour = 20,
            eveningMinute = 0,
            beforeSuhoorMinutes = 45
        )
        assertNotNull(suhoorReminder)
        assertEquals(suhoorReminder!!.fastDay.fastDate, suhoorReminder.triggerAt.toLocalDate())
    }

    @Test
    fun `location prayer calculator supports multiple global locations and matches Dhaka engine`() {
        val date = LocalDate.of(2026, 6, 15)
        val dhaka = LocationPrayerCalculator.resolveEffectiveLocation(UserPreferences())
        val dhakaCalc = LocationPrayerCalculator.calculateForLocation(date, dhaka)
        val engineCalc = PrayerCalculationEngine.calculateSchedule(date, com.example.data.model.BangladeshDistricts.defaultDistrict)
        assertEquals(engineCalc.fajrStart, dhakaCalc.fajr)
        assertEquals(engineCalc.dhuhrStart, dhakaCalc.dhuhr)
        assertEquals(engineCalc.maghribAndIftar, dhakaCalc.maghrib)

        val globalLocations = listOf(
            GeoLocation("লন্ডন", "London", 51.5074, -0.1278, ZoneId.of("Europe/London")),
            GeoLocation("নিউ ইয়র্ক", "New York", 40.7128, -74.0060, ZoneId.of("America/New_York")),
            GeoLocation("মক্কা", "Makkah", 21.4225, 39.8262, ZoneId.of("Asia/Riyadh"))
        )
        globalLocations.forEach { loc ->
            val times = LocationPrayerCalculator.calculateForLocation(
                date = date,
                location = loc,
                method = PrayerCalculationMethod.MWL,
                asrMethod = AsrJuristicMethod.SHAFI_STANDARD
            )
            assertTrue("${loc.labelEnglish} Fajr < Sunrise", times.fajr.isBefore(times.sunrise))
            assertTrue("${loc.labelEnglish} Sunrise < Dhuhr", times.sunrise.isBefore(times.dhuhr))
            assertTrue("${loc.labelEnglish} Dhuhr < Asr", times.dhuhr.isBefore(times.asr))
            assertTrue("${loc.labelEnglish} Asr < Maghrib", times.asr.isBefore(times.maghrib))
            assertTrue("${loc.labelEnglish} Maghrib < Isha", times.maghrib.isBefore(times.isha))
        }
    }

    @Test
    fun `qibla calculator computes accurate bearings and Kaaba distances`() {
        // Dhaka -> ~277.6 degrees (WNW)
        val dhakaBearing = QiblaCalculator.calculateQiblaBearingDegrees(23.8103, 90.4125)
        assertTrue("Dhaka bearing was $dhakaBearing", dhakaBearing in 275.0..280.0)

        // London -> ~119 degrees (ESE)
        val londonBearing = QiblaCalculator.calculateQiblaBearingDegrees(51.5074, -0.1278)
        assertTrue("London bearing was $londonBearing", londonBearing in 116.0..122.0)

        // New York -> ~58.5 degrees (ENE)
        val nyBearing = QiblaCalculator.calculateQiblaBearingDegrees(40.7128, -74.0060)
        assertTrue("New York bearing was $nyBearing", nyBearing in 55.0..62.0)

        // Alignment check within +/-5 degrees
        assertTrue(QiblaCalculator.isAlignedWithQibla(275.0, 277.6))
        assertFalse(QiblaCalculator.isAlignedWithQibla(180.0, 277.6))

        val dhakaDistance = QiblaCalculator.calculateDistanceKm(23.8103, 90.4125)
        assertTrue("Distance from Dhaka was $dhakaDistance", dhakaDistance in 5100.0..5300.0)
    }

    @Test
    fun `preferences repository persists azan volume individual prayer toggles and deduplication`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PreferencesRepository(context)

        repo.updateAzanVolume(0.42f)
        repo.updateMasterAzanEnabled(true)
        repo.updatePrayerAzanEnabled(AzanPrayer.ASR, false)
        repo.updateFastingRemindersEnabled(true)

        val saved = repo.userPreferencesFlow.first()
        assertEquals(0.42f, saved.azanVolume, 0.001f)
        assertTrue(saved.masterAzanEnabled)
        assertFalse(saved.isAzanEnabledFor(AzanPrayer.ASR))
        assertTrue(saved.isAzanEnabledFor(AzanPrayer.FAJR))
        assertTrue(saved.fastingRemindersEnabled)

        assertTrue(repo.markPrayerTriggeredIfNew("2026-12-01_fajr"))
        assertFalse(repo.markPrayerTriggeredIfNew("2026-12-01_fajr"))
        assertTrue(repo.markPrayerTriggeredIfNew("2026-12-01_dhuhr"))

        assertTrue(repo.markFastingTriggeredIfNew("2026-12-03_MT"))
        assertFalse(repo.markFastingTriggeredIfNew("2026-12-03_MT"))
    }

    @Test
    fun `alarm scheduler schedules enabled prayer alarms and fasting alarm and boot receiver runs cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(AlarmManager::class.java)!!
        val shadowAlarm = shadowOf(alarmManager)

        val prefs = UserPreferences(
            masterAzanEnabled = true,
            fajrAzanEnabled = true,
            dhuhrAzanEnabled = false,
            asrAzanEnabled = true,
            maghribAzanEnabled = true,
            ishaAzanEnabled = false,
            fastingRemindersEnabled = true
        )
        val now = ZonedDateTime.of(2026, 12, 1, 1, 0, 0, 0, PrayerCalculationEngine.DHAKA_ZONE)
        PrayerAlarmScheduler.rescheduleAll(context, prefs, now)

        // 3 enabled prayers (Fajr, Asr, Maghrib) + 1 fasting reminder = 4 alarms
        assertEquals(4, shadowAlarm.scheduledAlarms.size)

        // Turning off Master Azan & Fasting cancels alarms
        PrayerAlarmScheduler.rescheduleAll(
            context,
            prefs.copy(masterAzanEnabled = false, fastingRemindersEnabled = false),
            now
        )
        assertEquals(0, shadowAlarm.scheduledAlarms.size)

        // Reboot & timezone change receiver handles broadcasts without crashing
        val receiver = BootAndTimeChangeReceiver()
        receiver.onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
        receiver.onReceive(context, Intent(Intent.ACTION_TIMEZONE_CHANGED))
    }

    @Test
    fun `new feature screens render key controls and accessibility tags`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                FastingReminderScreen(
                    uiState = FeatureExtrasUiState(),
                    onToggleFastingReminders = {},
                    onToggleAyyamAlBeed = {},
                    onToggleMondayThursday = {},
                    onSelectTiming = {},
                    onSetEveningTime = { _, _ -> },
                    onSetBeforeSuhoorMinutes = {},
                    onSendTestNotification = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("fasting_summary_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_fasting_master").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_ayyam_al_beed").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_monday_thursday").assertIsDisplayed()
    }

    @Test
    fun `azan screen displays all 5 independent prayer controls and audio filenames`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                AzanSettingsScreen(
                    uiState = FeatureExtrasUiState(),
                    onRequestGps = {},
                    onGpsPermissionDenied = {},
                    onSelectDistrict = {},
                    onSelectGlobalCity = {},
                    onSaveCustomCoordinates = { _, _, _, _ -> },
                    onSelectCalculationMethod = {},
                    onSelectAsrMethod = {},
                    onToggleMasterAzan = {},
                    onTogglePrayerAzan = { _, _ -> },
                    onVolumeChange = {},
                    onPlayTestAzan = {},
                    onStopTestAzan = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("মাস্টার আযান সিস্টেম (Master ON/OFF)"))
        composeTestRule.onNodeWithTag("switch_azan_master").assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_azan_volume").assertIsDisplayed()

        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("fajr.mp3"))
        composeTestRule.onNodeWithText("fajr.mp3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("azan_switch_fajr").assertIsDisplayed()
        composeTestRule.onNodeWithTag("azan_switch_dhuhr").assertIsDisplayed()
        composeTestRule.onNodeWithTag("azan_switch_asr").assertIsDisplayed()
        composeTestRule.onNodeWithTag("azan_switch_maghrib").assertIsDisplayed()
        composeTestRule.onNodeWithTag("azan_switch_isha").assertIsDisplayed()
    }

    @Test
    fun `qibla screen renders compass card and graceful fallback when sensor unavailable`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                QiblaCompassScreen(
                    uiState = FeatureExtrasUiState(),
                    onRequestGps = {},
                    onGpsPermissionDenied = {},
                    onSelectDistrict = {},
                    onSelectGlobalCity = {},
                    onSaveCustomCoordinates = { _, _, _, _ -> },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("qibla_compass_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("qibla_gps_button").assertIsDisplayed()
    }
}
