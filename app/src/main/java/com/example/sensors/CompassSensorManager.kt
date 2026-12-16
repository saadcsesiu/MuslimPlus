package com.example.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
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
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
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
            val remappedMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMagnetic = false
            var smoothedAzimuth: Float? = null

            fun currentDisplayRotation(): Int {
                return runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        context.display?.rotation ?: Surface.ROTATION_0
                    } else {
                        @Suppress("DEPRECATION")
                        (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
                            ?.defaultDisplay?.rotation ?: Surface.ROTATION_0
                    }
                }.getOrDefault(Surface.ROTATION_0)
            }

            fun updateAzimuthFromMatrix(matrix: FloatArray) {
                val targetMatrix = when (currentDisplayRotation()) {
                    Surface.ROTATION_90 -> {
                        SensorManager.remapCoordinateSystem(
                            matrix,
                            SensorManager.AXIS_Y,
                            SensorManager.AXIS_MINUS_X,
                            remappedMatrix
                        )
                        remappedMatrix
                    }
                    Surface.ROTATION_180 -> {
                        SensorManager.remapCoordinateSystem(
                            matrix,
                            SensorManager.AXIS_MINUS_X,
                            SensorManager.AXIS_MINUS_Y,
                            remappedMatrix
                        )
                        remappedMatrix
                    }
                    Surface.ROTATION_270 -> {
                        SensorManager.remapCoordinateSystem(
                            matrix,
                            SensorManager.AXIS_MINUS_Y,
                            SensorManager.AXIS_X,
                            remappedMatrix
                        )
                        remappedMatrix
                    }
                    else -> matrix
                }
                SensorManager.getOrientation(targetMatrix, orientationAngles)
                val rawMagneticDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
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

            fun updateAccuracyState(accuracy: Int) {
                accuracyStatus = accuracy
                needsCalibration = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                    accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
            }

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR,
                        Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                            updateAccuracyState(event.accuracy)
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            updateAzimuthFromMatrix(rotationMatrix)
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            updateAccuracyState(event.accuracy)
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMagnetic = true
                        }
                    }

                    if (rotationSensor == null && hasGravity && hasMagnetic) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            updateAzimuthFromMatrix(rotationMatrix)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD ||
                        sensor?.type == Sensor.TYPE_ROTATION_VECTOR ||
                        sensor?.type == Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR
                    ) {
                        updateAccuracyState(accuracy)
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
