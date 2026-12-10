package com.example.sensors

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import com.example.notifications.NotificationHelper
import java.time.ZoneId
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class OneShotLocationResult(
    val latitude: Double,
    val longitude: Double,
    val label: String,
    val zoneId: String
)

/**
 * Performs a single one-shot location lookup via Android's built-in LocationManager
 * (no Google Play Services dependency, no continuous background GPS tracking).
 */
object OneShotLocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<OneShotLocationResult> {
        val appContext = context.applicationContext
        if (!NotificationHelper.hasLocationPermission(appContext)) {
            return Result.failure(SecurityException("Location permission not granted"))
        }

        val locationManager = appContext.getSystemService(LocationManager::class.java)
            ?: return Result.failure(IllegalStateException("Location service unavailable"))

        val provider = selectBestEnabledProvider(locationManager)
            ?: return tryLastKnownFallback(appContext, locationManager)

        val freshLocation: Location? = withTimeoutOrNull(8000L) {
            requestSingleLocation(appContext, locationManager, provider)
        }

        val resolved = freshLocation ?: bestLastKnownLocation(locationManager)
            ?: return Result.failure(IllegalStateException("Unable to determine device location"))

        val label = resolvePlaceLabel(appContext, resolved.latitude, resolved.longitude)
        return Result.success(
            OneShotLocationResult(
                latitude = resolved.latitude,
                longitude = resolved.longitude,
                label = label,
                zoneId = ZoneId.systemDefault().id
            )
        )
    }

    private fun selectBestEnabledProvider(lm: LocationManager): String? {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
        return candidates.firstOrNull { provider ->
            runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        context: Context,
        lm: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                lm.getCurrentLocation(
                    provider,
                    signal,
                    context.mainExecutor
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            @Suppress("DEPRECATION")
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    if (cont.isActive) cont.resume(location)
                    runCatching { lm.removeUpdates(this) }
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(p: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(p: String) {}
                override fun onProviderDisabled(p: String) {
                    if (cont.isActive) cont.resume(null)
                }
            }
            cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
            runCatching {
                @Suppress("DEPRECATION")
                lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun bestLastKnownLocation(lm: LocationManager): Location? {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    private suspend fun tryLastKnownFallback(
        context: Context,
        lm: LocationManager
    ): Result<OneShotLocationResult> {
        val last = bestLastKnownLocation(lm)
            ?: return Result.failure(IllegalStateException("Location provider is turned off"))
        val label = resolvePlaceLabel(context, last.latitude, last.longitude)
        return Result.success(
            OneShotLocationResult(
                latitude = last.latitude,
                longitude = last.longitude,
                label = label,
                zoneId = ZoneId.systemDefault().id
            )
        )
    }

    private suspend fun resolvePlaceLabel(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String = withContext(Dispatchers.IO) {
        val fallback = "%.2f°, %.2f°".format(Locale.US, latitude, longitude)
        runCatching {
            if (!Geocoder.isPresent()) return@runCatching fallback
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val results = geocoder.getFromLocation(latitude, longitude, 1)
            val addr = results?.firstOrNull() ?: return@runCatching fallback
            listOfNotNull(addr.locality ?: addr.subAdminArea ?: addr.adminArea, addr.countryName)
                .distinct()
                .joinToString(", ")
                .ifBlank { fallback }
        }.getOrDefault(fallback)
    }
}
