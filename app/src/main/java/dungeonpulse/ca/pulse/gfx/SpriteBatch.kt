/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.Disposable
import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.RgbaColor

/**
 * Batches sprite-sized quads and flushes them through a [DrawContext].
 *
 * Call [begin], then [draw], then [end]. Textured quads use [DrawContext.drawTexture] when
 * the region's atlas has an uploaded [GpuTexture]; otherwise they fill a rectangle.
 *
 * Typical use:
 * ```
 * batch.begin()
 * batch.draw(region, x, y, width, height)
 * batch.end(drawContext)
 * ```
 */
class SpriteBatch : Disposable {
    private val quads = ArrayList<Quad>(64)
    private val scratch = AffineMatrix()

    /** True between [begin] and [end]. */
    var isDrawing: Boolean = false
        private set

    /** Tint multiplied into the next [draw] call. */
    var color: RgbaColor = RgbaColor.white()

    /** How many quads were flushed in the last [end]. */
    var lastFlushCount: Int = 0
        private set

    /** Starts collecting quads. */
    fun begin() {
        check(!isDrawing) { "SpriteBatch.begin called while already drawing" }
        isDrawing = true
        quads.clear()
    }

    /**
     * Draws a tinted rectangle.
     *
     * @param x left
     * @param y top
     * @param width width
     * @param height height
     */
    fun draw(x: Float, y: Float, width: Float, height: Float) {
        draw(region = null, x, y, width, height)
    }

    /**
     * Draws [region] (or a solid quad when [region] is null).
     *
     * @param region atlas slice, or null for a solid rectangle
     * @param x left
     * @param y top
     * @param width width
     * @param height height
     */
    fun draw(region: TextureRegion?, x: Float, y: Float, width: Float, height: Float) {
        check(isDrawing) { "SpriteBatch.draw called before begin" }
        quads += Quad(region, x, y, width, height, color.copy())
    }

    /**
     * Draws [region] with scale and rotation around a local origin.
     *
     * The flush applies a transform so rotation and scale take effect on the [DrawContext].
     *
     * @param region atlas slice
     * @param x left of the unrotated quad
     * @param y top of the unrotated quad
     * @param originX local origin X for rotation
     * @param originY local origin Y for rotation
     * @param width width
     * @param height height
     * @param scaleX horizontal scale
     * @param scaleY vertical scale
     * @param rotationDegrees rotation around the origin
     */
    fun draw(
        region: TextureRegion?,
        x: Float,
        y: Float,
        originX: Float,
        originY: Float,
        width: Float,
        height: Float,
        scaleX: Float = 1f,
        scaleY: Float = 1f,
        rotationDegrees: Float = 0f,
    ) {
        check(isDrawing) { "SpriteBatch.draw called before begin" }
        lastRotation = rotationDegrees
        quads += Quad(
            region = region,
            x = x,
            y = y,
            width = width,
            height = height,
            color = color.copy(),
            originX = originX,
            originY = originY,
            scaleX = scaleX,
            scaleY = scaleY,
            rotationDegrees = rotationDegrees,
        )
    }

    /** Last rotation passed to the transform [draw] overload, useful in tests. */
    var lastRotation: Float = 0f
        private set

    /**
     * Flushes collected quads into [drawContext] and ends the batch.
     *
     * @param drawContext destination surface
     */
    fun end(drawContext: DrawContext) {
        check(isDrawing) { "SpriteBatch.end called before begin" }
        lastFlushCount = quads.size
        for (quad in quads) {
            drawContext.setColor(quad.color)
            val needsTransform =
                quad.rotationDegrees != 0f || quad.scaleX != 1f || quad.scaleY != 1f
            if (needsTransform) {
                drawContext.pushTransform()
                scratch.identity()
                scratch.translate(quad.x + quad.originX, quad.y + quad.originY)
                if (quad.rotationDegrees != 0f) scratch.rotate(quad.rotationDegrees)
                if (quad.scaleX != 1f || quad.scaleY != 1f) scratch.scale(quad.scaleX, quad.scaleY)
                scratch.translate(-quad.originX, -quad.originY)
                drawContext.applyTransform(scratch)
                flushQuad(drawContext, quad.region, 0f, 0f, quad.width, quad.height)
                drawContext.popTransform()
            } else {
                flushQuad(drawContext, quad.region, quad.x, quad.y, quad.width, quad.height)
            }
        }
        quads.clear()
        isDrawing = false
    }

    /**
     * Draws one untransformed quad at ([x], [y]).
     *
     * @param drawContext destination
     * @param region atlas slice, or null for a solid rectangle
     * @param x left
     * @param y top
     * @param width width
     * @param height height
     */
    private fun flushQuad(
        drawContext: DrawContext,
        region: TextureRegion?,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
    ) {
        val atlas = region?.atlas
        if (atlas != null) {
            drawContext.drawAtlas(atlas, region, x, y, width, height)
        } else {
            drawContext.fillRectangle(x, y, width, height)
        }
    }

    override fun dispose() {
        quads.clear()
        isDrawing = false
    }

    /**
     * One queued quad.
     *
     * @param region optional atlas slice
     * @param x left
     * @param y top
     * @param width width
     * @param height height
     * @param color tint
     */
    private data class Quad(
        val region: TextureRegion?,
        val x: Float,
        val y: Float,
        val width: Float,
        val height: Float,
        val color: RgbaColor,
        val originX: Float = 0f,
        val originY: Float = 0f,
        val scaleX: Float = 1f,
        val scaleY: Float = 1f,
        val rotationDegrees: Float = 0f,
    )
}
