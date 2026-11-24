/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.sensor

/**
 * Device motion, orientation, and optional location. Implement with [dungeonpulse.ca.pulse.android.AndroidSensors]
 * on device; use [FakeSensors] in tests.
 */
interface Accelerometer {
    /** Meters per second squared on X. */
    val x: Float

    /** Meters per second squared on Y. */
    val y: Float

    /** Meters per second squared on Z. */
    val z: Float
}

interface Orientation {
    /** Azimuth in degrees. */
    val azimuth: Float

    /** Pitch in degrees. */
    val pitch: Float

    /** Roll in degrees. */
    val roll: Float
}

interface Locator {
    /** Latitude in degrees, or null when unknown. */
    val latitude: Double?

    /** Longitude in degrees, or null when unknown. */
    val longitude: Double?

    /** Accuracy in meters, or null. */
    val accuracy: Float?
}

/** In-memory sensors for tests and desktop hosts. */
class FakeSensors : Accelerometer, Orientation, Locator {
    override var x: Float = 0f
    override var y: Float = 0f
    override var z: Float = 9.8f
    override var azimuth: Float = 0f
    override var pitch: Float = 0f
    override var roll: Float = 0f
    override var latitude: Double? = null
    override var longitude: Double? = null
    override var accuracy: Float? = null
}
