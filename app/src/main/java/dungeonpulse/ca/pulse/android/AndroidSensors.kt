/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.android

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import dungeonpulse.ca.pulse.Disposable
import dungeonpulse.ca.pulse.sensor.Accelerometer
import dungeonpulse.ca.pulse.sensor.Locator
import dungeonpulse.ca.pulse.sensor.Orientation

/**
 * Android accelerometer, orientation, and GPS. Call [start] from Activity.onResume and [stop]
 * from onPause. Location requires the host to hold a location permission.
 *
 * @param context Android context
 */
class AndroidSensors(
    context: Context,
) : Accelerometer, Orientation, Locator, Disposable {
    private val app = context.applicationContext
    private val sensorManager = app.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val locationManager = app.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    override var x: Float = 0f
        private set
    override var y: Float = 0f
        private set
    override var z: Float = 9.8f
        private set
    override var azimuth: Float = 0f
        private set
    override var pitch: Float = 0f
        private set
    override var roll: Float = 0f
        private set
    override var latitude: Double? = null
        private set
    override var longitude: Double? = null
        private set
    override var accuracy: Float? = null
        private set

    private val rotationMatrix = FloatArray(9)
    private val orientationValues = FloatArray(3)

    private val motionListener = object : SensorEventListener {
        @Suppress("DEPRECATION")
        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    x = event.values[0]
                    y = event.values[1]
                    z = event.values[2]
                }
                Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR -> {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.getOrientation(rotationMatrix, orientationValues)
                    azimuth = Math.toDegrees(orientationValues[0].toDouble()).toFloat()
                    pitch = Math.toDegrees(orientationValues[1].toDouble()).toFloat()
                    roll = Math.toDegrees(orientationValues[2].toDouble()).toFloat()
                }
                Sensor.TYPE_ORIENTATION -> {
                    azimuth = event.values[0]
                    pitch = event.values[1]
                    roll = event.values[2]
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            latitude = location.latitude
            longitude = location.longitude
            accuracy = location.accuracy
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        override fun onProviderEnabled(provider: String) = Unit
        override fun onProviderDisabled(provider: String) = Unit
    }

    /** Starts listening. */
    fun start(includeLocation: Boolean = false) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(motionListener, it, SensorManager.SENSOR_DELAY_GAME)
        }
        val rotation = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rotation != null) {
            sensorManager.registerListener(motionListener, rotation, SensorManager.SENSOR_DELAY_GAME)
        } else {
            @Suppress("DEPRECATION")
            sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION)?.let {
                sensorManager.registerListener(motionListener, it, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        if (includeLocation) {
            try {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    1f,
                    locationListener,
                )
            } catch (_: SecurityException) {
            }
        }
    }

    /** Stops listening. */
    fun stop() {
        sensorManager.unregisterListener(motionListener)
        try {
            locationManager.removeUpdates(locationListener)
        } catch (_: SecurityException) {
        }
    }

    override fun dispose() {
        stop()
    }
}
