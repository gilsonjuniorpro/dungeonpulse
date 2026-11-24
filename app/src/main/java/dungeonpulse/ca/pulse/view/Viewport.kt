/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.view

import dungeonpulse.ca.pulse.math.BoundingBox
import dungeonpulse.ca.pulse.math.Scaling
import dungeonpulse.ca.pulse.math.Vector2
import kotlin.math.max
import kotlin.math.min

/**
 * Maps a design world onto the device surface using a [Scaling] policy.
 *
 * Prefer this when you want Fit / Fill / Extend behavior in one place. Put it on
 * [dungeonpulse.ca.pulse.config.PulseSettings.viewport]; [Pulse.resize] then uses [apply]
 * instead of [dungeonpulse.ca.pulse.config.ResolutionFit].
 *
 * Typical use:
 * ```
 * val camera = Camera(0f, 0f, 800f, 480f)
 * val viewport = Viewport(800f, 480f, Scaling.Fit, camera)
 * PulseSettings(camera, ResolutionFit.Letterbox(800f, 480f), viewport = viewport)
 * ```
 *
 * @param worldWidth design world width
 * @param worldHeight design world height
 * @param scaling how the world fits the surface
 * @param camera camera whose surface rectangle and visible bounds are written by [apply]
 */
class Viewport(
    var worldWidth: Float,
    var worldHeight: Float,
    var scaling: Scaling = Scaling.Fit,
    val camera: Camera,
) {
    private val drawnSize = Vector2()

    /** Last applied surface width in pixels. */
    var surfaceWidth: Int = 0
        private set

    /** Last applied surface height in pixels. */
    var surfaceHeight: Int = 0
        private set

    /**
     * Writes [camera] surface bounds (and, for Fill/Extend, visible world size)
     * from [surfaceWidth] x [surfaceHeight].
     *
     * @param surfaceWidth GL surface width
     * @param surfaceHeight GL surface height
     * @param centerCamera when true, the camera center stays at the world center
     */
    fun apply(surfaceWidth: Int, surfaceHeight: Int, centerCamera: Boolean = true) {
        this.surfaceWidth = surfaceWidth.coerceAtLeast(1)
        this.surfaceHeight = surfaceHeight.coerceAtLeast(1)
        val surfaceW = this.surfaceWidth.toFloat()
        val surfaceH = this.surfaceHeight.toFloat()
        when (scaling) {
            Scaling.Fit -> applyFit(surfaceW, surfaceH)
            Scaling.Fill, Scaling.FillWidth, Scaling.FillHeight -> applyFill(surfaceW, surfaceH)
            Scaling.Extend -> applyExtend(surfaceW, surfaceH)
            Scaling.Stretch -> applyFullSurface()
            Scaling.None -> applyNone(surfaceW, surfaceH)
        }
        if (centerCamera) {
            camera.setCenter(worldWidth * 0.5f, worldHeight * 0.5f)
        }
    }

    /**
     * Converts this viewport into a [BoundingBox] of the letterboxed region.
     */
    fun surfaceBounds(): BoundingBox = BoundingBox(
        camera.surfaceX.toFloat(),
        camera.surfaceY.toFloat(),
        camera.surfaceWidth.toFloat(),
        camera.surfaceHeight.toFloat(),
    )

    /**
     * Letterboxes so the whole world is visible at a uniform scale.
     *
     * @param surfaceW surface width
     * @param surfaceH surface height
     */
    private fun applyFit(surfaceW: Float, surfaceH: Float) {
        scaling.apply(worldWidth, worldHeight, surfaceW, surfaceH, drawnSize)
        val viewportWidth = drawnSize.x.toInt().coerceIn(1, surfaceWidth)
        val viewportHeight = drawnSize.y.toInt().coerceIn(1, surfaceHeight)
        camera.surfaceWidth = viewportWidth
        camera.surfaceHeight = viewportHeight
        camera.surfaceX = ((surfaceWidth - viewportWidth) * 0.5f).toInt()
        camera.surfaceY = ((surfaceHeight - viewportHeight) * 0.5f).toInt()
        camera.setBounds(0f, 0f, worldWidth, worldHeight)
    }

    /**
     * Fills the surface at a uniform scale and crops the overflow.
     *
     * @param surfaceW surface width
     * @param surfaceH surface height
     */
    private fun applyFill(surfaceW: Float, surfaceH: Float) {
        val scale = when (scaling) {
            Scaling.FillWidth -> surfaceW / worldWidth
            Scaling.FillHeight -> surfaceH / worldHeight
            else -> max(surfaceW / worldWidth, surfaceH / worldHeight)
        }
        applyFullSurface()
        camera.setBounds(0f, 0f, surfaceW / scale, surfaceH / scale)
    }

    /**
     * Fills the surface at a uniform scale and grows the visible world so there are no bars.
     *
     * @param surfaceW surface width
     * @param surfaceH surface height
     */
    private fun applyExtend(surfaceW: Float, surfaceH: Float) {
        val scale = min(surfaceW / worldWidth, surfaceH / worldHeight)
        applyFullSurface()
        camera.setBounds(0f, 0f, surfaceW / scale, surfaceH / scale)
    }

    /** Uses the full surface; the camera world size stays the design size (may distort). */
    private fun applyFullSurface() {
        camera.surfaceX = 0
        camera.surfaceY = 0
        camera.surfaceWidth = surfaceWidth
        camera.surfaceHeight = surfaceHeight
        camera.setBounds(0f, 0f, worldWidth, worldHeight)
    }

    /**
     * Centers a pixel-perfect canvas; extra surface is unused.
     *
     * @param surfaceW surface width
     * @param surfaceH surface height
     */
    private fun applyNone(surfaceW: Float, surfaceH: Float) {
        val viewportWidth = worldWidth.toInt().coerceIn(1, surfaceWidth)
        val viewportHeight = worldHeight.toInt().coerceIn(1, surfaceHeight)
        camera.surfaceWidth = viewportWidth
        camera.surfaceHeight = viewportHeight
        camera.surfaceX = ((surfaceW - viewportWidth) * 0.5f).toInt()
        camera.surfaceY = ((surfaceH - viewportHeight) * 0.5f).toInt()
        camera.setBounds(0f, 0f, worldWidth, worldHeight)
    }
}
