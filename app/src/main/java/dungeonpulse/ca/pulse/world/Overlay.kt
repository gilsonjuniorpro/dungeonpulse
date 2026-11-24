/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

/**
 * HUD [Stage] drawn after the world, for joysticks, combat buttons, and pause chrome.
 *
 * Attach it to [dungeonpulse.ca.pulse.view.Camera.overlay]. It is drawn with the world camera, so
 * place children in camera world units (the visible rectangle), not raw surface pixels.
 * [dungeonpulse.ca.pulse.Pulse.handlePointer] converts surface touches with
 * [dungeonpulse.ca.pulse.view.Camera.surfaceToWorld] before hit-testing this overlay.
 *
 * Typical use:
 * ```
 * val hud = Overlay()
 * hud += Rectangle(80f, 12f).also { it.setPosition(16f, 16f) }
 * camera.overlay = hud
 * ```
 */
open class Overlay : Stage()
