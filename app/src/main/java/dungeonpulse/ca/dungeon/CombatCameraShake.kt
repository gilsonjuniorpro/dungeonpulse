package dungeonpulse.ca.dungeon

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.view.CameraShake

/** Curated shake impulse intensities for dungeon combat feedback. */
enum class ShakeProfile(val trauma: Float, val magnitude: Float, val decay: Float) {
    LightHit(trauma = 0.35f, magnitude = 8f, decay = 3.2f),
    HeavyHit(trauma = 0.60f, magnitude = 14f, decay = 2.4f),
    SpecialCast(trauma = 0.78f, magnitude = 18f, decay = 2.0f),
    BossSlam(trauma = 1.00f, magnitude = 22f, decay = 1.6f),
}

/**
 * Wrapper over Pulse [CameraShake] so gameplay systems trigger projection-only shake by profile.
 */
class CombatCameraShake(
    private val camera: Camera,
) : Updatable {
    private val shake = CameraShake(camera)

    /** True while camera projection offsets are active. */
    val isShaking: Boolean get() = camera.shakeX != 0f || camera.shakeY != 0f

    /** Triggers a shake impulse matching [profile]. */
    fun trigger(profile: ShakeProfile) {
        shake.magnitude = profile.magnitude
        shake.decay = profile.decay
        shake.burst(profile.trauma)
    }

    /** Stops any active shake immediately and zeroes camera shake offsets. */
    fun cancel() {
        shake.update(10f)
    }

    override fun update(deltaSeconds: Float) {
        shake.update(deltaSeconds)
    }
}
