/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.config

import dungeonpulse.ca.pulse.math.BoundingBox

/**
 * How the design canvas is mapped onto the real device surface.
 *
 * Put one of [Stretch], [Letterbox], or [Pixel] on [PulseSettings.resolutionFit].
 * [Letterbox] is the usual choice for a shooter designed at a fixed aspect (for example 800×480).
 *
 * Typical use:
 * ```
 * ResolutionFit.Letterbox(designWidth = 800f, designHeight = 480f)
 * ```
 */
sealed class ResolutionFit {
    /**
     * Computes the pixel rectangle on the surface that should show the game.
     *
     * @param surfaceWidth width of the GL surface in pixels
     * @param surfaceHeight height of the GL surface in pixels
     */
    abstract fun viewport(surfaceWidth: Int, surfaceHeight: Int): BoundingBox

    /**
     * Stretches the design size to fill the surface. Aspect ratio is not preserved.
     *
     * Use only when distortion is acceptable (full-bleed menus). Gameplay almost always wants [Letterbox].
     *
     * @property designWidth logical game width
     * @property designHeight logical game height
     */
    data class Stretch(
        val designWidth: Float,
        val designHeight: Float,
    ) : ResolutionFit() {
        override fun viewport(surfaceWidth: Int, surfaceHeight: Int): BoundingBox =
            BoundingBox(0f, 0f, surfaceWidth.toFloat(), surfaceHeight.toFloat())
    }

    /**
     * Keeps the design aspect ratio and letterboxes (or pillarboxes) the extra space.
     *
     * This is the default for Spacewar-style landscape play: black bars on the sides or top
     * rather than stretching ships.
     *
     * @property designWidth logical game width
     * @property designHeight logical game height
     */
    data class Letterbox(
        val designWidth: Float,
        val designHeight: Float,
    ) : ResolutionFit() {
        override fun viewport(surfaceWidth: Int, surfaceHeight: Int): BoundingBox {
            val surfaceRatio = surfaceWidth.toFloat() / surfaceHeight.toFloat()
            val designRatio = designWidth / designHeight
            return if (surfaceRatio > designRatio) {
                val height = surfaceHeight.toFloat()
                val width = height * designRatio
                BoundingBox((surfaceWidth - width) * 0.5f, 0f, width, height)
            } else {
                val width = surfaceWidth.toFloat()
                val height = width / designRatio
                BoundingBox(0f, (surfaceHeight - height) * 0.5f, width, height)
            }
        }
    }

    /**
     * Uses a fixed pixel canvas centered on the surface.
     *
     * Pick this for pixel-art that must stay 1:1 (no uniform scale). Extra device pixels stay unused.
     *
     * @property width canvas width in pixels
     * @property height canvas height in pixels
     */
    data class Pixel(
        val width: Float,
        val height: Float,
    ) : ResolutionFit() {
        override fun viewport(surfaceWidth: Int, surfaceHeight: Int): BoundingBox =
            BoundingBox(
                (surfaceWidth - width) * 0.5f,
                (surfaceHeight - height) * 0.5f,
                width,
                height,
            )
    }
}

/**
 * Physical orientation requested by the host activity.
 *
 * [dungeonpulse.ca.pulse.android.PulseActivity] applies this in `onCreate`. Spacewar is [Landscape].
 */
enum class Layout {
    /** Wider than tall. */
    Landscape,

    /** Taller than wide. */
    Portrait,
}
