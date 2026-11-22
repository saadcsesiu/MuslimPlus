package com.example.domain.calendar

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class BengaliDate(
    val day: Int,
    val monthIndex: Int,
    val monthName: String,
    val year: Int,
    val weekdayName: String
) {
    fun formatted(): String {
        return "${BengaliNumbers.toBengaliDigits(day)} $monthName, ${BengaliNumbers.toBengaliDigits(year)}"
    }
}

/**
 * Offline Bangla Academy Revised Calendar (Bangladesh standard) conversion.
 * Supports dates across +/- 100+ years accurately:
 * - Boishakh to Ashwin (months 0..5): 31 days each
 * - Kartik to Magh (months 6..9): 30 days each
 * - Falgun (month 10): 30 days if the corresponding Gregorian year (containing Feb/Mar) is leap, else 29 days
 * - Chaitra (month 11): 30 days
 * - Bangla Year starts on April 14 of the Gregorian year.
 */
object BengaliCalendar {

    private val BENGALI_MONTHS = listOf(
        "বৈশাখ",
        "জ্যৈষ্ঠ",
        "আষাঢ়",
        "শ্রাবণ",
        "ভাদ্র",
        "আশ্বিন",
        "কার্তিক",
        "অগ্রহায়ণ",
        "পৌষ",
        "মাঘ",
        "ফাল্গুন",
        "চৈত্র"
    )

    fun fromGregorian(date: LocalDate): BengaliDate {
        val gYear = date.year
        val pohelaBoishakhCurrent = LocalDate.of(gYear, 4, 14)

        val banglaYear: Int
        val startOfBanglaYear: LocalDate
        val falgunGregorianYear: Int

        if (!date.isBefore(pohelaBoishakhCurrent)) {
            banglaYear = gYear - 593
            startOfBanglaYear = pohelaBoishakhCurrent
            falgunGregorianYear = gYear + 1
        } else {
            banglaYear = gYear - 594
            startOfBanglaYear = LocalDate.of(gYear - 1, 4, 14)
            falgunGregorianYear = gYear
        }

        val isLeap = isGregorianLeapYear(falgunGregorianYear)
        val monthLengths = intArrayOf(
            31, 31, 31, 31, 31, 31, // Boishakh .. Ashwin
            30, 30, 30, 30,         // Kartik .. Magh
            if (isLeap) 30 else 29, // Falgun
            30                      // Chaitra
        )

        var remainingDays = ChronoUnit.DAYS.between(startOfBanglaYear, date).toInt()
        var monthIdx = 0
        while (monthIdx < 11 && remainingDays >= monthLengths[monthIdx]) {
            remainingDays -= monthLengths[monthIdx]
            monthIdx++
        }

        val banglaDay = remainingDays + 1
        return BengaliDate(
            day = banglaDay,
            monthIndex = monthIdx,
            monthName = BENGALI_MONTHS[monthIdx],
            year = banglaYear,
            weekdayName = BengaliNumbers.getBengaliWeekday(date.dayOfWeek)
        )
    }

    private fun isGregorianLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}
