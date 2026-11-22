package com.example.domain.calendar

import java.time.LocalDate
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val monthIndex: Int,
    val monthNameBengali: String,
    val year: Int
) {
    fun formatted(): String {
        return "${BengaliNumbers.toBengaliDigits(day)} $monthNameBengali, ${BengaliNumbers.toBengaliDigits(year)} হিজরী"
    }
}

/**
 * Offline Tabular Islamic (Kuwaiti/Civil) Calendar conversion.
 * Deterministic across +/- 100+ years. Note: Astronomical / tabular Hijri dates may differ by
 * +/- 1-2 days from official local moon-sighting announcements.
 */
object HijriCalendar {

    private val HIJRI_MONTHS_BENGALI = listOf(
        "মহররম",
        "সফর",
        "রবিউল আউয়াল",
        "রবিউস সানি",
        "জমাদিউল আউয়াল",
        "জমাদিউস সানি",
        "রজব",
        "শাবান",
        "রমজান",
        "শাওয়াল",
        "জিলকদ",
        "জিলহজ"
    )

    fun fromGregorian(date: LocalDate, adjustmentDays: Int = 0): HijriDate {
        val adjustedDate = date.plusDays(adjustmentDays.toLong())
        val jd = gregorianToJulianDay(adjustedDate.year, adjustedDate.monthValue, adjustedDate.dayOfMonth)

        // Kuwaiti / Tabular Islamic algorithm
        var l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toLong()
        l = l - 10631 * n + 354
        val j = (floor((10985 - l) / 5316.0).toLong() * floor((50 * l) / 17719.0).toLong()) +
            (floor(l / 5670.0).toLong() * floor((43 * l) / 15238.0).toLong())
        l = l - (floor((30 - j) / 15.0).toLong() * floor((17719 * j) / 50.0).toLong()) -
            (floor(j / 16.0).toLong() * floor((15238 * j) / 43.0).toLong()) + 29
        val month = floor((24 * l) / 709.0).toInt()
        val day = (l - floor((709 * month) / 24.0).toLong()).toInt()
        val year = (30 * n + j - 30).toInt()

        val safeMonthIndex = (month - 1).coerceIn(0, 11)
        return HijriDate(
            day = day.coerceIn(1, 30),
            monthIndex = safeMonthIndex,
            monthNameBengali = HIJRI_MONTHS_BENGALI[safeMonthIndex],
            year = year
        )
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365L * y + y / 4 - y / 100 + y / 400 - 32045
    }
}
