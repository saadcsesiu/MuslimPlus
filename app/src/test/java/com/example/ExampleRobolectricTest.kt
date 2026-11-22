package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HadithRepository
import com.example.data.local.MuslimPlusDatabase
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImportantHadithScreen
import com.example.ui.screens.PrayerScheduleScreen
import com.example.ui.theme.MuslimPlusTheme
import com.example.ui.viewmodel.PrayerUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: MuslimPlusDatabase
    private lateinit var repository: HadithRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MuslimPlusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HadithRepository(db.hadithDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Muslim+`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Muslim+", appName)
    }

    @Test
    fun `hadith repository starts empty and supports unlimited add edit and selective delete`() = runTest {
        assertTrue(repository.allHadiths.first().isEmpty())

        val id1 = repository.addHadith("নিয়তের গুরুত্ব", "সকল আমল নিয়তের ওপর নির্ভরশীল।")
        val id2 = repository.addHadith("উত্তম চরিত্র", "তোমাদের মধ্যে সর্বোত্তম সেই, যে চরিত্রে সর্বোত্তম।")

        val listAfterAdd = repository.allHadiths.first()
        assertEquals(2, listAfterAdd.size)

        val item1 = repository.getHadithById(id1).first()!!
        repository.updateHadith(item1, "নিয়তের গুরুত্ব (সম্পাদিত)", "সকল আমল নিয়তের ওপর নির্ভরশীল — সহীহ বুখারী।")
        assertEquals("নিয়তের গুরুত্ব (সম্পাদিত)", repository.getHadithById(id1).first()?.heading)

        repository.deleteHadithById(id1)
        val listAfterDelete = repository.allHadiths.first()
        assertEquals(1, listAfterDelete.size)
        assertEquals(id2, listAfterDelete.first().id)
        assertEquals("উত্তম চরিত্র", listAfterDelete.first().heading)
    }

    @Test
    fun `home screen renders Muslim+ branding prayer card and date cards`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                HomeScreen(
                    uiState = PrayerUiState(),
                    onPrayerCardClick = {},
                    onSettingsClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Muslim+").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sonnet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("main_prayer_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bengali_date_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hijri_date_card").assertIsDisplayed()
    }

    @Test
    fun `prayer schedule screen displays required timeline items and dhaka notice`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                PrayerScheduleScreen(
                    uiState = PrayerUiState(),
                    onPreviousDay = {},
                    onNextDay = {},
                    onResetToday = {},
                    onGoToSettings = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Today's Prayer Schedule").assertIsDisplayed()
        composeTestRule.onNodeWithText("সাহরীর শেষ সময়:").assertIsDisplayed()
        composeTestRule.onNodeWithText("ফজর শুরু:").assertIsDisplayed()
        composeTestRule.onNodeWithText("তাহাজ্জুদ শেষ:").assertIsDisplayed()

        // Scroll LazyColumn to reveal the location notice item
        composeTestRule.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(
            "These prayer timings are applicable only for Dhaka district. To change your district, go to Settings."
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("prev_day_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("next_day_button").assertIsDisplayed()
    }

    @Test
    fun `dua screen expands card and reveals full pronunciation and meaning`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                DuaScreen()
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dua_card_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("উচ্চারণ:").assertIsDisplayed()
        composeTestRule.onNodeWithText("অর্থ:").assertIsDisplayed()
    }

    @Test
    fun `hadith screen shows empty state when no entries and displays add fab`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                ImportantHadithScreen(
                    hadiths = emptyList(),
                    onAddHadith = { _, _ -> },
                    onOpenHadith = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hadith_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("add_hadith_fab").assertIsDisplayed()
    }

    @Test
    fun `about us screen displays exact developer info and links`() {
        composeTestRule.setContent {
            MuslimPlusTheme {
                AboutUsScreen(onBack = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Saad Ibna Sarwar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Founder | Sonnet").assertIsDisplayed()
        composeTestRule.onNodeWithText("https://github.com/saadcsesiu").assertIsDisplayed()
        composeTestRule.onNodeWithText("@saad_tahsan").assertIsDisplayed()
    }
}
