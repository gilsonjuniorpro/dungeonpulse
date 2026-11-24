/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse

/**
 * A resource that must be released when the game no longer needs it.
 *
 * Implement this on textures, music, screens, and batches. Store them in [Pulse.assets]
 * or [dungeonpulse.ca.pulse.audio.Mixer.own] so [Pulse.dispose] can tear everything down.
 *
 * Typical use:
 * ```
 * class ShipAtlas : Disposable {
 *     override fun dispose() { /* release GPU memory */ }
 * }
 * pulse.assets.put("ships", ShipAtlas())
 * ```
 */
fun interface Disposable {
    /** Releases native or pooled resources. Safe to call more than once. */
    fun dispose()
}
