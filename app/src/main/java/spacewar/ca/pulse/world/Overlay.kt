/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.world

/**
 * Screen-space [Stage] drawn after the world, for HUD, joysticks, and pause chrome.
 *
 * Attach it to [spacewar.ca.pulse.view.Camera.overlay]. Pointer events hit the overlay first,
 * then the world stage. Place children in camera/world units that match the overlay's own graph.
 *
 * Typical use:
 * ```
 * val hud = Overlay()
 * hud += Rectangle(80f, 12f).also { it.setPosition(16f, 16f) }
 * camera.overlay = hud
 * ```
 */
open class Overlay : Stage()
