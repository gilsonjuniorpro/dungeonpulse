/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.math

/**
 * How a design canvas is scaled onto a device surface.
 *
 * Pass this to [dungeonpulse.ca.pulse.view.Viewport]. [Fit] letterboxes; [Fill] crops; [Extend]
 * grows the visible world; [Stretch] may distort; [None] is pixel-centered.
 *
 * Typical use:
 * ```
 * Viewport(800f, 480f, Scaling.Fit, camera)
 * ```
 */
enum class Scaling {
    /** Distorts independently on X and Y to fill the surface. Rarely used for gameplay. */
    Stretch,

    /** Uniform scale, letterbox or pillarbox so the whole world is visible. Default for shooters. */
    Fit,

    /** Uniform scale that covers the surface and crops overflow. */
    Fill,

    /** Matches surface width and may crop height. */
    FillWidth,

    /** Matches surface height and may crop width. */
    FillHeight,

    /** Uniform scale with extra world on the long axis so there are no bars. */
    Extend,

    /** No scale; centers the design size on the surface. */
    None,
    ;

    /**
     * Computes the drawn size of a [sourceWidth] x [sourceHeight] canvas on a
     * [targetWidth] x [targetHeight] surface.
     *
     * @param sourceWidth design width
     * @param sourceHeight design height
     * @param targetWidth surface width
     * @param targetHeight surface height
     * @param out destination for the drawn width and height
     */
    fun apply(
        sourceWidth: Float,
        sourceHeight: Float,
        targetWidth: Float,
        targetHeight: Float,
        out: Vector2 = Vector2(),
    ): Vector2 {
        val targetRatio = targetWidth / targetHeight
        val sourceRatio = sourceWidth / sourceHeight
        val drawnWidth: Float
        val drawnHeight: Float
        when (this) {
            Stretch -> {
                drawnWidth = targetWidth
                drawnHeight = targetHeight
            }
            Fit -> {
                if (targetRatio > sourceRatio) {
                    drawnHeight = targetHeight
                    drawnWidth = targetHeight * sourceRatio
                } else {
                    drawnWidth = targetWidth
                    drawnHeight = targetWidth / sourceRatio
                }
            }
            Fill -> {
                if (targetRatio < sourceRatio) {
                    drawnHeight = targetHeight
                    drawnWidth = targetHeight * sourceRatio
                } else {
                    drawnWidth = targetWidth
                    drawnHeight = targetWidth / sourceRatio
                }
            }
            FillWidth -> {
                drawnWidth = targetWidth
                drawnHeight = targetWidth / sourceRatio
            }
            FillHeight -> {
                drawnHeight = targetHeight
                drawnWidth = targetHeight * sourceRatio
            }
            Extend -> {
                if (targetRatio > sourceRatio) {
                    drawnWidth = targetWidth
                    drawnHeight = targetWidth / sourceRatio
                } else {
                    drawnHeight = targetHeight
                    drawnWidth = targetHeight * sourceRatio
                }
            }
            None -> {
                drawnWidth = sourceWidth
                drawnHeight = sourceHeight
            }
        }
        return out.set(drawnWidth, drawnHeight)
    }
}
