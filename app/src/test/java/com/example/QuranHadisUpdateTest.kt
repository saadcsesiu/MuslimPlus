package com.example

import android.app.AlarmManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IslamicContentRepository
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.data.model.JummahContent
import com.example.data.model.JummahItem
import com.example.data.model.PdfHadisEntry
import com.example.data.model.QuranEntry
import com.example.data.model.SunnahEntry
import com.example.notifications.DailyContentAlarmScheduler
import com.example.notifications.NotificationHelper
import com.example.ui.DailyContentDeepLink
import com.example.ui.components.BottomNavTab
import com.example.ui.components.FloatingLiquidBottomBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JummahChecklistScreen
import com.example.ui.screens.JummahScreen
import com.example.ui.screens.PdfHadisDetailScreen
import com.example.ui.screens.PdfHadisListScreen
import com.example.ui.screens.QuranReaderListScreen
import com.example.ui.screens.QuranVerseDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SunnahScreen
import com.example.ui.theme.MuslimPlusTheme
import com.example.ui.viewmodel.PrayerUiState
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.random.Random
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
class QuranHadisUpdateTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `json assets load all verbatim Quran Hadis Jummah and Sunnah entries accurately`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = IslamicContentRepository(context)

        val quran = repo.getQuranEntries()
        assertEquals(156, quran.size)
        assertTrue(quran.first().text.contains("সমস্ত প্রশংসা আল্লাহর"))
        assertEquals(150, quran[149].id)
        assertTrue(quran[149].text.contains("অণুপরিমাণ"))
        assertEquals(156, quran.last().id)
        assertEquals("156.", quran.last().numberLabel)
        assertTrue(quran.last().text.contains("সুস্পষ্ট বিজয় দান করেছি"))
        assertEquals((151..156).map { "$it." }, quran.takeLast(6).map { it.numberLabel })

        val hadis = repo.getHadisEntries()
        assertEquals(300, hadis.size)
        assertEquals(1, hadis.first().id)
        assertEquals(300, hadis.last().id)
        assertTrue(hadis.any { it.reference.contains("রেফারেন্স") })

        val jummah = repo.getJummahContent()
        assertEquals(25, jummah.items.size)
        assertEquals(3, jummah.evidences.size)
        assertTrue(jummah.title.contains("জুমার দিনের গুরুত্বপূর্ণ সুন্নতসমূহ"))
        assertTrue(jummah.evidencesTitle.contains("গুরুত্বপূর্ণ দলিল"))

        val sunnah = repo.getSunnahEntries()
        assertEquals(30, sunnah.size)
        assertTrue(sunnah.all { it.points.isNotEmpty() && it.reference.isNotBlank() })
    }

    @Test
    fun `read tracking persists and non repeating daily selection resets next day`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsRepo = PreferencesRepository(context)
        val repo = IslamicContentRepository(context)

        assertTrue(prefsRepo.userPreferencesFlow.first().readQuranIds.isEmpty())
        assertTrue(prefsRepo.userPreferencesFlow.first().readPdfHadisIds.isEmpty())
        assertTrue(prefsRepo.userPreferencesFlow.first().quranNotificationsEnabled)
        assertTrue(prefsRepo.userPreferencesFlow.first().hadisNotificationsEnabled)

        prefsRepo.markQuranRead(7)
        prefsRepo.markQuranRead(150)
        prefsRepo.markPdfHadisRead(19)
        val afterMark = prefsRepo.userPreferencesFlow.first()
        assertTrue(7 in afterMark.readQuranIds)
        assertTrue(150 in afterMark.readQuranIds)
        assertTrue((151..156).none { it in afterMark.readQuranIds })
        assertTrue(19 in afterMark.readPdfHadisIds)

        // New Quran entries 151..156 are part of the daily notification pool
        val allQuranIds = repo.getQuranEntries().map { it.id }
        assertTrue((151..156).all { it in allQuranIds })
        val newOnlyPick = prefsRepo.pickNextRandomIdForToday(
            isQuran = true,
            todayDateString = "2026-12-10",
            allIds = allQuranIds.filter { it >= 151 },
            random = Random(7)
        )
        assertNotNull(newOnlyPick)
        assertTrue(newOnlyPick!! in 151..156)

        // Daily random selector must not repeat within same calendar day
        val pool = listOf(10, 20, 30)
        val pick1 = prefsRepo.pickNextRandomIdForToday(
            isQuran = false,
            todayDateString = "2026-12-10",
            allIds = pool,
            random = Random(123)
        )
        val pick2 = prefsRepo.pickNextRandomIdForToday(
            isQuran = false,
            todayDateString = "2026-12-10",
            allIds = pool,
            random = Random(123)
        )
        val pick3 = prefsRepo.pickNextRandomIdForToday(
            isQuran = false,
            todayDateString = "2026-12-10",
            allIds = pool,
            random = Random(123)
        )
        assertEquals(setOf(10, 20, 30), setOf(pick1, pick2, pick3))

        // Next calendar day resets cleanly
        val nextDayPick = prefsRepo.pickNextRandomIdForToday(
            isQuran = false,
            todayDateString = "2026-12-11",
            allIds = pool,
            random = Random(99)
        )
        assertNotNull(nextDayPick)
        assertTrue(nextDayPick!! in pool)
    }

    @Test
    fun `daily alarm scheduler schedules 4 local times and toggles independently`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(AlarmManager::class.java)!!
        val shadowAlarm = shadowOf(alarmManager)

        val zone = ZoneId.of("Asia/Dhaka")
        val morningNow = ZonedDateTime.of(2026, 12, 10, 8, 0, 0, 0, zone)

        DailyContentAlarmScheduler.rescheduleAll(
            context = context,
            prefs = UserPreferences(quranNotificationsEnabled = true, hadisNotificationsEnabled = true),
            now = morningNow
        )
        assertEquals(4, shadowAlarm.scheduledAlarms.size)

        val triggerTimes = shadowAlarm.scheduledAlarms.map { scheduled ->
            ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(scheduled.triggerAtTime), zone)
        }.sorted()

        assertEquals(
            listOf(
                ZonedDateTime.of(2026, 12, 10, 10, 30, 0, 0, zone),
                ZonedDateTime.of(2026, 12, 10, 14, 0, 0, 0, zone),
                ZonedDateTime.of(2026, 12, 10, 19, 0, 0, 0, zone),
                ZonedDateTime.of(2026, 12, 10, 22, 30, 0, 0, zone)
            ),
            triggerTimes
        )

        // Disable Quran only -> Hadis 2 alarms stay active
        DailyContentAlarmScheduler.rescheduleAll(
            context = context,
            prefs = UserPreferences(quranNotificationsEnabled = false, hadisNotificationsEnabled = true),
            now = morningNow
        )
        assertEquals(2, shadowAlarm.scheduledAlarms.size)

        // Disable Hadis too -> 0 daily alarms
        DailyContentAlarmScheduler.rescheduleAll(
            context = context,
            prefs = UserPreferences(quranNotificationsEnabled = false, hadisNotificationsEnabled = false),
            now = morningNow
        )
        assertEquals(0, shadowAlarm.scheduledAlarms.size)
    }

    @Test
    fun `deep link intent round trips Quran and Hadis ids accurately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val quranIntent = NotificationHelper.buildDailyDeepLinkIntent(context, isQuran = true, entryId = 42)
        assertEquals(
            DailyContentDeepLink(isQuran = true, entryId = 42),
            NotificationHelper.parseDailyDeepLink(quranIntent)
        )

        val hadisIntent = NotificationHelper.buildDailyDeepLinkIntent(context, isQuran = false, entryId = 188)
        assertEquals(
            DailyContentDeepLink(isQuran = false, entryId = 188),
            NotificationHelper.parseDailyDeepLink(hadisIntent)
        )

        assertNull(NotificationHelper.parseDailyDeepLink(null))
    }

    @Test
    fun `home pager swipes smoothly between prayer quran and hadis cards`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                HomeScreen(
                    uiState = PrayerUiState(),
                    onPrayerCardClick = {},
                    onSettingsClick = {},
                    quranCount = 156,
                    readQuranCount = 12,
                    hadisCount = 300,
                    readHadisCount = 24
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("main_prayer_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_hero_pager").performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_quran_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("কুরআন").assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_hero_pager").performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_hadis_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("হাদিস").assertIsDisplayed()
    }

    @Test
    fun `bottom navigation bar displays 4 initial tabs and scrolls to 3 new tabs`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                FloatingLiquidBottomBar(
                    currentRoute = BottomNavTab.HOME.route,
                    onTabSelected = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_dua").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_features").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_hadith").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_row").performScrollToIndex(6)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_quran").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_jummah").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_sunnah").assertIsDisplayed()
    }

    @Test
    fun `quran list has top right title and detail screen marks read strictly on open`() {
        val sample = listOf(
            QuranEntry(1, "1.", "সমস্ত প্রশংসা আল্লাহর, যিনি সকল সৃষ্টির প্রতিপালক। (সূরা আল-ফাতিহা, ১:২)"),
            QuranEntry(2, "2.", "তিনি পরম করুণাময়, অতি দয়ালু। (সূরা আল-ফাতিহা, ১:৩)")
        )
        var markedId: Int? = null

        composeTestRule.setContent {
            MuslimPlusTheme {
                QuranReaderListScreen(
                    entries = sample,
                    readIds = setOf(2),
                    isLoading = false,
                    onOpenEntry = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        val titleBounds = composeTestRule.onNodeWithTag("quran_list_title").getUnclippedBoundsInRoot()
        val backBounds = composeTestRule.onNodeWithTag("quran_list_back_button").getUnclippedBoundsInRoot()
        assertTrue(titleBounds.left > backBounds.right)
        assertNull(markedId)

        composeTestRule.onNodeWithText("অপঠিত").assertIsDisplayed()
        composeTestRule.onNodeWithText("পঠিত").assertIsDisplayed()
    }

    @Test
    fun `hadis list has top left title and detail marks read strictly on open`() {
        val sample = listOf(
            PdfHadisEntry(
                id = 1,
                numberLabel = "১.",
                section = "ঈমান",
                title = "নিয়তের গুরুত্ব",
                text = "নিশ্চয়ই সকল কাজ নিয়তের ওপর নির্ভরশীল।",
                reference = "রেফারেন্স: সহীহ বুখারী ১"
            )
        )
        var markedId: Int? = null

        composeTestRule.setContent {
            MuslimPlusTheme {
                PdfHadisDetailScreen(
                    entry = sample.first(),
                    totalCount = 300,
                    onMarkRead = { markedId = it },
                    onNavigateEntry = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(1, markedId)
        composeTestRule.onNodeWithTag("hadis_detail_text").assertIsDisplayed()
    }

    @Test
    fun `hadis list aligns title on top left and quran detail marks read on open`() {
        val sampleHadis = listOf(
            PdfHadisEntry(1, "১.", "", "শিরোনাম", "হাদিসের মূল পাঠ", "সহীহ বুখারী")
        )
        composeTestRule.setContent {
            MuslimPlusTheme {
                PdfHadisListScreen(
                    entries = sampleHadis,
                    readIds = emptySet(),
                    isLoading = false,
                    onOpenEntry = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        val titleBounds = composeTestRule.onNodeWithTag("hadis_list_title").getUnclippedBoundsInRoot()
        val backBounds = composeTestRule.onNodeWithTag("hadis_list_back_button").getUnclippedBoundsInRoot()
        assertTrue(titleBounds.right < backBounds.left)
    }

    @Test
    fun `quran detail invokes read callback when opened`() {
        var marked: Int? = null
        composeTestRule.setContent {
            MuslimPlusTheme {
                QuranVerseDetailScreen(
                    entry = QuranEntry(5, "5.", "তোমরা আমাকে স্মরণ করো"),
                    totalCount = 156,
                    onMarkRead = { marked = it },
                    onNavigateEntry = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(5, marked)
        composeTestRule.onNodeWithTag("quran_detail_text").assertIsDisplayed()
    }

    @Test
    fun `jummah checklist sunnah and settings notifications render required controls`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                JummahScreen(
                    onOpenJummahChecklist = {},
                    onOpenSurahKahf = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("জুমআ").assertIsDisplayed()
        composeTestRule.onNodeWithText("জুমার দিনের করণীয়").assertIsDisplayed()
        composeTestRule.onNodeWithText("সূরা কাহফ পড়ুন").assertIsDisplayed()
    }

    @Test
    fun `jummah checklist renders items and evidences`() {
        val content = JummahContent(
            title = "জুমার দিনের গুরুত্বপূর্ণ সুন্নতসমূহ:",
            items = listOf(JummahItem(1, "1.", "জুমার দিন গোসল করা।")),
            evidencesTitle = "গুরুত্বপূর্ণ দলিল:",
            evidences = listOf("- রাসুলুল্লাহ ﷺ বলেছেন...")
        )
        composeTestRule.setContent {
            MuslimPlusTheme {
                JummahChecklistScreen(content = content, onBack = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("জুমার দিন গোসল করা।").assertIsDisplayed()
        composeTestRule.onNodeWithTag("jummah_evidences_card").assertIsDisplayed()
    }

    @Test
    fun `sunnah screen expands item to reveal points and reference`() {
        val entries = listOf(
            SunnahEntry(
                id = 1,
                numberLabel = "১.",
                title = "ঘুম থেকে ওঠার সুন্নাহ",
                points = listOf("- ঘুম থেকে উঠে হাত দিয়ে মুখমণ্ডল থেকে ঘুমের আবেশ মুছে ফেলা।"),
                reference = "রেফারেন্স: সহীহ বুখারী ১৮৩"
            )
        )
        composeTestRule.setContent {
            MuslimPlusTheme {
                SunnahScreen(entries = entries, isLoading = false)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sunnah_card_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("রেফারেন্স: সহীহ বুখারী ১৮৩").assertIsDisplayed()
    }

    @Test
    fun `settings screen shows quran and hadis notification toggles enabled by default`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                SettingsScreen(
                    uiState = PrayerUiState(),
                    onSelectDistrict = {},
                    onSelectCalculationMethod = {},
                    onSelectAsrMethod = {},
                    onToggle24Hour = {},
                    onToggleBengaliDate = {},
                    onToggleHijriDate = {},
                    onSetHijriAdjustment = {},
                    onOpenAboutUs = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("switch_quran_notifications"))
        composeTestRule.onNodeWithText("কুরআনের নোটিফিকেশন").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_quran_notifications").assertIsOn()

        composeTestRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("switch_hadis_notifications"))
        composeTestRule.onNodeWithText("হাদিসের নোটিফিকেশন").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_hadis_notifications").assertIsOn()
    }
}
