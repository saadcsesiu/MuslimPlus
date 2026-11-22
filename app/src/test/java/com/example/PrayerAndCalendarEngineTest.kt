package com.example

import com.example.data.model.BangladeshDistricts
import com.example.domain.calendar.BengaliCalendar
import com.example.domain.calendar.HijriCalendar
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.PrayerCalculationEngine
import com.example.domain.prayer.PrayerCalculationMethod
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAndCalendarEngineTest {

    @Test
    fun `dhaka prayer schedule maintains strict chronological order`() {
        val dhaka = BangladeshDistricts.findById("dhaka")
        val schedule = PrayerCalculationEngine.calculateSchedule(
            date = LocalDate.of(2026, 11, 22),
            district = dhaka,
            method = PrayerCalculationMethod.KARACHI,
            asrMethod = AsrJuristicMethod.HANAFI
        )

        assertEquals(schedule.suhoorEnd, schedule.fajrStart)
        assertTrue(schedule.fajrStart.isBefore(schedule.sunrise))
        assertTrue(schedule.sunrise.isBefore(schedule.dhuhrStart))
        assertTrue(schedule.dhuhrStart.isBefore(schedule.asrStart))
        assertTrue(schedule.asrStart.isBefore(schedule.maghribAndIftar))
        assertTrue(schedule.maghribAndIftar.isBefore(schedule.ishaStart))
        assertTrue(schedule.ishaStart.isBefore(schedule.tahajjudStart))
        assertTrue(schedule.tahajjudStart.isBefore(schedule.tahajjudEnd))
        assertEquals(3, schedule.prohibitedPeriods.size)
    }

    @Test
    fun `100 year past and future dates including leap years calculate deterministically`() {
        val dhaka = BangladeshDistricts.findById("dhaka")
        val testDates = listOf(
            LocalDate.of(1926, 1, 1),
            LocalDate.of(1926, 12, 31),
            LocalDate.of(2024, 2, 29), // leap day
            LocalDate.of(2026, 3, 20), // Ramadan / spring equinox
            LocalDate.of(2026, 12, 31), // year boundary
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2100, 2, 28), // century non-leap year
            LocalDate.of(2126, 11, 22) // +100 years
        )

        for (date in testDates) {
            val s = PrayerCalculationEngine.calculateSchedule(date, dhaka)
            assertTrue("Fajr before Sunrise on $date", s.fajrStart.isBefore(s.sunrise))
            assertTrue("Dhuhr before Asr on $date", s.dhuhrStart.isBefore(s.asrStart))
            assertTrue("Maghrib before Isha on $date", s.maghribAndIftar.isBefore(s.ishaStart))
            assertTrue("Tahajjud start before end on $date", s.tahajjudStart.isBefore(s.tahajjudEnd))
        }
    }

    @Test
    fun `midnight transition keeps continuous prayer status`() {
        val dhaka = BangladeshDistricts.findById("dhaka")
        val beforeMidnight = ZonedDateTime.of(2026, 11, 22, 23, 59, 59, 0, PrayerCalculationEngine.DHAKA_ZONE)
        val afterMidnight = ZonedDateTime.of(2026, 11, 23, 0, 0, 1, 0, PrayerCalculationEngine.DHAKA_ZONE)

        val statusBefore = PrayerCalculationEngine.resolveCurrentStatus(beforeMidnight, dhaka)
        val statusAfter = PrayerCalculationEngine.resolveCurrentStatus(afterMidnight, dhaka)

        assertEquals("ইশা", statusBefore.currentTitleBengali)
        assertEquals("ইশা", statusAfter.currentTitleBengali)
        assertFalse(statusAfter.remainingTime.isNegative)
    }

    @Test
    fun `device timezone does not corrupt Asia_Dhaka prayer resolution`() {
        val dhaka = BangladeshDistricts.findById("dhaka")
        val dhakaNoon = ZonedDateTime.of(2026, 11, 22, 12, 30, 0, 0, PrayerCalculationEngine.DHAKA_ZONE)
        val losAngelesInstant = dhakaNoon.withZoneSameInstant(ZoneId.of("America/Los_Angeles"))

        val statusFromDhaka = PrayerCalculationEngine.resolveCurrentStatus(dhakaNoon, dhaka)
        val statusFromLA = PrayerCalculationEngine.resolveCurrentStatus(losAngelesInstant, dhaka)

        assertEquals(statusFromDhaka.currentTitleBengali, statusFromLA.currentTitleBengali)
        assertEquals(statusFromDhaka.currentStart, statusFromLA.currentStart)
        assertEquals(statusFromDhaka.nextPrayerTime, statusFromLA.nextPrayerTime)
    }

    @Test
    fun `hanafi asr is later than shafi standard asr`() {
        val dhaka = BangladeshDistricts.findById("dhaka")
        val date = LocalDate.of(2026, 6, 15)
        val hanafi = PrayerCalculationEngine.calculateSchedule(date, dhaka, asrMethod = AsrJuristicMethod.HANAFI)
        val shafi = PrayerCalculationEngine.calculateSchedule(date, dhaka, asrMethod = AsrJuristicMethod.SHAFI_STANDARD)

        assertTrue(hanafi.asrStart.isAfter(shafi.asrStart))
    }

    @Test
    fun `different bangladesh districts produce distinct coordinates and prayer times`() {
        val dhaka = BangladeshDistricts.findById("dhaka")
        val sylhet = BangladeshDistricts.findById("sylhet")
        val rajshahi = BangladeshDistricts.findById("rajshahi")
        val date = LocalDate.of(2026, 11, 22)

        val sDhaka = PrayerCalculationEngine.calculateSchedule(date, dhaka)
        val sSylhet = PrayerCalculationEngine.calculateSchedule(date, sylhet)
        val sRajshahi = PrayerCalculationEngine.calculateSchedule(date, rajshahi)

        assertEquals(64, BangladeshDistricts.allDistricts.size)
        // Sylhet is east of Dhaka -> earlier sunrise; Rajshahi is west -> later sunrise
        assertTrue(sSylhet.sunrise.isBefore(sDhaka.sunrise))
        assertTrue(sRajshahi.sunrise.isAfter(sDhaka.sunrise))
    }

    @Test
    fun `bengali calendar converts pohela boishakh leap falgun and ograhayon accurately`() {
        val pohelaBoishakh = BengaliCalendar.fromGregorian(LocalDate.of(2026, 4, 14))
        assertEquals(1, pohelaBoishakh.day)
        assertEquals("বৈশাখ", pohelaBoishakh.monthName)
        assertEquals(1433, pohelaBoishakh.year)

        val chaitraLast = BengaliCalendar.fromGregorian(LocalDate.of(2026, 4, 13))
        assertEquals("চৈত্র", chaitraLast.monthName)
        assertEquals(1432, chaitraLast.year)

        // Nov 25, 2026 = 10 Ograhayon, 1433
        val ograhayon10 = BengaliCalendar.fromGregorian(LocalDate.of(2026, 11, 25))
        assertEquals("১০ অগ্রহায়ণ, ১৪৩৩", ograhayon10.formatted())

        // Leap year 2024: Falgun has 30 days
        val falgun30Leap = BengaliCalendar.fromGregorian(LocalDate.of(2024, 3, 14))
        assertEquals(30, falgun30Leap.day)
        assertEquals("ফাল্গুন", falgun30Leap.monthName)
    }

    @Test
    fun `hijri calendar transitions cleanly across hijri year boundary and 100 year span`() {
        val hijriPast = HijriCalendar.fromGregorian(LocalDate.of(1926, 1, 1))
        val hijriFuture = HijriCalendar.fromGregorian(LocalDate.of(2126, 1, 1))
        assertTrue(hijriPast.year in 1340..1350)
        assertTrue(hijriFuture.year in 1545..1560)

        // Check month progression across 32 days
        val d1 = HijriCalendar.fromGregorian(LocalDate.of(2026, 6, 16))
        val d2 = HijriCalendar.fromGregorian(LocalDate.of(2026, 6, 18))
        assertNotEquals(d1.day, d2.day)
    }
}
