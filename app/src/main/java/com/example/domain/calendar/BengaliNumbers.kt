package com.example.domain.calendar

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object BengaliNumbers {
    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(BENGALI_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun toBengaliDigitsPadded(number: Long): String {
        val formatted = String.format(Locale.US, "%02d", number)
        return toBengaliDigits(formatted)
    }

    fun formatDurationBengali(duration: Duration): String {
        val totalSeconds = duration.seconds.coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return "${toBengaliDigitsPadded(hours)}:${toBengaliDigitsPadded(minutes)}:${toBengaliDigitsPadded(seconds)}"
    }

    fun formatTime(time: ZonedDateTime, use24Hour: Boolean): String {
        return if (use24Hour) {
            val formatted = time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.US))
            toBengaliDigits(formatted)
        } else {
            val hour = time.hour
            val period = when {
                hour < 5 -> "রাত"
                hour < 6 -> "ভোর"
                hour < 12 -> "সকাল"
                hour < 15 -> "দুপুর"
                hour < 18 -> "বিকাল"
                hour < 20 -> "সন্ধ্যা"
                else -> "রাত"
            }
            val formatted = time.format(DateTimeFormatter.ofPattern("h:mm", Locale.US))
            "$period ${toBengaliDigits(formatted)}"
        }
    }

    fun formatTimeCompact(time: ZonedDateTime, use24Hour: Boolean): String {
        return if (use24Hour) {
            toBengaliDigits(time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.US)))
        } else {
            val h = if (time.hour % 12 == 0) 12 else time.hour % 12
            val m = String.format(Locale.US, "%02d", time.minute)
            val amPm = if (time.hour < 12) "AM" else "PM"
            "${toBengaliDigits(h)}:${toBengaliDigits(m)} $amPm"
        }
    }

    fun formatGregorianDateBengali(date: LocalDate): String {
        val months = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val day = toBengaliDigits(date.dayOfMonth)
        val month = months[date.monthValue - 1]
        val year = toBengaliDigits(date.year)
        val weekday = getBengaliWeekday(date.dayOfWeek)
        return "$weekday, $day $month $year"
    }

    fun getBengaliWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.SATURDAY -> "শনিবার"
        DayOfWeek.SUNDAY -> "রবিবার"
        DayOfWeek.MONDAY -> "সোমবার"
        DayOfWeek.TUESDAY -> "মঙ্গলবার"
        DayOfWeek.WEDNESDAY -> "বুধবার"
        DayOfWeek.THURSDAY -> "বৃহস্পতিবার"
        DayOfWeek.FRIDAY -> "শুক্রবার"
    }
}
