package com.example.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.domain.qibla.QiblaCalculator

data class CompassState(
    val hasCompassSensor: Boolean = false,
    val azimuthTrueNorthDegrees: Float = 0f,
    val accuracyStatus: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val needsCalibration: Boolean = false
)

/**
 * Lifecycle-aware compass sensor state that registers sensors ONLY while the Qibla screen
 * is resumed and automatically stops all sensor listeners on pause or screen exit.
 */
@Composable
fun rememberCompassState(
    latitude: Double,
    longitude: Double
): CompassState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }

    val rotationSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    val accelerometer = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magnetometer = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }

    val hasSensor = rotationSensor != null || (accelerometer != null && magnetometer != null)

    var azimuthDegrees by remember { mutableFloatStateOf(0f) }
    var accuracyStatus by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var needsCalibration by remember { mutableStateOf(false) }

    val declinationDegrees = remember(latitude, longitude) {
        runCatching {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        }.getOrDefault(0f)
    }

    DisposableEffect(sensorManager, lifecycleOwner, hasSensor, declinationDegrees) {
        if (sensorManager == null || !hasSensor) {
            onDispose { }
        } else {
            val rotationMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMagnetic = false
            var smoothedAzimuth: Float? = null

            fun updateAzimuth(rawMagneticDeg: Float) {
                val trueNorth = QiblaCalculator.normalizeAngle(
                    (rawMagneticDeg + declinationDegrees).toDouble()
                ).toFloat()
                val prev = smoothedAzimuth
                val next = if (prev == null) {
                    trueNorth
                } else {
                    val delta = QiblaCalculator.shortestAngularDifference(
                        prev.toDouble(),
                        trueNorth.toDouble()
                    ).toFloat()
                    QiblaCalculator.normalizeAngle((prev + delta * 0.18f).toDouble()).toFloat()
                }
                smoothedAzimuth = next
                azimuthDegrees = next
            }

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val deg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            updateAzimuth(deg)
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMagnetic = true
                        }
                    }

                    if (rotationSensor == null && hasGravity && hasMagnetic) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val deg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            updateAzimuth(deg)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD ||
                        sensor?.type == Sensor.TYPE_ROTATION_VECTOR
                    ) {
                        accuracyStatus = accuracy
                        needsCalibration = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                            accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
                    }
                }
            }

            fun register() {
                if (rotationSensor != null) {
                    sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
                } else {
                    accelerometer?.let {
                        sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
                    }
                    magnetometer?.let {
                        sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
                    }
                }
            }

            fun unregister() {
                sensorManager.unregisterListener(listener)
            }

            val lifecycleObserver = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> register()
                    Lifecycle.Event.ON_PAUSE -> unregister()
                    else -> Unit
                }
            }

            lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                register()
            }

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
                unregister()
            }
        }
    }

    return CompassState(
        hasCompassSensor = hasSensor,
        azimuthTrueNorthDegrees = azimuthDegrees,
        accuracyStatus = accuracyStatus,
        needsCalibration = needsCalibration
    )
}
