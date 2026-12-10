package com.example.domain.qibla

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure spherical trigonometry calculator for Qibla direction (initial great-circle bearing)
 * and Haversine distance to the Kaaba in Makkah.
 */
object QiblaCalculator {

    const val KAABA_LATITUDE = 21.422487
    const val KAABA_LONGITUDE = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Double {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LATITUDE)
        val deltaLambda = Math.toRadians(KAABA_LONGITUDE - longitude)

        val y = sin(deltaLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(deltaLambda)
        val bearingRad = atan2(y, x)
        return normalizeAngle(Math.toDegrees(bearingRad))
    }

    fun calculateDistanceKm(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LATITUDE)
        val dLat = lat2 - lat1
        val dLng = Math.toRadians(KAABA_LONGITUDE - longitude)

        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(lat1) * cos(lat2) * sin(dLng / 2.0) * sin(dLng / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return EARTH_RADIUS_KM * c
    }

    fun normalizeAngle(degrees: Double): Double {
        val mod = degrees % 360.0
        return if (mod < 0.0) mod + 360.0 else mod
    }

    /**
     * Shortest signed angle from currentHeading to targetQibla in [-180, 180].
     * Positive means turn right (clockwise); negative means turn left (counter-clockwise).
     */
    fun shortestAngularDifference(currentHeadingDeg: Double, targetBearingDeg: Double): Double {
        var diff = normalizeAngle(targetBearingDeg - currentHeadingDeg)
        if (diff > 180.0) diff -= 360.0
        return diff
    }

    fun cardinalDirectionBengali(bearingDegrees: Double): String {
        val normalized = normalizeAngle(bearingDegrees)
        return when {
            normalized < 22.5 || normalized >= 337.5 -> "উত্তর (N)"
            normalized < 67.5 -> "উত্তর-পূর্ব (NE)"
            normalized < 112.5 -> "পূর্ব (E)"
            normalized < 157.5 -> "দক্ষিণ-পূর্ব (SE)"
            normalized < 202.5 -> "দক্ষিণ (S)"
            normalized < 247.5 -> "দক্ষিণ-পশ্চিম (SW)"
            normalized < 292.5 -> "পশ্চিম (W)"
            else -> "উত্তর-পশ্চিম (NW)"
        }
    }

    fun isAlignedWithQibla(currentHeadingDeg: Double, targetBearingDeg: Double, toleranceDeg: Double = 5.0): Boolean {
        return abs(shortestAngularDifference(currentHeadingDeg, targetBearingDeg)) <= toleranceDeg
    }
}
