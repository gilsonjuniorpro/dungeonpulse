/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.math.AffineMatrix
import dungeonpulse.ca.pulse.math.RgbaColor
import dungeonpulse.ca.pulse.view.Camera

/** How a draw combines with pixels already in the framebuffer. */
enum class BlendMode {
    /** Standard source-over alpha. */
    Alpha,

    /** Additive glow, used by lights and sparks. */
    Add,

    /** Multiply, used by shadows and overlays. */
    Multiply,

    /** No blending; destination is replaced. */
    Off,
}

/**
 * Immediate-mode drawing surface.
 *
 * Implementations target OpenGL, tests, or any other backend. Scene-graph nodes push their
 * local [AffineMatrix], draw, then pop. You rarely call this yourself unless writing a custom
 * [dungeonpulse.ca.pulse.world.Node.onRender] or a [dungeonpulse.ca.pulse.screen.GameScreen].
 *
 * Typical use inside a node:
 * ```
 * override fun onRender(drawContext: DrawContext, camera: Camera) {
 *     drawContext.setColor(color)
 *     drawContext.fillRectangle(0f, 0f, 32f, 24f)
 * }
 * ```
 */
interface DrawContext {
    /**
     * Prepares the backend for a frame using [camera] as the projection.
     *
     * @param camera view into the world
     */
    fun beginFrame(camera: Camera) {}

    /** Flushes pending draws for this frame. */
    fun endFrame() {}

    /**
     * Sets how incoming pixels combine with the framebuffer.
     *
     * @param mode blend equation
     */
    fun setBlend(mode: BlendMode) {}

    /**
     * Restricts drawing to a surface-pixel rectangle, or disables scissor when [width] is 0.
     *
     * @param x left in surface pixels
     * @param y top in surface pixels
     * @param width width in pixels; 0 disables
     * @param height height in pixels
     */
    fun scissor(x: Int, y: Int, width: Int, height: Int) {}

    /**
     * Fills the surface with [color].
     *
     * @param color clear color
     */
    fun clear(color: RgbaColor)

    /** Saves the current transform so a later [popTransform] can restore it. */
    fun pushTransform()

    /** Restores the transform saved by the matching [pushTransform]. */
    fun popTransform()

    /**
     * Multiplies the current transform by [matrix].
     *
     * @param matrix local transform to apply
     */
    fun applyTransform(matrix: AffineMatrix)

    /**
     * Sets the color used by the next fill or stroke.
     *
     * @param color draw color
     */
    fun setColor(color: RgbaColor)

    /**
     * Fills an axis-aligned rectangle in the current transform space.
     *
     * @param x left
     * @param y top
     * @param width horizontal size
     * @param height vertical size
     */
    fun fillRectangle(x: Float, y: Float, width: Float, height: Float)

    /**
     * Strokes a line from ([startX], [startY]) to ([endX], [endY]).
     *
     * @param startX line start X
     * @param startY line start Y
     * @param endX line end X
     * @param endY line end Y
     * @param thickness stroke width in pixels
     */
    fun strokeLine(startX: Float, startY: Float, endX: Float, endY: Float, thickness: Float = 1f)

    /**
     * Strokes an axis-aligned rectangle in the current transform space.
     *
     * @param x left
     * @param y top
     * @param width horizontal size
     * @param height vertical size
     * @param thickness stroke width in pixels
     */
    fun strokeRectangle(x: Float, y: Float, width: Float, height: Float, thickness: Float = 1f) {
        strokeLine(x, y, x + width, y, thickness)
        strokeLine(x + width, y, x + width, y + height, thickness)
        strokeLine(x + width, y + height, x, y + height, thickness)
        strokeLine(x, y + height, x, y, thickness)
    }

    /**
     * Fills a circle approximated as a triangle fan.
     *
     * @param centerX center X
     * @param centerY center Y
     * @param radius distance from center to edge
     * @param segments how many rim vertices; more is smoother
     */
    fun fillCircle(centerX: Float, centerY: Float, radius: Float, segments: Int = 24)

    /**
     * Draws a textured quad. The current color tints the sample.
     *
     * @param texture uploaded GPU image
     * @param u0 left UV
     * @param v0 top UV
     * @param u1 right UV
     * @param v1 bottom UV
     * @param x left
     * @param y top
     * @param width horizontal size
     * @param height vertical size
     */
    fun drawTexture(
        texture: GpuTexture,
        u0: Float,
        v0: Float,
        u1: Float,
        v1: Float,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
    )

    /**
     * Draws [region] from [atlas], or a solid rectangle when the GPU image is not ready.
     *
     * @param atlas source atlas
     * @param region slice to draw
     * @param x left
     * @param y top
     * @param width horizontal size
     * @param height vertical size
     */
    fun drawAtlas(
        atlas: TextureAtlas,
        region: TextureRegion,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
    ) {
        val gpu = atlas.gpu
        if (gpu != null && gpu.isReady) {
            drawTexture(gpu, region.u0, region.v0, region.u1, region.v1, x, y, width, height)
        } else {
            fillRectangle(x, y, width, height)
        }
    }
}

/**
 * Something that can draw itself through a [DrawContext].
 *
 * [dungeonpulse.ca.pulse.world.Node] already implements this. Use the fun interface for one-off
 * drawables: `Renderable { draw, camera -> draw.fillCircle(0f, 0f, 8f) }`.
 */
fun interface Renderable {
    /**
     * Draws this object.
     *
     * @param drawContext destination surface
     * @param camera current view into the world
     */
    fun render(drawContext: DrawContext, camera: Camera)
}
