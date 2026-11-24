package dungeonpulse.ca.util

import dungeonpulse.ca.BuildConfig
import dungeonpulse.ca.pulse.debug.FpsMeter
import dungeonpulse.ca.pulse.debug.HitboxGizmo
import dungeonpulse.ca.pulse.math.RgbaColor

/**
 * Debug-only diagnostic helpers backed by Pulse `FpsMeter` and `HitboxGizmo`.
 */
class DebugDiagnostics(
    var enabled: Boolean = BuildConfig.DEBUG,
    var showHitboxes: Boolean = false,
) {
    /** Builds an [FpsMeter] reading from [fpsProvider]. */
    fun createFpsMeter(fpsProvider: () -> Int): FpsMeter = FpsMeter(fpsProvider)

    /** Creates a [HitboxGizmo] when debug hitboxes are enabled, or null otherwise. */
    fun createGizmoOrNull(
        width: Float,
        height: Float,
        tint: RgbaColor = RgbaColor(0.22f, 0.91f, 0.84f, 0.4f),
    ): HitboxGizmo? {
        if (!enabled || !showHitboxes) return null
        return HitboxGizmo(width, height, tint)
    }

    /** Formats a compact single-line HUD summary for debug overlay text. */
    fun formatTelemetry(fps: Int, activeEntities: Int, roomIndex: Int): String =
        "FPS:$fps ENT:$activeEntities ROOM:$roomIndex"
}
