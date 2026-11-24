/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.view.Camera
import dungeonpulse.ca.pulse.world.Node

/**
 * Node that draws [BitmapFont] text. AndEngine ChangeableText equivalent.
 *
 * @param font glyphs
 * @param text string
 */
class TextNode(
    var font: BitmapFont,
    var text: String,
) : Node() {
    private val batch = SpriteBatch()

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        batch.begin()
        batch.color = color
        font.draw(batch, text, 0f, 0f)
        batch.end(drawContext)
    }
}

/**
 * Draws [text] four times offset by [radius] in [stroke] then the fill — StrokeFont without a second atlas.
 *
 * @param font glyphs
 * @param text string
 * @param radius outline pixels
 * @param stroke outline color
 */
class StrokeTextNode(
    var font: BitmapFont,
    var text: String,
    var radius: Float = 1.5f,
    var stroke: dungeonpulse.ca.pulse.math.RgbaColor = dungeonpulse.ca.pulse.math.RgbaColor.black(),
) : Node() {
    private val batch = SpriteBatch()

    override fun onRender(drawContext: DrawContext, camera: Camera) {
        val offsets = arrayOf(
            -radius to 0f,
            radius to 0f,
            0f to -radius,
            0f to radius,
        )
        batch.begin()
        batch.color = stroke
        for (offset in offsets) {
            font.draw(batch, text, offset.first, offset.second)
        }
        batch.color = color
        font.draw(batch, text, 0f, 0f)
        batch.end(drawContext)
    }
}

/**
 * AndEngine TiledSprite: pick a frame without animating.
 *
 * @param atlas sheet
 * @param frames cells
 */
class TiledSprite(
    atlas: TextureAtlas,
    frames: List<TextureRegion>,
) : AnimatedSprite(atlas, frames, frameTime = Float.POSITIVE_INFINITY, isLooping = false) {
    init {
        isPlaying = false
    }
}
