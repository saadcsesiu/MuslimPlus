package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesRepository
import com.example.data.model.DuaData
import com.example.domain.qibla.QiblaCalculator
import com.example.ui.components.LiquidGlassCard
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PinnedDuasScreen
import com.example.ui.theme.MuslimPlusTheme
import com.example.ui.viewmodel.PrayerUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class DuaUpdateAndFloatingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `dua list preserves existing 5 duas and appends 63 verbatim pdf duas with duplicate 5`() {
        val allDuas = DuaData.duas
        assertEquals(68, allDuas.size)

        // Existing 1..5 preserved intact
        assertEquals(DuaData.existingDuas, allDuas.take(5))
        assertEquals(5, allDuas[4].id)
        assertEquals("5. ফজরের সালাতের পর (১ বার)", allDuas[4].heading)

        // PDF entry #5 keeps exact visible "5." numbering intentionally
        assertEquals(6, allDuas[5].id)
        assertEquals("5. ঘুমানোর দু‘আ:", allDuas[5].heading)
        assertTrue(allDuas[5].body.contains("আ-মানার রাসূলু বিমা- উনযিলা"))
        assertTrue(allDuas[5].body.contains("সূরা আল-মুলক পড়বে।"))

        // Arabic text preserved verbatim in PDF entries 20, 24, and 52
        val pdf20 = allDuas.first { it.id == 21 }
        assertTrue(pdf20.heading.startsWith("20."))
        assertTrue(pdf20.body.contains("(غفرانك)"))
        assertTrue(pdf20.body.contains("(الحمد لله الذي)"))

        val pdf24 = allDuas.first { it.id == 25 }
        assertTrue(pdf24.heading.startsWith("24."))
        assertTrue(pdf24.body.contains("(لا حَوْلَ ولا قُوَّةَ إلا بِاللهِ)"))

        val pdf52 = allDuas.first { it.id == 53 }
        assertTrue(pdf52.heading.startsWith("52."))
        assertTrue(
            pdf52.body.contains("رَّبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ وَأَعُوذُ بِكَ رَبِّ أَنْ يَحْضُرُونِ")
        )

        // Heading 66 & final entry 67
        val pdf66 = allDuas.first { it.id == 67 }
        assertEquals("66. পরিবার-পরিজনের নিরাপত্তার দোয়া:", pdf66.heading)

        val pdf67 = allDuas.last()
        assertEquals(68, pdf67.id)
        assertEquals("67. জানা-অজানা শিরক থেকে বাঁচার দোয়া:", pdf67.heading)
    }

    @Test
    fun `pinning multiple duas persists in preferences repository and unpins cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo1 = PreferencesRepository(context)

        assertTrue(repo1.userPreferencesFlow.first().pinnedDuaIds.isEmpty())

        repo1.togglePinnedDua(5)
        repo1.togglePinnedDua(6)
        repo1.togglePinnedDua(53)
        repo1.togglePinnedDua(68)

        val pinned = repo1.userPreferencesFlow.first().pinnedDuaIds
        assertEquals(setOf(5, 6, 53, 68), pinned)

        // New repository instance reads persisted pins from DataStore
        val repo2 = PreferencesRepository(context)
        assertEquals(setOf(5, 6, 53, 68), repo2.userPreferencesFlow.first().pinnedDuaIds)

        // Unpin single item cleanly
        repo2.togglePinnedDua(6)
        assertEquals(setOf(5, 53, 68), repo2.userPreferencesFlow.first().pinnedDuaIds)

        // Main Dua list remains unchanged in count and content
        assertEquals(68, DuaData.duas.size)
    }

    @Test
    fun `dua screen pins both duplicate 5 entries without removing them from main list`() {
        composeTestRule.setContent {
            var pinnedIds by remember { mutableStateOf(emptySet<Int>()) }
            MuslimPlusTheme {
                DuaScreen(
                    pinnedDuaIds = pinnedIds,
                    onTogglePinDua = { id ->
                        pinnedIds = if (id in pinnedIds) pinnedIds - id else pinnedIds + id
                    },
                    onOpenPinnedDuas = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("open_pinned_duas_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("পিন করা দোয়া").assertIsDisplayed()

        // Existing #5 and PDF #5 are both visible in the main list
        composeTestRule.onNodeWithText("5. ফজরের সালাতের পর (১ বার)").assertIsDisplayed()
        composeTestRule.onNodeWithText("5. ঘুমানোর দু‘আ:").assertIsDisplayed()

        // Pin both #5 entries
        composeTestRule.onNodeWithTag("dua_pin_button_5").performClick()
        composeTestRule.onNodeWithTag("dua_pin_button_6").performClick()
        composeTestRule.waitForIdle()

        // Count updates while both Duas remain displayed in the main list
        composeTestRule.onNodeWithText("পিন করা দোয়া (২)").assertIsDisplayed()
        composeTestRule.onNodeWithText("5. ফজরের সালাতের পর (১ বার)").assertIsDisplayed()
        composeTestRule.onNodeWithText("5. ঘুমানোর দু‘আ:").assertIsDisplayed()
    }

    @Test
    fun `pinned duas screen opens full reading sheet and synchronizes unpinning to empty state`() {
        composeTestRule.setContent {
            var pinnedIds by remember { mutableStateOf(setOf(5, 6)) }
            MuslimPlusTheme {
                PinnedDuasScreen(
                    pinnedDuaIds = pinnedIds,
                    onTogglePinDua = { id ->
                        pinnedIds = if (id in pinnedIds) pinnedIds - id else pinnedIds + id
                    },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pinned_duas_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("মোট ২টি পিন করা দোয়া").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pinned_dua_card_5").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pinned_dua_card_6").assertIsDisplayed()

        // Expand PDF #5 and open full reading sheet
        composeTestRule.onNodeWithTag("pinned_dua_card_6").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pinned_dua_read_full_6").performClick()
        composeTestRule.waitForIdle()

        // Unpin inside the reading sheet
        composeTestRule.onNodeWithTag("dua_sheet_pin_button_6").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("মোট ১টি পিন করা দোয়া").assertIsDisplayed()
    }

    @Test
    fun `pinned duas screen shows empty state when last dua is unpinned`() {
        composeTestRule.setContent {
            var pinnedIds by remember { mutableStateOf(setOf(6)) }
            MuslimPlusTheme {
                PinnedDuasScreen(
                    pinnedDuaIds = pinnedIds,
                    onTogglePinDua = { id ->
                        pinnedIds = if (id in pinnedIds) pinnedIds - id else pinnedIds + id
                    },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pinned_dua_unpin_6").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pinned_duas_empty").assertIsDisplayed()
        composeTestRule.onNodeWithText("কোনো দোয়া পিন করা হয়নি").assertIsDisplayed()
    }

    @Test
    fun `qibla calculator verifies kaaba coordinates dhaka bearing distance and angle wrapping`() {
        assertEquals(21.422487, QiblaCalculator.KAABA_LATITUDE, 1e-6)
        assertEquals(39.826206, QiblaCalculator.KAABA_LONGITUDE, 1e-6)

        val dhakaBearing = QiblaCalculator.calculateQiblaBearingDegrees(23.8103, 90.4125)
        assertTrue("Expected Dhaka Qibla bearing near 277.5°, got $dhakaBearing", dhakaBearing in 276.0..279.0)

        val dhakaDistance = QiblaCalculator.calculateDistanceKm(23.8103, 90.4125)
        assertTrue("Expected Dhaka-Kaaba distance near 5185 km, got $dhakaDistance", dhakaDistance in 5150.0..5220.0)

        assertEquals(20.0, QiblaCalculator.shortestAngularDifference(350.0, 10.0), 1e-4)
        assertEquals(-20.0, QiblaCalculator.shortestAngularDifference(10.0, 350.0), 1e-4)
        assertTrue(QiblaCalculator.isAlignedWithQibla(276.0, 277.5, toleranceDeg = 5.0))
        assertFalse(QiblaCalculator.isAlignedWithQibla(260.0, 277.5, toleranceDeg = 5.0))
    }

    @Test
    fun `floating cards render cleanly with floating enabled and disabled`() {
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
                LiquidGlassCard(
                    enableFloating = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Static Card Check")
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("main_prayer_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Static Card Check").assertIsDisplayed()
    }
}
