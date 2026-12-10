package com.example.domain.fasting

import com.example.domain.calendar.BengaliNumbers
import com.example.domain.calendar.HijriCalendar
import com.example.domain.calendar.HijriDate
import com.example.domain.prayer.AsrJuristicMethod
import com.example.domain.prayer.GeoLocation
import com.example.domain.prayer.LocationPrayerCalculator
import com.example.domain.prayer.PrayerCalculationMethod
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime

enum class FastingType(val titleBengali: String) {
    AYYAM_AL_BEED("আইয়ামে বীজ"),
    MONDAY_THURSDAY("সোম ও বৃহস্পতিবারের নফল রোযা")
}

enum class FastingReminderTiming(
    val titleBengali: String,
    val descriptionBengali: String
) {
    EVENING_BEFORE(
        titleBengali = "আগের দিন সন্ধ্যায় / রাতে",
        descriptionBengali = "রোযার আগের দিন নির্ধারিত সময়ে অগ্রিম রিমাইন্ডার"
    ),
    BEFORE_SUHOOR(
        titleBengali = "সাহরীর শেষ সময়ের আগে",
        descriptionBengali = "রোযার দিন ফজরের আজানের আগে সাহরীর রিমাইন্ডার"
    )
}

data class FastingDayInfo(
    val fastDate: LocalDate,
    val hijriDate: HijriDate,
    val isAyyamAlBeed: Boolean,
    val isMondayOrThursday: Boolean
) {
    val types: List<FastingType>
        get() = buildList {
            if (isAyyamAlBeed) add(FastingType.AYYAM_AL_BEED)
            if (isMondayOrThursday) add(FastingType.MONDAY_THURSDAY)
        }

    fun uniqueKey(): String {
        val tag = buildString {
            if (isAyyamAlBeed) append("AB")
            if (isMondayOrThursday) append("MT")
        }
        return "${fastDate}_$tag"
    }
}

data class ScheduledFastingReminder(
    val fastDay: FastingDayInfo,
    val triggerAt: ZonedDateTime
)

object FastingReminderEngine {

    fun evaluateFastingDay(
        date: LocalDate,
        hijriAdjustmentDays: Int = 0,
        includeAyyamAlBeed: Boolean = true,
        includeMondayThursday: Boolean = true
    ): FastingDayInfo? {
        val hijri = HijriCalendar.fromGregorian(date, hijriAdjustmentDays)
        val isAyyam = includeAyyamAlBeed && (hijri.day in 13..15)
        val isMonThu = includeMondayThursday &&
            (date.dayOfWeek == DayOfWeek.MONDAY || date.dayOfWeek == DayOfWeek.THURSDAY)

        if (!isAyyam && !isMonThu) return null
        return FastingDayInfo(
            fastDate = date,
            hijriDate = hijri,
            isAyyamAlBeed = isAyyam,
            isMondayOrThursday = isMonThu
        )
    }

    fun upcomingFastingDays(
        fromDate: LocalDate,
        daysAhead: Int = 35,
        hijriAdjustmentDays: Int = 0,
        includeAyyamAlBeed: Boolean = true,
        includeMondayThursday: Boolean = true
    ): List<FastingDayInfo> {
        val results = mutableListOf<FastingDayInfo>()
        for (offset in 0..daysAhead) {
            val date = fromDate.plusDays(offset.toLong())
            evaluateFastingDay(
                date = date,
                hijriAdjustmentDays = hijriAdjustmentDays,
                includeAyyamAlBeed = includeAyyamAlBeed,
                includeMondayThursday = includeMondayThursday
            )?.let { results.add(it) }
        }
        return results
    }

    fun nextReminderTrigger(
        now: ZonedDateTime,
        location: GeoLocation,
        method: PrayerCalculationMethod,
        asrMethod: AsrJuristicMethod,
        hijriAdjustmentDays: Int,
        includeAyyamAlBeed: Boolean,
        includeMondayThursday: Boolean,
        timing: FastingReminderTiming,
        eveningHour: Int,
        eveningMinute: Int,
        beforeSuhoorMinutes: Int
    ): ScheduledFastingReminder? {
        if (!includeAyyamAlBeed && !includeMondayThursday) return null

        val localNow = now.withZoneSameInstant(location.zoneId)
        val startDate = localNow.toLocalDate()

        for (offset in 0..35) {
            val fastDate = startDate.plusDays(offset.toLong())
            val info = evaluateFastingDay(
                date = fastDate,
                hijriAdjustmentDays = hijriAdjustmentDays,
                includeAyyamAlBeed = includeAyyamAlBeed,
                includeMondayThursday = includeMondayThursday
            ) ?: continue

            val triggerAt = when (timing) {
                FastingReminderTiming.EVENING_BEFORE -> {
                    fastDate.minusDays(1)
                        .atTime(eveningHour.coerceIn(0, 23), eveningMinute.coerceIn(0, 59))
                        .atZone(location.zoneId)
                }
                FastingReminderTiming.BEFORE_SUHOOR -> {
                    val prayerTimes = LocationPrayerCalculator.calculateForLocation(
                        date = fastDate,
                        location = location,
                        method = method,
                        asrMethod = asrMethod
                    )
                    prayerTimes.fajr.minusMinutes(beforeSuhoorMinutes.coerceIn(10, 120).toLong())
                }
            }

            if (triggerAt.isAfter(localNow)) {
                return ScheduledFastingReminder(fastDay = info, triggerAt = triggerAt)
            }
        }
        return null
    }

    fun buildNotificationTitle(fastDay: FastingDayInfo): String {
        return when {
            fastDay.isAyyamAlBeed && fastDay.isMondayOrThursday ->
                "🌙 আইয়ামে বীজ ও নফল রোযার রিমাইন্ডার"
            fastDay.isAyyamAlBeed ->
                "🌙 আইয়ামে বীজ রোযার রিমাইন্ডার"
            else ->
                "🌙 সোম-বৃহস্পতিবারের নফল রোযার রিমাইন্ডার"
        }
    }

    fun buildNotificationBody(fastDay: FastingDayInfo): String {
        val dayName = when (fastDay.fastDate.dayOfWeek) {
            DayOfWeek.MONDAY -> "সোমবার"
            DayOfWeek.THURSDAY -> "বৃহস্পতিবার"
            else -> BengaliNumbers.getBengaliWeekday(fastDay.fastDate.dayOfWeek)
        }
        val dateText = BengaliNumbers.formatGregorianDateBengali(fastDay.fastDate)
        val hijriText = fastDay.hijriDate.formatted()
        val reason = when {
            fastDay.isAyyamAlBeed && fastDay.isMondayOrThursday ->
                "আইয়ামে বীজ (${BengaliNumbers.toBengaliDigits(fastDay.hijriDate.day)} তারিখ) এবং $dayName-এর সুন্নাহ রোযা"
            fastDay.isAyyamAlBeed ->
                "আইয়ামে বীজ (${BengaliNumbers.toBengaliDigits(fastDay.hijriDate.day)} তারিখ)-এর সুন্নাহ রোযা"
            else ->
                "$dayName-এর নফল সুন্নাহ রোযা"
        }
        return "$dateText ($hijriText) তারিখে $reason রয়েছে। নিয়ত ও সাহরীর প্রস্তুতি নিন।"
    }
}
