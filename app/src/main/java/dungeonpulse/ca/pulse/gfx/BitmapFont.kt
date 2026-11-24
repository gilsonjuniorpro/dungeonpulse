/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.gfx

import dungeonpulse.ca.pulse.math.Vector2

/**
 * Bitmap font built from atlas glyphs. Unknown characters are skipped.
 *
 * Map each character to a [TextureRegion], then [draw] inside a [SpriteBatch] or [measure]
 * for layout. Newlines (`\\n`) start a new line using [lineHeight].
 *
 * Typical use:
 * ```
 * val font = BitmapFont(mapOf('0' to glyph0, '1' to glyph1), lineHeight = 16f)
 * batch.begin()
 * font.draw(batch, "10", x = 8f, y = 8f)
 * batch.end(drawContext)
 * ```
 *
 * @param glyphs map from character to atlas slice
 * @param lineHeight distance between baselines
 * @param extraSpacing extra pixels between glyphs
 */
class BitmapFont(
    val glyphs: Map<Char, TextureRegion>,
    var lineHeight: Float,
    var extraSpacing: Float = 0f,
) {
    /**
     * Draws [text] with [batch] starting at ([x], [y]), top-left of the first line.
     *
     * @param batch open sprite batch
     * @param text string to draw
     * @param x left of the first glyph
     * @param y top of the first line
     */
    fun draw(batch: SpriteBatch, text: String, x: Float, y: Float) {
        var cursorX = x
        var cursorY = y
        for (character in text) {
            if (character == '\n') {
                cursorX = x
                cursorY += lineHeight
                continue
            }
            val glyph = glyphs[character] ?: continue
            batch.draw(glyph, cursorX, cursorY, glyph.width.toFloat(), glyph.height.toFloat())
            cursorX += glyph.width + extraSpacing
        }
    }

    /**
     * Measures [text] into [out] as width x height.
     *
     * @param text string to measure
     * @param out destination vector
     */
    fun measure(text: String, out: Vector2 = Vector2()): Vector2 {
        var lineWidth = 0f
        var maxWidth = 0f
        var lines = 1
        for (character in text) {
            if (character == '\n') {
                maxWidth = maxOf(maxWidth, lineWidth)
                lineWidth = 0f
                lines++
                continue
            }
            val glyph = glyphs[character] ?: continue
            if (lineWidth > 0f) lineWidth += extraSpacing
            lineWidth += glyph.width
        }
        maxWidth = maxOf(maxWidth, lineWidth)
        return out.set(maxWidth, lines * lineHeight)
    }
}
