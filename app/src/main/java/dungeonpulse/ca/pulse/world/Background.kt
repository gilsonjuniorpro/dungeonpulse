/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.world

import dungeonpulse.ca.pulse.Updatable
import dungeonpulse.ca.pulse.gfx.DrawContext
import dungeonpulse.ca.pulse.gfx.Renderable
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera

/**
 * Backdrop painted before the stage graph.
 *
 * Implement this for a custom clear, a starfield, or a scrolling city. Assign the instance to
 * [Stage.background]. Pulse already ships [ColorBackground] and [ParallaxBackground].
 */
interface Background : Updatable, Renderable

/**
 * Solid-color backdrop. Clears the surface, then the stage draws on top.
 *
 * Typical use:
 * ```
 * stage.background = ColorBackground(RgbaColor(0.02f, 0.02f, 0.08f))
 * ```
 *
 * @param color fill used to clear the surface
 */
class ColorBackground(
    val color: RgbaColor = RgbaColor.black(),
) : Background {
    override fun update(deltaSeconds: Float) = Unit

    override fun render(drawContext: DrawContext, camera: Camera) {
        drawContext.clear(color)
    }
}

/**
 * Layers that scroll at independent speeds — a parallax starfield or distant terrain.
 *
 * Add bands back-to-front with [add]. Each band's [Node] is updated and drawn in local space.
 * Set [Band.wrapWidth] / [Band.wrapHeight] so a repeating strip loops instead of drifting away.
 *
 * Typical use:
 * ```
 * val stars = ParallaxBackground()
 * stars.add(starFieldFar, speedY = 12f, wrapHeight = 480f)
 * stars.add(starFieldNear, speedY = 28f, wrapHeight = 480f)
 * stage.background = stars
 * ```
 */
class ParallaxBackground : Background {
    /**
     * One scrolling layer in a [ParallaxBackground].
     *
     * [node] is the drawable (often a wide [Rectangle] or sprite strip). Positive [speedY]
     * in a y-down world scrolls the layer downward.
     *
     * @property node drawable content
     * @property speedX horizontal pixels per second
     * @property speedY vertical pixels per second
     * @property wrapWidth wrap distance on X; 0 disables wrapping
     * @property wrapHeight wrap distance on Y; 0 disables wrapping
     */
    data class Band(
        val node: Node,
        var speedX: Float = 0f,
        var speedY: Float = 0f,
        var wrapWidth: Float = 0f,
        var wrapHeight: Float = 0f,
    )

    private val bandList = mutableListOf<Band>()

    /** Color used to clear behind the bands. */
    var color: RgbaColor = RgbaColor.black()

    /** Registered parallax bands, back to front. */
    val bands: List<Band> get() = bandList

    /**
     * Adds a scrolling band.
     *
     * @param node content to scroll
     * @param speedX horizontal speed in pixels per second
     * @param speedY vertical speed in pixels per second
     * @param wrapWidth wrap period on X
     * @param wrapHeight wrap period on Y
     */
    fun add(
        node: Node,
        speedX: Float = 0f,
        speedY: Float = 0f,
        wrapWidth: Float = 0f,
        wrapHeight: Float = 0f,
    ): Band {
        val band = Band(node, speedX, speedY, wrapWidth, wrapHeight)
        bandList.add(band)
        return band
    }

    override fun update(deltaSeconds: Float) {
        for (band in bandList) {
            band.node.x += band.speedX * deltaSeconds
            band.node.y += band.speedY * deltaSeconds
            if (band.wrapWidth > 0f) {
                while (band.node.x <= -band.wrapWidth) band.node.x += band.wrapWidth
                while (band.node.x >= band.wrapWidth) band.node.x -= band.wrapWidth
            }
            if (band.wrapHeight > 0f) {
                while (band.node.y <= -band.wrapHeight) band.node.y += band.wrapHeight
                while (band.node.y >= band.wrapHeight) band.node.y -= band.wrapHeight
            }
            band.node.update(deltaSeconds)
        }
    }

    override fun render(drawContext: DrawContext, camera: Camera) {
        drawContext.clear(color)
        for (band in bandList) {
            stampBand(band, drawContext, camera, 0f, 0f)
            if (band.wrapWidth > 0f) {
                stampBand(band, drawContext, camera, band.wrapWidth, 0f)
                stampBand(band, drawContext, camera, -band.wrapWidth, 0f)
            }
            if (band.wrapHeight > 0f) {
                stampBand(band, drawContext, camera, 0f, band.wrapHeight)
                stampBand(band, drawContext, camera, 0f, -band.wrapHeight)
            }
        }
    }

    /**
     * Draws [band] offset by [deltaX], [deltaY] without leaving the node there.
     *
     * @param band layer
     * @param drawContext destination
     * @param camera view
     * @param deltaX extra X
     * @param deltaY extra Y
     */
    private fun stampBand(
        band: Band,
        drawContext: DrawContext,
        camera: Camera,
        deltaX: Float,
        deltaY: Float,
    ) {
        if (deltaX == 0f && deltaY == 0f) {
            band.node.render(drawContext, camera)
            return
        }
        val savedX = band.node.x
        val savedY = band.node.y
        band.node.x = savedX + deltaX
        band.node.y = savedY + deltaY
        band.node.render(drawContext, camera)
        band.node.x = savedX
        band.node.y = savedY
    }
}
