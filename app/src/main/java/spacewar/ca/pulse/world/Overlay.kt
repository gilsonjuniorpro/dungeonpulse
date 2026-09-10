/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package spacewar.ca.pulse.world

/**
 * Screen-space [Stage] drawn after the world, for HUD, joysticks, and pause chrome.
 *
 * Attach it to [spacewar.ca.pulse.view.Camera.overlay]. Pointer events hit the overlay first
 * in surface pixels, then the active screen or world stage. Place overlay children in surface
 * (or design-canvas) pixels, not world units.
 *
 * Typical use:
 * ```
 * val hud = Overlay()
 * hud += Rectangle(80f, 12f).also { it.setPosition(16f, 16f) }
 * camera.overlay = hud
 * ```
 */
open class Overlay : Stage()
