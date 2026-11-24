/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * A rectangle inside a [TextureAtlas], in pixel coordinates plus normalized UVs.
 *
 * Created by [TextureAtlas.region] or [TextureAtlas.tiles]. Pass it to [Sprite], [SpriteBatch.draw],
 * or [NinePatch] — you rarely construct this by hand.
 *
 * @property x left in atlas pixels
 * @property y top in atlas pixels
 * @property width width in atlas pixels
 * @property height height in atlas pixels
 * @property u0 left texture coordinate
 * @property v0 top texture coordinate
 * @property u1 right texture coordinate
 * @property v1 bottom texture coordinate
 * @property atlas atlas that produced this slice, or null when built by hand
 */
class TextureRegion(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val u0: Float,
    val v0: Float,
    val u1: Float,
    val v1: Float,
    val atlas: TextureAtlas? = null,
)

/**
 * Logical texture atlas. GPU upload lives in the Android layer; this is the layout.
 *
 * Describe the sheet once, then slice [region]s or a [tiles] grid for animations.
 * [gpu] is filled by [dungeonpulse.ca.pulse.android.AndroidTextures] and uploaded on the GL thread.
 *
 * Typical use:
 * ```
 * val atlas = TextureAtlas(256, 256, key = "ships")
 * val player = atlas.region(0, 0, 32, 32)
 * val frames = atlas.tiles(32, 32, columns = 4, rows = 1)
 * ```
 *
 * @param width uploaded atlas width in pixels (power of two when loaded from PNG)
 * @param height uploaded atlas height in pixels
 * @param key optional asset name
 * @param contentWidth original image width before POT padding
 * @param contentHeight original image height before POT padding
 */
class TextureAtlas(
    val width: Int,
    val height: Int,
    val key: String = "",
    val contentWidth: Int = width,
    val contentHeight: Int = height,
) {
    /** GPU image uploaded by [dungeonpulse.ca.pulse.android.PulseView], or null in tests. */
    var gpu: GpuTexture? = null

    /**
     * Builds a region from pixel bounds.
     *
     * @param x left in pixels
     * @param y top in pixels
     * @param width width in pixels
     * @param height height in pixels
     */
    fun region(x: Int, y: Int, width: Int, height: Int): TextureRegion {
        val u0 = x.toFloat() / this.width
        val v0 = y.toFloat() / this.height
        val u1 = (x + width).toFloat() / this.width
        val v1 = (y + height).toFloat() / this.height
        return TextureRegion(x, y, width, height, u0, v0, u1, v1, atlas = this)
    }

    /**
     * Builds a grid of equal tiles, left-to-right then top-to-bottom.
     *
     * @param tileWidth tile width in pixels
     * @param tileHeight tile height in pixels
     * @param columns number of tiles per row
     * @param rows number of tile rows
     * @param originX left of the first tile
     * @param originY top of the first tile
     */
    fun tiles(
        tileWidth: Int,
        tileHeight: Int,
        columns: Int,
        rows: Int,
        originX: Int = 0,
        originY: Int = 0,
    ): List<TextureRegion> {
        val out = ArrayList<TextureRegion>(columns * rows)
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                out += region(originX + column * tileWidth, originY + row * tileHeight, tileWidth, tileHeight)
            }
        }
        return out
    }
}

/**
 * A node that draws a [TextureRegion]. Falls back to a tinted rectangle until the GPU image is ready.
 *
 * Typical use:
 * ```
 * val sprite = Sprite(atlas, atlas.region(0, 0, 32, 24))
 * sprite.setPosition(100f, 80f)
 * stage += sprite
 * ```
 *
 * @param atlas source atlas
 * @param region area to draw
 */
open class Sprite(
    var atlas: TextureAtlas,
    var region: TextureRegion,
) : Node() {
    /** Draw width in local space. */
    var width: Float = region.width.toFloat()

    /** Draw height in local space. */
    var height: Float = region.height.toFloat()

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        drawContext.drawAtlas(atlas, region, 0f, 0f, width, height)
    }
}

/**
 * Sprite that cycles through [frames] on a timer.
 *
 * Typical use:
 * ```
 * val anim = AnimatedSprite(atlas, frames, frameTime = 0.08f)
 * anim.isPlaying = true
 * stage += anim
 * ```
 *
 * @param atlas source atlas
 * @param frames animation frames
 * @param frameTime seconds each frame is shown
 * @param isLooping whether to restart at the first frame
 */
open class AnimatedSprite(
    var atlas: TextureAtlas,
    val frames: List<TextureRegion>,
    var frameTime: Float = 0.1f,
    var isLooping: Boolean = true,
) : Node() {
    /** Current frame index. */
    var index: Int = 0

    /** When false, the animation is frozen on the current frame. */
    var isPlaying: Boolean = true

    private var accumulator = 0f

    /** Draw width in local space. */
    var width: Float = frames.firstOrNull()?.width?.toFloat() ?: 0f

    /** Draw height in local space. */
    var height: Float = frames.firstOrNull()?.height?.toFloat() ?: 0f

    override fun onUpdate(deltaSeconds: Float) {
        if (!isPlaying || frames.isEmpty()) return
        accumulator += deltaSeconds
        while (accumulator >= frameTime && frameTime > 0f) {
            accumulator -= frameTime
            val next = index + 1
            if (next >= frames.size) {
                if (isLooping) index = 0 else isPlaying = false
            } else {
                index = next
            }
        }
    }

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val frame = currentFrame() ?: return
        drawContext.drawAtlas(atlas, frame, 0f, 0f, width, height)
    }

    /** Current frame, or null when [frames] is empty. */
    fun currentFrame(): TextureRegion? = frames.getOrNull(index)

    /** Restarts the animation at frame 0. */
    fun rewind() {
        index = 0
        accumulator = 0f
        isPlaying = true
    }

    /**
     * Shows [frame] and pauses.
     *
     * @param frame index
     */
    fun setFrame(frame: Int) {
        if (frames.isEmpty()) return
        index = frame.coerceIn(0, frames.lastIndex)
        accumulator = 0f
        isPlaying = false
    }
}
