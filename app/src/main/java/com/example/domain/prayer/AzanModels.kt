package com.example.domain.prayer

import androidx.annotation.RawRes
import com.example.R
import java.time.ZoneId

enum class AzanPrayer(
    val id: String,
    val nameBengali: String,
    val nameEnglish: String,
    val requestCode: Int
) {
    FAJR("fajr", "ফজর", "Fajr", 1001),
    DHUHR("dhuhr", "যোহর", "Dhuhr", 1002),
    ASR("asr", "আসর", "Asr", 1003),
    MAGHRIB("maghrib", "মাগরিব", "Maghrib", 1004),
    ISHA("isha", "ইশা", "Isha", 1005);

    companion object {
        fun fromId(id: String?): AzanPrayer? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Enforces mandatory MP3 assignment:
 * - Fajr -> fajr.mp3 ONLY
 * - Dhuhr, Asr, Maghrib, Isha -> ajan.mp3 ONLY
 */
object AzanAudioMapper {
    @RawRes
    fun rawResForPrayer(prayer: AzanPrayer): Int {
        return when (prayer) {
            AzanPrayer.FAJR -> R.raw.fajr
            AzanPrayer.DHUHR,
            AzanPrayer.ASR,
            AzanPrayer.MAGHRIB,
            AzanPrayer.ISHA -> R.raw.ajan
        }
    }

    fun audioFileNameForPrayer(prayer: AzanPrayer): String {
        return if (prayer == AzanPrayer.FAJR) "fajr.mp3" else "ajan.mp3"
    }
}

enum class LocationMode(val displayNameBengali: String) {
    DISTRICT("বাংলাদেশ জেলা (অফলাইন)"),
    GPS("বর্তমান জিপিএস অবস্থান"),
    CUSTOM_COORDINATES("বিশ্বের যেকোনো শহর / কাস্টম স্থানাঙ্ক")
}

data class GeoLocation(
    val labelBengali: String,
    val labelEnglish: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: ZoneId
)

data class GlobalCityPreset(
    val id: String,
    val nameBengali: String,
    val nameEnglish: String,
    val latitude: Double,
    val longitude: Double,
    val zoneIdString: String
)

object GlobalCityPresets {
    val presets: List<GlobalCityPreset> = listOf(
        GlobalCityPreset("makkah", "মক্কা, সৌদি আরব", "Makkah, Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        GlobalCityPreset("madinah", "মদিনা, সৌদি আরব", "Madinah, Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        GlobalCityPreset("riyadh", "রিয়াদ, সৌদি আরব", "Riyadh, Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        GlobalCityPreset("dubai", "দুবাই, সংযুক্ত আরব আমিরাত", "Dubai, UAE", 25.2048, 55.2708, "Asia/Dubai"),
        GlobalCityPreset("kolkata", "কলকাতা, ভারত", "Kolkata, India", 22.5726, 88.3639, "Asia/Kolkata"),
        GlobalCityPreset("kualalumpur", "কুয়ালালামপুর, মালয়েশিয়া", "Kuala Lumpur, Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        GlobalCityPreset("singapore", "সিঙ্গাপুর", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        GlobalCityPreset("istanbul", "ইস্তানবুল, তুরস্ক", "Istanbul, Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        GlobalCityPreset("london", "লন্ডন, যুক্তরাজ্য", "London, UK", 51.5074, -0.1278, "Europe/London"),
        GlobalCityPreset("newyork", "নিউ ইয়র্ক, যুক্তরাষ্ট্র", "New York, USA", 40.7128, -74.0060, "America/New_York"),
        GlobalCityPreset("toronto", "টরন্টো, কানাডা", "Toronto, Canada", 43.6532, -79.3832, "America/Toronto"),
        GlobalCityPreset("sydney", "সিডনি, অস্ট্রেলিয়া", "Sydney, Australia", -33.8688, 151.2093, "Australia/Sydney")
    )
}
